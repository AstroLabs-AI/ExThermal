package com.astrolabs.exthermal.registry;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfigs {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue DEBUG_POWER;
    public static final ForgeConfigSpec.IntValue GENERATOR_FE_TICK;
    public static final ForgeConfigSpec.IntValue GENERATOR_CAPACITY;
    public static final ForgeConfigSpec.IntValue COALGEN_FE_TICK;
    public static final ForgeConfigSpec.IntValue COALGEN_CAPACITY;
    public static final ForgeConfigSpec.DoubleValue SIEVE_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue SIEVE_ENERGY_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue SIEVE_CATALYST_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue SIEVE_CONTAMINATION_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<String> SIEVE_CONTAMINATED_NBT_KEY;
    public static final ForgeConfigSpec.DoubleValue PULVERIZER_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue PULVERIZER_ENERGY_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ATMOSPHERIC_EXTRACTOR_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue ATMOSPHERIC_EXTRACTOR_ENERGY_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("debug");
        DEBUG_POWER = builder
                .comment("Enable built-in debug power for alpha: provides free sieve power and enables the debug generator to produce FE.")
                .define("debugPower", false);
        GENERATOR_FE_TICK = builder
                .comment("FE per tick produced by the Debug Generator when debugPower is enabled.")
                .defineInRange("generatorFEPerTick", 80, 1, 100000);
        GENERATOR_CAPACITY = builder
                .comment("Internal FE capacity of the Debug Generator.")
                .defineInRange("generatorCapacity", 100000, 1000, Integer.MAX_VALUE);
        builder.pop();

        builder.push("coalGenerator");
        COALGEN_FE_TICK = builder
                .comment("FE per tick produced by the Coal Generator while burning fuel.")
                .defineInRange("fePerTick", 40, 1, 100000);
        COALGEN_CAPACITY = builder
                .comment("Internal FE capacity of the Coal Generator.")
                .defineInRange("capacity", 100000, 1000, Integer.MAX_VALUE);
        builder.pop();

        builder.push("sieve");
        SIEVE_TIME_MULTIPLIER = builder
                .comment("Global multiplier for sieve processing time. 1.0 = default speed. Lower is faster.")
                .defineInRange("timeMultiplier", 1.0, 0.1, 10.0);
        SIEVE_ENERGY_MULTIPLIER = builder
                .comment("Global multiplier for sieve energy consumption. 1.0 = default cost.")
                .defineInRange("energyMultiplier", 1.0, 0.1, 10.0);
        SIEVE_CATALYST_TIME_MULTIPLIER = builder
                .comment("Time multiplier applied when a valid sieve catalyst (e.g., ceramic filter) is installed. < 1.0 is faster.")
                .defineInRange("catalyst.ceramicFilter.timeMultiplier", 0.9, 0.1, 1.0);
        SIEVE_CONTAMINATION_ENABLED = builder
                .comment("If true, inputs tagged as contaminating will mark outputs as contaminated unless a radiation-safe mesh is used.")
                .define("contamination.enabled", true);
        SIEVE_CONTAMINATED_NBT_KEY = builder
                .comment("NBT boolean key set on contaminated outputs when contamination is enabled.")
                .define("contamination.nbtKey", "exthermal_contaminated");
        builder.pop();

        builder.push("pulverizer");
        PULVERIZER_TIME_MULTIPLIER = builder
                .comment("Global multiplier for pulverizer processing time. 1.0 = default speed. Lower is faster.")
                .defineInRange("timeMultiplier", 1.0, 0.1, 10.0);
        PULVERIZER_ENERGY_MULTIPLIER = builder
                .comment("Global multiplier for pulverizer energy consumption. 1.0 = default cost.")
                .defineInRange("energyMultiplier", 1.0, 0.1, 10.0);
        builder.pop();

        builder.push("atmosphericExtractor");
        ATMOSPHERIC_EXTRACTOR_TIME_MULTIPLIER = builder
                .comment("Global multiplier for atmospheric extractor processing time. 1.0 = default speed. Lower is faster.")
                .defineInRange("timeMultiplier", 1.0, 0.1, 10.0);
        ATMOSPHERIC_EXTRACTOR_ENERGY_MULTIPLIER = builder
                .comment("Global multiplier for atmospheric extractor energy consumption. 1.0 = default cost.")
                .defineInRange("energyMultiplier", 1.0, 0.1, 10.0);
        builder.pop();

        SPEC = builder.build();
    }
}
