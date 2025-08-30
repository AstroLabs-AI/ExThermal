# Ex Thermal - Player Guide (Alpha)

Minecraft Forge 1.20.1 | JEI recommended

This guide introduces Ex Thermal’s core systems, early-game progression, and the machines/features available in this alpha build. Use JEI to browse recipes and tooltips for exact data in your pack.

---

## Features at a Glance
- Sieve (power-driven, mesh tiers, multi-output results)
- Catalyst & contamination mechanics for nuclear-flavored gameplay
- FE power integration (debug power option, starter generator)
- Early machines: Pulverizer, Atmospheric Extractor, Coal Generator (alpha)
- JEI integration with detailed tooltips

---

## Getting Started
1) Break stone to get Cobblestone, then use hammers to reduce:
   - Cobble/Stone → Gravel → Sand → Dust.
2) Craft a Sieve and a starter mesh.
3) Provide FE power (debug generator for testing or Coal Generator) to run the Sieve and machines.
4) Use JEI to discover sieve recipes, machine inputs/outputs, and processing costs.

---

## Sieve System
The Sieve consumes FE and time to process inputs into outputs. JEI shows energy, time, and outputs with chances.

- Inventory Layout (JEI mirrors in-game):
  - Mesh slot (top-left): required mesh tier.
  - Input slot (left-middle): the block/item to sieve.
  - Outputs (right): up to 4 results (independent chances per slot).
  - Catalyst (bottom-left): optional filter that speeds up processing.

- Multi-Output (v2):
  - Recipes can yield multiple items. Each output rolls independently.
  - JEI shows “Chance: %s%%” per output on hover.

- Mesh Tiers & Gating:
  - Mesh tiers gate which recipes you can run. Recipes declare a required mesh tag.
  - Tags: `exthermal:mesh_tier/*` (e.g., `exthermal:mesh_tier/string`, `.../copper`, `.../tin`).
  - Examples:
    - Early resources like seeds/flint/clay/dust require the String tier.
    - Iron nugget outputs are gated behind Copper tier.
    - Redstone outputs are gated behind Tin tier.
  - JEI will display the required mesh for each recipe.

#### JSON Example (Sieve v2 recipe)
```json
{
  "type": "exthermal:sieving",
  "input": { "item": "minecraft:sand" },
  "mesh": { "tag": "exthermal:mesh_tier/string" },
  "results": [
    { "item": "minecraft:cactus", "count": 1, "chance": 1.0 },
    { "item": "minecraft:sugar_cane", "count": 1, "chance": 0.10 }
  ],
  "energy": 1200,
  "time": 80
}
```

### Mesh Progression & Crafting (Alpha)
- Progression: String → Flint → Iron → Lead → Diamond → Copper → Tin → Invar → Signalum → Enderium
- Crafting (new tiers, shaped):
  - Pattern: `X X` / ` m ` / `X X` (where `m` = previous mesh)
  - Flint Mesh: `X = flint`, `m = String Mesh`
  - Iron Mesh: `X = iron_ingot`, `m = Flint Mesh`
  - Lead Mesh: `X = #forge:ingots/lead`, `m = Iron Mesh`
  - Diamond Mesh: `X = diamond`, `m = Lead Mesh`

- Catalyst (Optional Filter):
  - Items tagged `exthermal:sieve_catalysts` (e.g., Ceramic Filter) can be placed in the catalyst slot.
  - Effect: Applies time multiplier from config; < 1.0 is faster (default 0.9).
  - JEI hover shows: “Catalyst: Optional filter” and “Speed bonus: %s%% faster”.

### Ceramic Filter (Item)
- Shaped recipe (bricks + string):
  - Pattern: `B B` / ` S ` / `B B` (B = brick, S = string)
- Found in the Ex Thermal creative tab and JEI. Tagged under `exthermal:sieve_catalysts`.

- Contamination (Nuclear Theme):
  - If enabled, inputs tagged `exthermal:contaminating_inputs` will mark outputs contaminated unless the mesh is radiation-safe.
  - Safe meshes are tagged `exthermal:radiation_safe_meshes`.
  - Contaminated outputs receive an NBT boolean key (configurable).
  - JEI shows a small info box above the progress bar; hover it to read contamination rules.

  - JEI Tooltips in Sieve Category:
    - Energy: “Energy: %s FE”
    - Time: “Time: %s ticks”
    - Output chance per slot: “Chance: %s%%”
    - Catalyst details and contamination info as described above.

### Example Sieve Recipes (Alpha)
- Dirt (String mesh):
  - Carrot — 12% (800FE/60t)
  - Potato — 12% (800FE/60t)
  - Beetroot Seeds — 12% (800FE/60t)
  - Wheat Seeds — 100% (400FE/40t)

- Gravel (String mesh):
  - Flint — 100% (800FE/60t)
  - Coal — 100% (1200FE/80t)
  - Multi-output variant: Coal 40% + Flint 15% (1200FE/80t)

- Sand (String mesh):
  - Cactus — 100% (1200FE/80t)
  - Clay Ball — 100% (1200FE/80t)
  - Dust — 100% (1200FE/80t)
  - Sugar Cane — 10% (1200FE/80t)

- Dust (Tin mesh):
  - Redstone — 15% (2400FE/140t)
  - Glowstone Dust — 10% (2400FE/140t)

---

## Power & Energy
- FE Power is required by the Sieve and machines.
- Debug Power (config toggle) can provide free sieve power for testing.
- Starter Generator (Coal Generator) is available for early FE.

### Coal Generator (Alpha)
- Burns vanilla fuel to generate FE.
- UI shows energy buffer and burn progress.
- Suitable for powering early Sieve and basic machines.

---

## Machines (Alpha)
These machines are available in varying degrees (blocks, recipes, and JEI). Check JEI for specific recipes in your pack.

### Pulverizer
- Item → item(s) processing with chance-based secondary outputs.
- Consumes FE and time; values scale with config multipliers.
- JEI category: Pulverizer; hover outputs for chance.

### Atmospheric Extractor
- Extracts basic materials from ambient sources.
- Consumes FE and time; consult JEI for recipes/drop tables in your pack.
- Advancements may hint at early progression (“Aria, Not Aqua”).

### Future Thermal-style Machines (Planned)
- Redstone Furnace (smelting)
- Induction Smelter (alloying; catalysts)
- Compactor/Press (plates/gears/rods)
- Energy Cells and additional dynamos/generators

---

## Tags Reference (Data-Driven Gating)
- Mesh tiers: `exthermal:mesh_tier/*`
- Sieve catalysts: `exthermal:sieve_catalysts`
- Radiation-safe meshes: `exthermal:radiation_safe_meshes`
- Contaminating inputs: `exthermal:contaminating_inputs`

These tags drive recipe eligibility, catalyst acceptance, and contamination behavior.

---

## Config Reference (forge-client/server configs)
Adjust in your generated config file after first run, or via a modpack.

- sieve.timeMultiplier (default 1.0)
- sieve.energyMultiplier (default 1.0)
- sieve.catalyst.ceramicFilter.timeMultiplier (default 0.9)
- sieve.contamination.enabled (default true)
- sieve.contamination.nbtKey (default `exthermal_contaminated`)
- pulverizer.timeMultiplier (default 1.0)
- pulverizer.energyMultiplier (default 1.0)
- atmosphericExtractor.timeMultiplier (default 1.0)
- atmosphericExtractor.energyMultiplier (default 1.0)
- debugPower (enables free sieve power/tools for alpha)
- generatorFEPerTick / generatorCapacity (debug generator)
- coalGenerator.fePerTick / coalGenerator.capacity

Exact keys and ranges are defined in `ModConfigs` and may evolve across versions.

---

## Progression Tips
- Start with String Mesh to bootstrap early drops; upgrade mesh tier to unlock higher-tier outputs.
- Use a catalyst to speed up sieving when power is tight.
- Mind contamination: either disable it in configs for testing, or craft a radiation-safe mesh for hazardous inputs.
- The Pulverizer can improve resource returns and help convert between gravel/sand/dust.
- The Coal Generator provides a simple early FE backbone while you scale automation.

---

## Troubleshooting
- Recipes not showing? Ensure JEI is installed and the correct profile is running.
- No power? Verify your generator has fuel and that cables/IO sides are configured (if applicable).
- Contamination too punishing? Tweak config or use a safe mesh.
- Report issues with logs and config values for faster support.

---

## Credits
- Inspired by Thermal Series design principles.
- Thanks to JEI for recipe browsing and in-world tooling.

Enjoy the wasteland—and stay decontaminated!
