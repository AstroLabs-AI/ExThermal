# Ex Thermal - Pulverizer Quick Reference

## JEI Integration
- Category: Pulverizing (`exthermal:pulverizing`)
- Shown in JEI with inputs/outputs, energy, and time
- Catalyst and GUI click area registered
- Code: `integration.jei.category.PulverizerRecipeCategory`, `integration.jei.ExThermalJeiPlugin`

## Config Multipliers (common config)
- Keys:
  - `pulverizer.timeMultiplier` (double, default `1.0`)
  - `pulverizer.energyMultiplier` (double, default `1.0`)
- Location: `run/config/exthermal-common.toml`
- Behavior:
  - Processing time scales by `timeMultiplier` (lower = faster)
  - Total FE scales by `energyMultiplier`
  - FE/t recalculates as `totalFE / time`

Example (TOML):
```toml
[pulverizer]
# Lower is faster
# range: 0.1 ~ 10.0
# default: 1.0
 timeMultiplier = 1.0

# Higher is more total energy
# range: 0.1 ~ 10.0
# default: 1.0
 energyMultiplier = 1.0
```

## Notes
- Recipe type: `ModRecipeTypes.PULVERIZING` -> `exthermal:pulverizing`
- Serializer: `ModRecipeSerializers.PULVERIZING` for `PulverizerRecipe`
- Output slots respect per-slot limits and item max stack sizes
- JEI localization keys are included in `assets/exthermal/lang/en_us.json`

## Sieve v2 (multi-output)
- All Sieve recipes now use `results[]` with explicit `chance` (legacy `result` removed from Ex Thermal data).
- Mesh gating via tags: `exthermal:mesh_tier/string`, `exthermal:mesh_tier/copper`, `exthermal:mesh_tier/tin`.
- JEI shows per-output chances and required mesh in tooltips.
- Full JSON example: see `docs/GUIDE.md` → Sieve System.

See `docs/EXTHERMAL_PLAN.md` for broader roadmap and references.
