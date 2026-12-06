# Spryxo Studios — Fabric 1.21.1

A client-side Minecraft filmmaking helper.

## Included
- **POV toggle:** press `P` to switch to first-person POV and press it again to return to the previous perspective.
- **Scene manager:** press `O` to open the scene menu. Save your current position, dimension, yaw and pitch; select and load a saved scene; or delete it.
- Scenes are stored in `.minecraft/config/spryxo-studios-scenes.json` and persist between game sessions.

## Requirements
- Minecraft Java Edition 1.21.1
- Fabric Loader 0.16.9 or newer
- Fabric API
- Java 21

## Build
Run `gradle build` in this folder with Gradle installed. The mod jar will be in `build/libs/`.

## Install
Put the built `spryxo-studios-1.0.0.jar` in your `.minecraft/mods` folder alongside Fabric API.

## Notes
This first version saves reusable scene **positions and viewing angles**. It does not yet record video, animate camera paths, or detach the camera from the player. It is an original implementation, not a copy of BBS source code.
