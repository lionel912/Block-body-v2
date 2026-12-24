package com.example.blockbody.network;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record BodySyncPayload(int entityId, List<ResourceLocation> blocks) implements CustomPacketPayload {
    public static final Type<BodySyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "body_sync"));

    public static final StreamCodec<ByteBuf, BodySyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BodySyncPayload::entityId,
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), BodySyncPayload::blocks,
            BodySyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BodySyncPayload payload, IPayloadContext context) {
        Entity entity = context.player().level().getEntity(payload.entityId());
        if (entity instanceof Player player) {
            player.setData(ModAttachments.BODY,
                    new BodyData(payload.blocks(), 0, ResourceLocation.withDefaultNamespace("air")));
        }
    }
}
