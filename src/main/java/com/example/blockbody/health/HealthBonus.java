package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class HealthBonus {
    private HealthBonus() {
    }

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "body_health");
    private static final TagKey<Block> TIER_2 = tag("tier_2");
    private static final TagKey<Block> TIER_3 = tag("tier_3");
    private static final TagKey<Block> TIER_4 = tag("tier_4");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, name));
    }

    private static double valueOf(BlockState state) {
        if (state.isAir()) {
            return 0.0;
        }
        if (state.is(TIER_4)) {
            return ModConfigs.TIER4.get();
        }
        if (state.is(TIER_3)) {
            return ModConfigs.TIER3.get();
        }
        if (state.is(TIER_2)) {
            return ModConfigs.TIER2.get();
        }
        return ModConfigs.TIER1.get();
    }

    /** Jumlah bagian tubuh yang terisi blok non-air. */
    public static int filledParts(BodyData data) {
        int count = 0;
        for (BodyPart part : BodyPart.values()) {
            if (!data.state(part).isAir()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Setiap bagian tubuh dihitung sendiri-sendiri berdasarkan tier bloknya.
     * Jadi bonus dipengaruhi sekaligus oleh banyaknya bagian terisi dan jenis/tier blok.
     */
    public static double total(BodyData data) {
        double sum = 0.0;
        for (BodyPart part : BodyPart.values()) {
            sum += valueOf(data.state(part));
        }
        return sum;
    }

    /**
     * Hitung ulang dari nol: modifier lama dibuang dulu, jadi tidak pernah menumpuk.
     * Modifier permanen ikut tersimpan, sehingga darah tidak terpotong saat masuk dunia lagi.
     */
    public static void apply(ServerPlayer player) {
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        double bonus = total(player.getData(ModAttachments.BODY));
        maxHealth.removeModifier(ID);
        if (bonus > 0.0) {
            maxHealth.addPermanentModifier(
                    new AttributeModifier(ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
        // Tidak menyembuhkan; hanya memotong darah yang melebihi batas.
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}
