# Changelog

## 0.5.1

- With ModernFix installed and FerriteCore removed, the game no longer opens on a warning that memory usage will be very high. Unburden does that job. The warning still shows if you turn off `states`, `shapes`, `models` or `items`.

## 0.5.0

Exploring new terrain costs less. The world comes out the same.

- `layers`: finds much faster where plants and other features go on each level of the Nether and of some modded caves and biomes.
- `islands`: works out the shape of the End islands once per column instead of at every height. In a large modpack, making new End terrain took about a third less processor time.
- Both can be turned off in the settings screen.

## 0.4.1

- Fixes a Minecraft bug that could freeze the game forever on "Saving worlds" when you left while terrain was still loading.
- Works with NeoForge 21.1.86 or newer. It asked for 21.1.268 before.
- Recipes from other mods that work like the game's own are now found by ingredient too.

## 0.4.0

- Settings screen, opened from the mod list, in English, Portuguese, Spanish, Russian and Chinese.
- Mobs find the block they stand on much faster.
- Asking for all recipes of a type no longer copies the whole list.
- Less repeated work on block updates with The Aether and FallingTree, which shows most in redstone.

## 0.3.4

First public release, for NeoForge 1.21.1.

- Recipe lookup by ingredient for crafting and smelting.
- Faster layout of jigsaw structures, with the same result.
- Less memory for block states, shapes, models and items.
- Mobs and block entities behind solid blocks are not drawn.
- Experience orbs merge and are collected in batches, shared fairly between players standing close together.
- Less biome work in terrain, colors and ambient effects.
- Each part can be turned off in `config/unburden.properties`.
