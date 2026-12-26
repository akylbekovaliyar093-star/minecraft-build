# Air Building

A Minecraft Forge mod for **Minecraft 1.21.11**.

## What it does

Hold any placeable block and right-click while looking into empty space. The mod places the block at the first replaceable position along your line of sight, up to 5 blocks away.

- Works in Survival and Creative.
- Survival consumes one block after a successful placement.
- Blocks can be placed without a supporting block.
- Normal block placement on existing blocks is unchanged.

## Build

Requires Java 21 and Gradle 8.14 or newer.

Run `gradle build` from the project folder. The mod JAR is created in `build/libs/`. GitHub Actions builds it automatically on pushes to `main`.
