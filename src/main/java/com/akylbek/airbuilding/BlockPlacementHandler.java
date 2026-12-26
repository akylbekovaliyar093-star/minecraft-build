package com.akylbek.airbuilding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AirBuilding.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BlockPlacementHandler {
    private static final double MAX_DISTANCE = 5.0;
    private static final double STEP = 0.1;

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
        BlockPos target = findTarget(level, player, stack);
        if (target == null) {
            return;
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);

        if (level.isClientSide) {
            return;
        }

        var state = blockItem.getBlock().defaultBlockState();
        if (level.setBlock(target, state, 3) && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    private static BlockPos findTarget(Level level, Player player, ItemStack stack) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();

        for (double distance = 0.5; distance <= MAX_DISTANCE; distance += STEP) {
            Vec3 point = start.add(direction.scale(distance));
            BlockPos pos = BlockPos.containing(point);

            if (!level.isLoaded(pos)) {
                return null;
            }
            if (!level.getBlockState(pos).canBeReplaced()) {
                continue;
            }
            if (player.getBoundingBox().intersects(new AABB(pos))) {
                continue;
            }
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, stack)) {
                continue;
            }
            return pos;
        }
        return null;
    }
}
