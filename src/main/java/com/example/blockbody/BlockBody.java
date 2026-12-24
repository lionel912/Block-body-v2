package com.example.blockbody;

import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.ModConfigs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(BlockBody.MODID)
public class BlockBody {
    public static final String MODID = "blockbody";

    public BlockBody(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ModConfigs.SPEC);
        ModAttachments.TYPES.register(modBus);
    }
}
