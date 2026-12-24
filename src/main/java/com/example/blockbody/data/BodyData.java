package com.example.blockbody.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Blok tiap bagian tubuh. "air" berarti bagian normal (skin asli). */
public record BodyData(List<ResourceLocation> blocks, int next, ResourceLocation last) {
    private static final ResourceLocation NONE = ResourceLocation.withDefaultNamespace("air");

    public static final Codec<BodyData> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().fieldOf("blocks").forGetter(BodyData::blocks),
            Codec.INT.fieldOf("next").forGetter(BodyData::next),
            ResourceLocation.CODEC.fieldOf("last").forGetter(BodyData::last)
    ).apply(i, BodyData::new));

    public static BodyData createDefault() {
        List<ResourceLocation> ids = new ArrayList<>();
        for (int n = 0; n < BodyPart.values().length; n++) {
            ids.add(NONE);
        }
        return new BodyData(List.copyOf(ids), 0, NONE);
    }

    public BlockState state(BodyPart part) {
        ResourceLocation id = part.ordinal() < blocks.size() ? blocks.get(part.ordinal()) : NONE;
        return BuiltInRegistries.BLOCK.get(id).defaultBlockState();
    }

    private List<ResourceLocation> copyIds() {
        List<ResourceLocation> ids = new ArrayList<>();
        for (BodyPart part : BodyPart.values()) {
            ids.add(BuiltInRegistries.BLOCK.getKey(state(part).getBlock()));
        }
        return ids;
    }

    /** Isi bagian kosong dulu, lalu bergiliran. Blok yang sama berturut-turut diabaikan. */
    public BodyData withNewBlock(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (id.equals(last)) {
            return this;
        }
        int size = BodyPart.values().length;
        List<ResourceLocation> ids = copyIds();
        int index = ids.indexOf(NONE);
        if (index < 0) {
            index = Math.floorMod(next, size);
        }
        ids.set(index, id);
        return new BodyData(List.copyOf(ids), (index + 1) % size, id);
    }

    /** Pasang atau lepas (air) satu bagian. */
    public BodyData withPart(BodyPart part, Block block) {
        List<ResourceLocation> ids = copyIds();
        ids.set(part.ordinal(), BuiltInRegistries.BLOCK.getKey(block));
        return new BodyData(List.copyOf(ids), next, NONE);
    }
}
