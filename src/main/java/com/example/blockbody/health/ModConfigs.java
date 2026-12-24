package com.example.blockbody.health;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Bonus per bagian tubuh dalam poin darah (2 poin = 1 hati). */
public final class ModConfigs {
    private ModConfigs() {
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue TIER1;
    public static final ModConfigSpec.DoubleValue TIER2;
    public static final ModConfigSpec.DoubleValue TIER3;
    public static final ModConfigSpec.DoubleValue TIER4;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("healthBonus");
        TIER1 = builder.comment("Blok biasa").defineInRange("tier1", 1.0, 0.0, 100.0);
        TIER2 = builder.comment("Tag blockbody:tier_2").defineInRange("tier2", 2.0, 0.0, 100.0);
        TIER3 = builder.comment("Tag blockbody:tier_3").defineInRange("tier3", 3.0, 0.0, 100.0);
        TIER4 = builder.comment("Tag blockbody:tier_4").defineInRange("tier4", 4.0, 0.0, 100.0);
        builder.pop();
        SPEC = builder.build();
    }
}
