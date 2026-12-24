package com.example.blockbody.command;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.HealthBonus;
import com.example.blockbody.network.ModNetwork;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Locale;

/** /blockbody status | reset [bagian] | set <bagian> <blok> */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyCommand {
    private BodyCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> reset = Commands.literal("reset")
                .executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    save(player, BodyData.createDefault());
                    return 1;
                });
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set")
                .requires(source -> source.hasPermission(2));

        for (BodyPart part : BodyPart.values()) {
            String name = part.name().toLowerCase(Locale.ROOT);
            reset.then(Commands.literal(name)
                    .executes(c -> setPart(c.getSource(), part, Blocks.AIR)));
            set.then(Commands.literal(name)
                    .then(Commands.argument("blok", BlockStateArgument.block(event.getBuildContext()))
                            .executes(c -> setPart(c.getSource(), part,
                                    BlockStateArgument.getBlock(c, "blok").getState().getBlock()))));
        }

        event.getDispatcher().register(Commands.literal("blockbody")
                .then(reset)
                .then(set)
                .then(Commands.literal("status").executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    var data = player.getData(ModAttachments.BODY);
                    double bonus = HealthBonus.total(data);
                    int filled = HealthBonus.filledParts(data);
                    c.getSource().sendSuccess(() -> Component.literal(
                            "Bagian tubuh terisi: " + filled + "/" + BodyPart.values().length
                                    + " | Bonus Max Health: +" + bonus
                                    + " poin darah (" + (bonus / 2.0) + " hati)"), false);
                    return 1;
                })));
    }

    private static int setPart(CommandSourceStack source, BodyPart part, Block block)
            throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        save(player, player.getData(ModAttachments.BODY).withPart(part, block));
        return 1;
    }

    private static void save(ServerPlayer player, BodyData data) {
        player.setData(ModAttachments.BODY, data);
        HealthBonus.apply(player);
        ModNetwork.syncToAll(player);
    }
}
