package com.example.blockbody.data;

import com.example.blockbody.BlockBody;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private ModAttachments() {
    }

    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BlockBody.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BodyData>> BODY =
            TYPES.register("body", () -> AttachmentType.builder(() -> BodyData.createDefault())
                    .serialize(BodyData.CODEC)
                    .copyOnDeath()
                    .build());
}
