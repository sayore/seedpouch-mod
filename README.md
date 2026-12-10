# SeedPouch (`seedpouch-mod`)

A **Minecraft 1.21.1 (NeoForge & Fabric) & 1.20.1 (Forge & Fabric)** dirt-cheap early-game **Seed Pouch** that stores all Vanilla & modded seeds, saplings, and plantables (**Pam's HarvestCraft 2**, **Farmer's Delight**, **Croptopia**, **Mystical Agriculture**, etc.) up to **65,536 per type**.

![SeedPouch UI](./docs/screenshots/seedpouch_01_ui.png)

## Features
- **Ultra-Cheap Day-1 Crafting**: `4 String + 4 Wool (or Leather) + 1 Seed (#c:seeds)`.
- **Universal Mod Support**: Automatically accepts `#c:seeds`, `#minecraft:saplings`, `#c:saplings`, `#c:mushrooms`, `#c:crops`, `CropBlock`/`SaplingBlock`/`BushBlock` items, and modded seed/sapling/spore/bulb/sprout/kernel items (plus extensible `#seedpouch:extra_allowed` tag).
- **12×6 (72 Slots/Page) Searchable UI**: Unlimited pages with mouse-wheel scrolling, live search bar, category tabs (`All`, `Seeds`, `Saplings`, `Other`), `Deposit All`, and `Auto-Pickup` toggle.
- **Auto-Pickup & Direct Planting**: Automatically absorbs matching seeds/saplings on pickup, and right-clicking farmland/soil plants the selected seed directly from the pouch.
- **JEI Integration**: Includes JEI info page.

## Commands & Build
- `/seedpouch demo` — equips a pre-filled Seed Pouch with 18 Vanilla seeds, saplings, and crops.
```bash
./gradlew build
./gradlew runVisualTest
```

## Supported Versions & Modloaders

| Minecraft | Loaders | Java | Release Asset |
|---|---|---|---|
| **1.21.1** | NeoForge, Fabric | 21 | `seedpouch-1.21.1-neoforge.jar`, `seedpouch-1.21.1-fabric.jar` |
| **1.20.1** | Forge, Fabric | 17 | `seedpouch-1.20.1-forge.jar`, `seedpouch-1.20.1-fabric.jar` |

> **Install**: Download the JAR matching your Minecraft version and modloader from [GitHub Releases](https://github.com/sayore/seedpouch-mod/releases) and place it in your `mods/` folder (client & server). Fabric builds require **Fabric API**.

## Building All Targets
```bash
./build-matrix.sh        # Builds all 4 targets (1.21.1 NeoForge/Fabric + 1.20.1 Forge/Fabric)
./collect-jars.sh        # Collects all 4 JARs + SHA256SUMS.txt into dist/
```
