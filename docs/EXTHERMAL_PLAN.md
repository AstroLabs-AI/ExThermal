# Ex Thermal – Design and Project Plan

Mod ID: `exthermal`
Minecraft: 1.20.1 (Forge 47.4.0)
Group: `com.astrolabs.exthermal`

This document is the single source of truth for vision, scope, architecture, milestones, and checklists for Ex Thermal — a fusion of Ex Nihilo progression with Thermal-style tech, power, and machines.

---

## Vision & Pillars

- Simpler early-game skyblock progression (hammer → sieve → resources).
- Unify with Thermal-style FE power and machines to scale up automation.
- Clear, configurable progression. Discoverability via JEI and an in-game guide.
- Performance-minded. Server-friendly, data-driven content (JSON recipes, tags).

## Scope & Dependencies

- Hard deps: Forge 47.x, MC 1.20.1.
- Optional soft deps (later): JEI/REI for recipes, Patchouli for guidebook.
- Compatibility: Works standalone; integrates with Thermal-like resources if present.

## Current State (baseline)

Code present:
- `Sieve` block, `SieveBlockEntity`, `SieveMenu`, `SieveScreen`.
- Recipe type/serializer: `SieveRecipe` with energy/time, 1 input → 1 result.
- Hammers: convert stone→gravel→sand→dust in-world.
- Items: string mesh + themed meshes (copper/tin/invar/signalum/enderium).
- Basic recipes (dirt→seeds, gravel→flint, sand→dust), tag `exthermal:sieve_meshes`.
- FE is consumed in sieve; dev auto-charges only (no prod power yet).

Gaps for survival alpha:
- Crafting recipes for Sieve + Hammers (and optionally higher meshes).
- Power source decision (external FE vs. temporary generator/debug config).
- A handful more sieve recipes to feel rewarding.

---

## Gameplay Progression Overview

1) Early manual:
- Use hammers to reduce blocks: Cobble/Stone → Gravel → Sand → Dust.
- Sieve inputs with a mesh to obtain starter resources.

2) Power ramp:
- Introduce FE power (external or internal). Sieve and machines consume FE.

3) Machines (Thermal-inspired):
- Pulverizer (ore doubling, gravel/sand/dust conversion, drops).
- Redstone Furnace (smelting), Induction Smelter (alloying), Compactor/Press.
- Magma Crucible/Fluid Infuser (later), Energy Cells, Dynamos/Generators.

4) Automation & scaling:
- Side-configurable IO, upgrades, augments (speed/efficiency/specializations).

---

## Systems & Features (by module)

### A. Ex Nihilo Systems
- Hammers
  - In-world use converts blocks along a chain. Durability-based tools.
  - Future: JSON-driven hammering recipes for flexibility, with block tags.
- Sieve
  - Inventory: input, mesh, output. Consumes FE and time.
  - Meshes define tiers (string → metals). Tiers gate outputs/performance.
  - Multi-output chances implemented (v2) with independent rolls; luck/fortune-like bonuses later; fluid sieving (wet) later.
  - Catalyst & Contamination (nuclear theme):
    - Catalyst slot (single item, index 6) accepts items tagged `exthermal:sieve_catalysts` (e.g., `exthermal:ceramic_filter`).
    - When present, applies time multiplier from config `sieve.catalyst.ceramicFilter.timeMultiplier` (default 0.9; <1.0 = faster).
    - Contamination: if enabled via `sieve.contamination.enabled` (default true), inputs tagged `exthermal:contaminating_inputs` will mark outputs with NBT boolean key `sieve.contamination.nbtKey` (default `exthermal_contaminated`) unless the mesh is tagged `exthermal:radiation_safe_meshes`.
    - Default safe meshes: `exthermal:sieve_mesh_lead`, `exthermal:sieve_mesh_diamond`.
    - Tags wired: `SIEVE_MESHES`, `SIEVE_CATALYSTS`, `RADIATION_SAFE_MESHES`, `CONTAMINATING_INPUTS` in `ModTags`.
    - Ceramic Filter item: Implemented and verified. Shaped recipe `B B` / ` S ` / `B B` (B = `minecraft:brick`, S = `minecraft:string`). Appears in custom creative tab and JEI.
    - Status: Sieve v2 + Ceramic Filter catalyst shipped in 0.1.0-alpha (2025-08-28).

### B. Thermal-style Tech
- Power
  - FE EnergyStorage throughout machines; configurable costs per recipe.
  - Optional starter generator/dynamo for standalone play; or rely on external power.
- Machines
  - Pulverizer: item → item(s) with chance; energy/time costs; side IO.
  - Redstone Furnace: smelting; efficiency/augmentable.
  - Induction Smelter: alloying; catalysts; multiple inputs.
  - Compactor/Press: plate/gear/rod recipes.
  - Energy Cell: basic buffer; IO throughput limits.
  - Later: Magma Crucible, Fluid Infuser, and fluid networks.

### C. Upgrades & Augments
- Slots per machine; JSON-defined augments:
  - Speed (faster time, higher FE/t).
  - Efficiency (less FE/operation).
  - Special (e.g., sieve bonus chance, mesh durability, fortune-like effect).

### D. Worldgen & Resources
- Optional ore generation for copper/tin/etc. (data pack-driven).
- Tags to integrate with other mods’ ingots/dusts/ores.

### E. Integration & UX
- JEI categories: Sieving, Pulverizer, Furnace, etc.
- Patchouli guidebook: progression, recipes, tips.
- Configs: global multipliers (time/FE), enable/disable features, debug power.
- Status: JEI tooltip migration complete; deprecated/removal warnings are suppressed on category overrides; per-output chance and energy/time tooltips retained.

---

## Data & Recipe Schemas

### 1) Legacy Sieve Recipe (compatibility)
```json
{
  "type": "exthermal:sieving",
  "input": { "item": "minecraft:gravel" },
  "result": { "item": "minecraft:flint", "count": 1 },
  "energy": 800,
  "time": 60
}
```
- Implementation: `SieveRecipe` + `SieveBlockEntity.serverTick()`.
- Mesh requirement is enforced by `ModTags.SIEVE_MESHES` (any mesh qualifies).
- Note: Ex Thermal's built-in data no longer uses the single `result` field; this example is kept for legacy compatibility of external datapacks.

### 2) Sieve v2 (multi-output + gating) — Implemented
- Schema supports multiple results with independent chances and mesh tier/tag gates.
```json
{
  "type": "exthermal:sieving",
  "input": { "item": "minecraft:gravel" },
  "mesh": { "tag": "exthermal:mesh_tier/string" },
  "results": [
    { "item": "minecraft:flint", "count": 1, "chance": 0.40 },
    { "item": "minecraft:coal", "count": 1, "chance": 0.15 }
  ],
  "energy": 800,
  "time": 60
}
```
- Notes:
  - Independent rolls per entry: multiple outputs can succeed in one operation.
  - Up to 4 outputs are rendered in the BE/UI and JEI (2x2 grid).
  - JEI shows per-output chance tooltip via key `jei.exthermal.sieve.chance`.
  - If `results` is absent, fallback to single `result` (backwards compatible).
  - `mesh` accepts `{ "item": "..." }` or `{ "tag": "..." }`.
  - Status: Implemented and tested 2025-08-24.
  - Data: All built-in Sieve recipes have been standardized to use `results[]` with explicit `chance`; no legacy `result` is used in Ex Thermal data. Verified 2025-08-28.

### 3) Proposed Hammering Recipe (future)
- JSON-driven block to block/item conversions for better modpack control.
```json
{
  "type": "exthermal:hammering",
  "input": { "tag": "exthermal:hammerables/stone_to_gravel" },
  "result": { "block": "minecraft:gravel" },
  "damage": 1
}
```

### 4) Machine Recipes (future)
- Pulverizer example:
```json
{
  "type": "exthermal:pulverizing",
  "input": { "item": "minecraft:iron_ore" },
  "results": [
    { "item": "exthermal:iron_dust", "count": 2 },
    { "item": "exthermal:nickel_dust", "count": 1, "chance": 0.12 }
  ],
  "energy": 3000,
  "time": 200
}
```

---

## Technical Architecture

- Registries: `ModBlocks`, `ModItems`, `ModBlockEntities`, `ModMenuTypes`, `ModRecipeTypes`, `ModRecipeSerializers`, `ModCreativeTabs`, `ModTags`.
- Block Entities share a common base pattern:
  - `EnergyStorage` with caps, `ItemStackHandler` inventory, progress, `serverTick` loop.
  - Side-configurable IO (future): define `Direction` → IO roles; expose via caps.
  - Redstone control (future): active-only when powered or when allowed by control mode.
- GUI & Sync: `AbstractContainerMenu` + client `Screen` with data slot syncing.
- Performance:
  - Avoid heavy per-tick recipe scans; cache inputs/last recipe where safe.
  - Use tags and indices for fast matching.

---

## Milestones & Roadmap

### M0 – Playable Alpha (Survival)
- Crafting recipes: Sieve, all Hammers, (optionally) higher meshes.
- Power decision: external FE or temporary generator/debug config.
- Add 3–6 extra sieve recipes for variety.
- Basic balance pass (time/FE).

### M1 – QoL & Discovery
- JEI integration for sieving + existing recipes.
- Config: time/FE multipliers, enable-dev-power toggle.
- Loot tables/tags polish; localization for added content.

### M2 – Sieve v2 and Mesh Tiers
- Extend `SieveRecipe` to multi-output/chance.
- Mesh tier gating (`mesh` field) and tiered outcomes.
- Augment: sieve speed/efficiency.

### M3 – First Machines
- Implement Pulverizer BE/Menu/Screen + recipes.
- Redstone Furnace or Compactor as second machine.
  - Side IO + automation basics.
  
  - Status: Pulverizer JEI integration complete (category, recipes, catalyst, click area); verified in dev client 2025-08-25.
  - Status: Baseline pulverizing recipes added — cobblestone→gravel (15% sand secondary), gravel→sand, sand→dust; crafting recipe for Pulverizer added; verified in dev client 2025-08-26.

### M4 – Power & Storage
- Simple Dynamo/Generator block or Energy Cell.
- Throughput configs; visual bars and tooltips parity across machines.

### M5 – Worldgen & Materials
- Optional ore gen for thematics (copper/tin/etc.).
- Add dusts/ingots/plates (if desired) or integrate with tag-based cross-mods.

### M6 – Guidebook & Polish
- Patchouli guidebook: chapters for hammers, sieve tiers, machines.
- Textures/models/BERs for sieve mesh rendering.
- Performance profiling & optimizations.

### M7 – Beta & Balancing
- Content sweep, numbers tuning, translations, bugfixes.
- Release candidates.

---

## Checklists

### Alpha (M0) Checklist
- [x] Add `data/exthermal/recipes/sieve.json` (crafting recipe).
- [x] Add `data/exthermal/recipes/hammer_*.json` for each hammer.
- [x] Decide power path (temporary debug generator for alpha).
- [x] Add extra sieve recipes (dust/gravel/sand) for variety.
- [x] Sanity test: place → power → run → loot → crafting loop.

### M1 Checklist
- [x] Config multipliers (time/FE) and debug power toggle wired into Sieve.
- [x] JEI integration for sieving recipes.
- [x] Localization for added content.

### Systems
- [x] Sieve v2: schema, serializer, data migration.
- [x] Mesh tiers and gating via tags.
- [ ] Augments: registry, slots, effects.
- [ ] Machine framework: base BE, menus, screens, side IO.
- [ ] JEI categories + Patchouli book.

---

## Mesh Gating & Testing (M0 result)
- Mesh gating implemented via optional `mesh` field in `exthermal:sieving` recipes.
- Hierarchical tags under `data/exthermal/tags/items/mesh_tier/` gate tiers:
  - string → includes string and all higher meshes
  - copper → includes copper and higher
  - tin → includes tin and higher
- Current gates:
  - Seeds, flint, clay, dust → string tier
  - Iron nugget → copper tier
  - Redstone → tin tier
- Additional variety added (string tier unless noted):
  - Gravel → coal
  - Dirt → carrot, potato, beetroot seeds, wheat seeds
  - Dirt → melon seeds, pumpkin seeds
  - Sand → cactus, clay ball, dust
  - Dust → bone meal
- Test steps (dev): place `exthermal:sieve` (+ `exthermal:debug_generator` if needed), try inputs with string/copper/tin meshes.
- Expected: string blocks iron/redstone; copper allows iron; tin allows redstone.
- Status: Verified in-game on 2025-08-24.

## Config Multipliers & Debug Power (M1)
- Keys (common): `sieve.timeMultiplier` (double), `sieve.energyMultiplier` (double)
- Key (debug): `debug.debugPower` (boolean)
- Defaults: `1.0`, `1.0`, `true`
- Location: `run/config/exthermal-common.toml`
- Behavior:
  - Time scales by `timeMultiplier` (lower = faster).
  - Total FE scales by `energyMultiplier`; FE/t recalculated as `totalFE / time`.
  - When `debugPower` is true, sieve auto-charges each tick and the Debug Generator produces FE.
- Test:
  1) Start client once to generate config, then quit.
  2) Edit values and relaunch.
  3) Run a sieve recipe (e.g., gravel → coal) and observe progress duration and FE draw reflect multipliers.

## Pulverizer Config Multipliers (M3)
- Keys (common): `pulverizer.timeMultiplier` (double), `pulverizer.energyMultiplier` (double)
- Defaults: `1.0`, `1.0`
- Location: `run/config/exthermal-common.toml`
- Behavior:
  - Time scales by `pulverizer.timeMultiplier` (lower = faster).
  - Total FE scales by `pulverizer.energyMultiplier`; FE/t recalculated as `totalFE / time`.

## Open Questions
- Power for alpha: rely on external FE or include a temporary generator/debug option?
- Mesh durability vs. permanent meshes? If durable, what repair or crafting loop?
- Multi-output semantics: independent rolls vs. weighted pick? Stacking chances?
- Scope of Thermal-like materials (add our own vs. rely on tag integration)?

---

## Contribution & Versioning
- SemVer tagging (`1.0.0-alpha.N`, `1.0.0-beta.N`, `1.0.0`).
- Branches: `main` (stable), `dev` (active), feature branches per module.
- PR checklist: tests, data validation, localization, JEI entries, configs.

Current version: `0.1.0-alpha` (2025-08-28). Next: continue adding machines and balance passes.

## Release & Packaging
- Build: Gradle `jar` → `reobfJar`.
- Artifacts include metadata, license, and changelog.

---

## References (code names)
- Sieve BE tick: `SieveBlockEntity.serverTick()`.
- Sieve menu sync: `SieveMenu` data slots.
- Mesh tag: `ModTags.SIEVE_MESHES` + `data/exthermal/tags/items/sieve_meshes.json`.
- Recipe types: `ModRecipeTypes`, serializers: `ModRecipeSerializers`.

- JEI: `integration.jei.category.PulverizerRecipeCategory`, `integration.jei.ExThermalJeiPlugin` (Pulverizer category, catalyst, click area).
- Lang: `assets/exthermal/lang/en_us.json` includes Pulverizer JEI strings.

---

This plan evolves with feedback. Update this file alongside implementation PRs.
