# Air Building

A Minecraft Forge mod for **Minecraft 1.21.11**.

## What it does

Hold any placeable block and right-click while looking into empty space. The mod places the block at the first replaceable position along your line of sight, up to 5 blocks away.

- Works in Survival and Creative.
- Survival consumes one block after a successful placement.
- Blocks can be placed without a supporting block.
- Normal block placement on existing blocks is unchanged.
- Placement is processed by the logical server, so the result is synchronized to everyone in multiplayer.
- Server protection checks are respected.

## Multiplayer server installation

For a Forge multiplayer server, install the same mod JAR in both places:

1. Put the JAR in the server's `mods` folder.
2. Put the same JAR in each player's client `mods` folder.
3. Start the server and connect with Forge 1.21.11.

Installing the mod only on the client is not sufficient. The server must have the mod so it can validate and place blocks authoritatively.

## Build

Requires Java 21 and Gradle 8.14 or newer.

Run `gradle build` from the project folder. The mod JAR is created in `build/libs/`. GitHub Actions builds it automatically on pushes to `main`.
