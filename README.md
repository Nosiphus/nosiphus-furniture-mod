When MrCrayFish upgraded the Furniture Mod from 1.12.2 to 1.16.5, he decided to take the mod in a new direction, and part of that direction meant leaving behind some of the older furniture. With his blessing, I have created an addon to readd some of that furniture. I have also extended these blocks to more closely follow certain changes the main mod has made.

![White variants of furniture blocks](https://i.imgur.com/cKNaJyq.png "White Furniture Blocks")

It presently contains:

Modern Tables (All Colors)
Modern Chairs (All Colors)
Office Chairs (All Colors)
Modern Coffee Tables (All Colors)
Modern Cabinets (All Colors)
Modern Bedside Cabinets (All Colors)
Modern Desks (All Colors)
Modern Desk Cabinets (All Colors)
Modern Sofas (All Colors)
Modern Kitchen Counters (All Colors)
Modern Kitchen Sinks (All Colors)
Bar Stools (All Colors)
Microwaves (Light & Dark)
Ovens (Light & Dark)
Oven Rangehoods (Light & Dark)
Sinks (Light & Dark)
Shower (Light & Dark)
Shower Heads (Light & Dark)
Toilets (Light & Dark)

As a disclaimer, as the main mod receives updates, it is possible that I will remove certain blocks from this mod if they reappear in the main mod.

See https://github.com/MrCrayfish/MrCrayfishFurnitureMod/pull/723 for more information.

CREDITS
windowsxprules1 for code
MrCrayFish for original model files

## Building for Minecraft 26.3 (Fabric)

The build expects the 26.3 jar of MrCrayfish's Furniture Mod in `libs/`, see https://github.com/MrCrayfish/MrCrayfishFurnitureMod/pull/838. `gradlew build` makes the jar, `gradlew runClientGameTest` plays through the furniture in a real client.
