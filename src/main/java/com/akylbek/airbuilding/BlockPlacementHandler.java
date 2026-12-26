package com.akylbek.airbuilding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AirBuilding.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BlockPlacementHandler {
    private static final double MAX_DISTANCE = 5.0;
    private static final double STEP = 0.05;

    private BlockPlacementHandler() {
    }

    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }

        Player player = event.getEntity();
        Level level = event.getLevel();

        // The event is fired on both logical sides. Only the server changes the world.
        if (level.isClientSide()) {
            return;
        }

        BlockPos target = findTarget(level, player, stack);
        if (target == null) {
            return;
        }

        var state = blockItem.getBlock().defaultBlockState();
        if (level.setBlock(target, state, 3) && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    /**
     * Follow the player's view ray and choose the furthest air cell before
     * the first solid block, or at the maximum reach if the ray stays in air.
     * Only actual air is accepted, so grass, plants and other replaceable
     * blocks are never silently overwritten.
     */
    private static BlockPos findTarget(Level level, Player player, ItemStack stack) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        BlockPos lastAir = null;

        for (double distance = 0.5; distance <= MAX_DISTANCE; distance += STEP) {
            BlockPos pos = BlockPos.containing(start.add(direction.scale(distance)));

            if (!level.isLoaded(pos)) {
                break;
            }

            if (player.getBoundingBox().intersects(new AABB(pos))) {
                continue;
            }

            if (level.getBlockState(pos).isAir()) {
                if (level.mayInteract(player, pos) && player.mayUseItemAt(pos, Direction.UP, stack)) {
                    lastAir = pos;
                }
                continue;
            }

            // Stop at the first non-air block; do not replace it.
            break;
        }

        return lastAir;
    }
}
