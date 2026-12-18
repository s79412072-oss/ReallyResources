# Really Resources Client

Independent Fabric client project for Minecraft **26.1.2**.

## Components
- The repository root contains the Fabric client mod.
- `launcher/` contains the desktop launcher.

## Current implementation
- Right Shift opens the client menu.
- M saves a waypoint at the player's current coordinates.
- HUD displays FPS and coordinates.
- Client settings and waypoints are stored in `config/really-resources.json`.
- The desktop launcher installs Fabric Loader for Minecraft 26.1.2 and opens the official Minecraft Launcher for secure Microsoft account sign-in.

The launcher currently delegates account authentication and final game start to the official Minecraft Launcher. Direct in-app Microsoft/Xbox/Minecraft authentication is a separate milestone and will not be simulated.

## Build
Client mod: `gradle clean build`

Desktop launcher: `cd launcher && gradle clean jar`

Java 25 is required for Minecraft 26.1.2.
