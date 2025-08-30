# Ex Thermal Changelog

## Unreleased

- Standardized: All Sieve recipes now use the 'results' array with explicit 'chance'; legacy 'result' removed from exthermal data. Mesh gating, energy, and time preserved; JEI displays per-output chances.
- JEI: Tooltip migration completed for categories; deprecated/removal warnings suppressed where needed. Tooltips continue to show energy/time and per-output chances.
- Added: Sieve recipe — dirt→beetroot_seeds (String mesh, 12% chance, 800FE/60t).
- Added: Baseline Pulverizer recipes — cobblestone→gravel (15% sand secondary), gravel→sand, and sand→dust.
- Added: Crafting recipe for the Pulverizer block.
- Balance: Initial times/FE for new recipes (gravel→sand 160t/800FE, sand→dust 120t/600FE); both scale with config multipliers.
- Verified: Pulverizer baseline recipes run successfully in the dev client.
- Added: More Pulverizer recipes (vanilla-safe):
  - stone→cobblestone (160t/800FE)
  - granite/diorite/andesite→cobblestone (120t/600FE)
  - deepslate→cobbled_deepslate (200t/800FE)
  - sandstone→sand x4 (80t/400FE), red_sandstone→red_sand x4 (80t/400FE)
  - glowstone_block→glowstone_dust x4 (80t/400FE)
  - quartz_block→quartz x4 (80t/400FE)
  - bone_block→bone_meal x9 (80t/400FE)
  - wool (tag)→string x2 (80t/300FE)
  - cactus→green_dye x2 (80t/300FE)
  - blaze_rod→blaze_powder x4 (80t/400FE)
  - amethyst_block→amethyst_shard x4 (80t/400FE)
- Added: Pulverizer ore processing:
  - iron_ore/deepslate_iron_ore→raw_iron x2 (240t/1200FE)
  - gold_ore/deepslate_gold_ore→raw_gold x2 (240t/1200FE)
  - copper_ore/deepslate_copper_ore→raw_copper x2 (240t/1200FE)
- Added: Visuals — machine-like placeholder textures (32px) for Sieve, Pulverizer (front/side/top), and Debug Generator.
- Improved: Hammer and mesh item icons with clearer silhouettes and material accents.
- Improved: GUI placeholders for Pulverizer and Sieve aligned to actual slot coordinates.
- Tools: Enhanced `tools/gen_placeholders.py` (block generator, better item generator); regenerated assets with `--size 32`.

## 0.1.0-alpha - 2025-08-28

- Added: Sieve v2 with multi-output (up to 4 results) and independent roll chances.
- JEI: Sieve category shows per-output chance tooltips via `jei.exthermal.sieve.chance`.
- Added: Ceramic Filter catalyst item; shaped recipe (bricks + string); tagged `exthermal:sieve_catalysts`.
- Added: Mesh crafting recipes (flint, iron, lead, diamond) with hierarchical mesh tier tags.
- Tags: `exthermal:mesh_tier/*` updated; `exthermal:radiation_safe_meshes` includes lead and diamond.
- Data/Assets: Item models and localization for Ceramic Filter and all meshes; block loot tables for Sieve, Pulverizer, Atmospheric Extractor, Coal Generator, Debug Generator, and Dust.
- Gameplay: Energy gating verified (machines/sieve require FE); catalyst time multiplier default 0.9 (faster) in config.
- Versioning: Bumped to `0.1.0-alpha`; `mods.toml` reads `${mod_version}` from `gradle.properties`.
- Environment: Minecraft 1.20.1, Forge 47.4.0; JEI integration present.

## 1.0.0-alpha.1 - 2025-08-25

- Added: Pulverizer machine gameplay loop and data.
- Added: JEI integration for Pulverizer
  - Category registration and recipe display
  - Catalyst item and GUI click area
- Added: Pulverizer config multipliers (common)
  - `pulverizer.timeMultiplier` (double, default 1.0)
  - `pulverizer.energyMultiplier` (double, default 1.0)
  - Location: `run/config/exthermal-common.toml`
- Polish: Output slot handling respects per-slot limits and item max stack size.
- Polish: Explicit nullability annotations across Pulverizer + JEI to satisfy lints.
- Registration: Recipe type `exthermal:pulverizing` and serializer wired to `PulverizerRecipe`.
- Localization: Added JEI translation keys for Pulverizer category and tooltips.

Notes:
- Gradle expands `mods.toml` metadata from `gradle.properties`.
- Next step: launch dev client to visually verify JEI category and config effects.
