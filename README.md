# Descrycraft Mix

**Minecraft: Java Edition 26.3 · NeoForge · Java 25**

[English](README.md) · [简体中文](README.zh-Hans.md) · [繁體中文](README.zh-Hant.md) · [Français](README.fr.md) · [Русский](README.ru.md)

Send a reconnaissance drone down the canyon to find cave entrances, hover beside a cliff, or turn its gimbal to inspect a distant chest. Put on the Flight Goggles and watch a dark cave emerge in blue and violet contours. Press **V** to return to your own view while the drone stays deployed; press **R** to bring it back.

[Download the Mix 1.0.0 mod JAR](https://github.com/NOVVLA/Descrycraft-Mix/releases/download/1.0.0/Descrycraft-1.0.0.jar) · [All crafting recipes](docs/recipes.md) · [Controls](#default-controls) · [Module guide](#module-guide) · [FAQ](#faq) · [Quick reference (Simplified Chinese)](docs/quick-reference.zh-Hans.md)

<p align="center">
  <img src="docs/drone-preview-blue.png" width="48%" alt="Reconnaissance drone with cyan lights">
  <img src="docs/drone-preview-red.png" width="48%" alt="Explosive drone with red lights">
</p>

## Installation

Put `Descrycraft-1.0.0.jar` in the `mods` folder of a **Minecraft 26.3 NeoForge instance**. For multiplayer, install the same JAR on the server and every player's client. Some older test builds also used the 1.0.0 version number; replace those files and do not load both at once.

This guide covers the [Mix 1.0.0 release](https://github.com/NOVVLA/Descrycraft-Mix/releases/tag/1.0.0), built with NeoForge 26.3.0.115. See the [release source](https://github.com/NOVVLA/Descrycraft-Mix/tree/1.0.0) and the [26.3 development branch](https://github.com/NOVVLA/Descrycraft-Mix/tree/dev/Drone-Flight-Overhaul). The game code on `main` is still the older 1.21.1 version. To play, download the JAR above, not the source archive.

## Your first flight

Start with a **reconnaissance drone** and a **copper battery**. A controller, goggles, and modules are optional.

1. **Craft the frame.** Put a redstone block in the center of the crafting grid and an iron ingot above, below, left, and right of it. Craft a propeller by placing an iron ingot between two iron nuggets; make four.
2. **Assemble the drone.** Put the frame in the center and one propeller in each corner. For a copper battery, put three gold ingots across the top row; in the middle and bottom rows, place copper ingot, redstone dust, copper ingot.
3. **Install the battery.** Hold the drone in your main hand and the battery in your offhand, then sneak-right-click the air. Check the drone's tooltip to confirm it has charge.
4. **Deploy.** Right-click the side of a regular block to place the drone hovering beside it, or right-click the air to throw it forward. For your first flight, place it nearby.
5. **Pilot.** Press **V** to connect. Steer with the mouse, use Space to climb, and tap **W** to move forward. The drone coasts briefly after you release a key, so slow down before entering a cave.
6. **Recall.** Press **R** and wait about three seconds to return the drone, its attachments, and remaining charge to your inventory. Alternatively, stand beside it with empty hands and sneak-right-click.

**Secure your surroundings first.** In ordinary remote flight, your player remains where they were. The drone can see ahead, but may not see a mob approaching you from behind.

## Default controls

Resolve key conflicts under **Options → Controls → Key Binds → Drone**. Movement, sneak, and sprint use your existing Minecraft bindings.

| Key | When | Action |
| --- | --- | --- |
| **V** | Not connected or while piloting | Connect to the nearest available owned drone, or exit piloting. An exited drone stays deployed and continues using power. |
| **G** | Quick deploy | Throws the selected drone first, otherwise searches your inventory. Select a drone first if carrying several. |
| **R** | Remote recall | Recalls the drone you are piloting, otherwise the nearest eligible drone. Recalls its formation together. |
| **H** | Follow module installed | Toggle follow/hover without connecting; manual piloting takes priority. |
| **Mouse, W / S, A / D** | Normal flight | Steer, move forward/backward, and strafe. Looking down while pressing W makes the drone descend. |
| **Space / Left Shift** | Normal flight | Rise / descend. In jet mode these increase / decrease throttle. |
| **C** | Normal flight | Tap to perform a roll; hold to keep rolling and release to level out. Hold C and press Sprint to roll faster. |
| **Left Alt / mouse wheel** | Normal flight with optical gimbal | Hold Left Alt and move the mouse to aim the camera independently; release to recenter. The wheel selects 1×, 2×, 4×, or 8× zoom. |
| **Right-click** | While piloting | Manually open/close doors, trapdoors, and fence gates within about five blocks in front of the drone. It cannot open chests remotely. |
| **B** | Explosive drone in main hand, not connected | Open the loadout wheel. Select with the mouse or wheel, left-click to confirm, right-click to cancel. |
| **Left Ctrl** | Explosive drone, normal flight | Tap Sprint to start a dash. Does not trigger while carrying a player, in jet mode, or rolling faster. |
| **X** | Piloting an explosive drone | Detonate manually. Unavailable while carrying a player or dashing. |

## Choose a drone

**Reconnaissance drone (cyan light).** Includes entity marking and terrain mapping. It scans up to 48 blocks forward by default and checks nearby side/rear areas. Use it to navigate, inspect terrain, mark containers, and build point clouds. The flight display shows direction, speed, height above ground, condition, signal, and battery.

**Explosive drone (red light).** Add a redstone block to the center of the top row in the reconnaissance recipe. It cruises faster, but has no reconnaissance or mapping and its video fades sooner. Its default airburst briefly affects nearby creatures with shrapnel and suppression; high-explosive and smoke payloads are mutually exclusive alternatives. The drone is consumed on detonation and cannot be recovered.

Changing the explosive drone's payload with **B** takes about 10 seconds. Keep the main-hand item unchanged; switching hotbar slots cancels the process. In Survival, the required attachment must be in your inventory, and the replaced attachment is returned.

## Module guide

**Install modules at the bench; toggle them from the handheld interface.** Craft a module-loading bench with eight iron ingots around one redstone dust. Keep the drone and attachments in your inventory, open the bench, and use the mouse wheel to select a drone. Left-click to install and right-click to remove. To toggle an individual feature, hold the drone and keep the offhand empty (no battery), then sneak-right-click to open its customization screen. Left-click to toggle, right-click to remove, and drag the model to rotate it.

### Shared modules

| Module | What it does |
| --- | --- |
| Signal Module I | Increases the default 64-block control range to 96. |
| Signal Module II | Requires I. With both enabled, range reaches 128 blocks; remove II first. |
| Speed Limiter Removal | Raises normal cruising speed by at least 20%; release the controls earlier before turns. |
| Follow Module | Press H while exploring on foot to have the drone follow your route; press again to stop. |
| Broadcast Control | Sets the control radius to 1,024 blocks instead of stacking with normal signal range. Video color and refresh rate gradually degrade beyond 32 blocks. |
| Jet Module | Includes broadcast control. After installing a battery, right-click while holding the drone to deploy and connect automatically. Mouse to steer, Space to add throttle, Shift to reduce it to a hover. The gimbal cannot move independently in jet mode. The module has separate durability and a hard collision may destroy the drone. |
| Single-Person Harness | The owner right-clicks a deployed, powered drone to board and pilot it; leave headroom. Press V to disconnect, then sneak to dismount; you descend slowly for about five seconds. Remote recall is unavailable while carrying a player. |

### Reconnaissance-only modules

| Module | What it does |
| --- | --- |
| Recon Enhancement | Increases default entity scan range from 48 to 72 blocks and field of view from 110° to 165°; also expands container scanning. |
| Container Marker | Marks eligible visible containers such as chests and barrels. Does not require Recon Enhancement. |
| Threat Radar | Searches a 32-block radius around **the player**, with stronger warnings inside 24 blocks. Orange indicates mobs; red indicates other players. Useful on solo expeditions. |
| Optical Gimbal | Lets the camera look sideways while the drone faces forward. On a basic link, delays video interference from about 32 to 48 blocks. |
| Elevation Mapping | Extends downward mapping depth from 32 to 64 blocks and records elevation. With Flight Goggles, shows surface samples from the last five seconds. |
| Gaussian Splatting | Requires Elevation Mapping. Prolonged observation builds false-color contours, but distant ordinary video loses most of its depth. |

### Explosive-drone payloads

| Payload | Difference from the default airburst |
| --- | --- |
| High-Explosive Warhead | Concentrates the effect in a smaller area and can destroy more blocks. Actual terrain damage is subject to world rules and claim protection. |
| Smoke Warhead | Leaves dense smoke for about 15 seconds and causes no direct damage. Smoke spreads through gaps and is blocked by walls. |

Disabling a prerequisite also disables dependent modules. Re-enable the prerequisite first, then turn the dependent module back on. In old saves, craft the old Customization Board or Attack Board by itself to recover a drone frame; neither is required anymore.

### Suggested loadouts

- **First mining trip:** Optical Gimbal + Container Marker. Stop at a junction and hold Left Alt to inspect both sides without turning the whole drone.
- **Map a cave:** Elevation Mapping + Gaussian Splatting + Flight Goggles. Wear the goggles before takeoff, or the video will appear dim.
- **Explore solo:** Follow Module + Threat Radar. Let the drone follow while you travel, then keep an eye on nearby threats after disconnecting.

## Read terrain with the Flight Goggles

Wear the **Flight Goggles** in the head slot. While piloting, the minimap on the left follows the current reconnaissance drone; on the ground, it shows the nearest reconnaissance drone that is transmitting. Marked creatures have a direction arrow and a trail lasting about 1.5 seconds.

- **Elevation Mapping only:** Samples below your line of sight are cyan; samples above it are amber. Useful for judging steps, roofs, and drops while flying.
- **With Gaussian Splatting:** Samples cover 24 blocks around the drone and up to 64 blocks in front of the camera. Nearby points are denser; a surface inside the view accumulates three times faster than one at the edge. Slowly scan a cave entrance, then pause facing a wall to connect points into colored surfaces and edges.
- **Not a live map:** Only the first surface actually seen by the drone is sampled. Previously scanned contours remain visible after turning away, but unscanned rooms behind a wall are never revealed. Formed contours last up to about three minutes; orange creature echoes last about 1.5 seconds. Removing the goggles clears these records.

**Why did the video turn gray?** While Gaussian Splatting is active, the image stays colored within three blocks of the camera; beyond four blocks only three grayscale levels remain. Removing the goggles only hides the point cloud. To restore normal video, recall the drone and disable Gaussian Splatting in its customization screen.

## Controller and formations

With multiple drones, right-click the **Drone Controller** to choose one directly instead of relying on V. Select a drone on the left and view its charge, position, and attachments on the right. North is at the top of the map; use the wheel to zoom and click to move the map center. A blank map means the area has not been sampled. Normal mapping keeps the latest 512 surface cells, even after recall and redeployment.

**Deploy several at once:** Each launch box holds four drones, and one owner can stack two boxes vertically. Right-click a box with a drone to store it; right-click with empty hands to retrieve one. Charge each drone and leave the top of the box clear. Within 128 blocks, face your launch box with an unobstructed line of sight, open the controller, and choose one or all. Drones that cannot launch because they have no charge, a blocked exit, or a reached limit stay in the box.

Drones launched from the same box group form a formation automatically; the default limit is eight deployed drones per player. Selecting a formation member pilots its leader. Choose tight, standard, or loose spacing below the map. Each drone uses power and can hit obstacles independently. If the leader leaves the formation, connect to its replacement.

## FAQ

**Why does a new copper battery show only 25%?** That is full. A copper battery lasts about 2.5 minutes; a graphite battery lasts about 10 minutes. Hovering also uses power. During normal flight, an empty battery starts an automatic recall. These are default settings.

**How do I change a battery?** With a drone in your hand, sneak-right-click the air while holding a new battery in the other hand; the new battery is installed and the old one returned. For a deployed drone, sneak-right-click it while holding a battery: an installed battery is removed first, and a new one is installed only into an empty slot.

**I can connect, but the screen is static and the drone will not fly.** Check the battery first. If nearby video is clear but becomes blurry or controls lag at a distance, you are probably near the link limit. Move closer or install a Signal Module next time. Broadcast Control extends the link but cannot guarantee distant chunks stay loaded.

**What if the drone crashes?** Find the wreckage; its owner can recover it by sneak-right-clicking. A manually detonated drone does not leave a recoverable intact body. Recall drones before changing dimensions, especially if they are far away and may have unloaded.

**Motion sickness?** Open **Descrycraft Settings** in the game options. Try Comfort Mode, then reduce camera motion and video interference. You can also switch to legacy flight controls or disable the instruments and key prompts separately.

<details>
<summary>Commands and multiplayer troubleshooting</summary>

- `/descrycraft shake false` disables camera shake for you. Set it to `true` to restore it; omit the argument to check the current state.
- `/descrycraft doorinteract false` disables drone door interaction in this world. Set it to `true` to restore it; omit the argument to check the current state.
- `/descrycraft dimension` shows the current dimension, last recorded dimension, and drone status.
- If joining reports a version mismatch: this release uses network protocol 9. Ensure everyone installed the same official release JAR, not merely files with matching names.

</details>

---

Descrycraft Mix continues development of [Descrycraft by WHEVEN1924](https://github.com/WHEVEN1924/Descrycraft). Thanks to the original author for the drone models and gameplay foundation. This project is licensed under [AGPL-3.0-only](LICENSE).
