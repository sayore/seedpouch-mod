# SeedPouch (`seedpouch-mod`)

A **NeoForge 1.21.1** dirt-cheap early-game **Seed Pouch** that stores all Vanilla & modded seeds, saplings, and plantables (**Pam's HarvestCraft 2**, **Farmer's Delight**, **Croptopia**, **Mystical Agriculture**, etc.) up to **65,536 per type**.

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
