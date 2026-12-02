package com.milky.pronounmod;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class PronounCommand {

    private static void setPronouns(
        String pronouns,
        MinecraftServer server,
        ServerPlayer player
    ) {
        PronounData.get(server).setPronouns(player.getUUID(), pronouns);

        ClientboundPlayerInfoUpdatePacket packet =
            new ClientboundPlayerInfoUpdatePacket(
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                player
            );

        var playerList = server.getPlayerList();

        playerList.broadcastAll(packet);
    }

    private static void clearPronouns(
        MinecraftServer server,
        ServerPlayer player
    ) {
        PronounData.get(server).clearPronouns(player.getUUID());

        ClientboundPlayerInfoUpdatePacket packet =
            new ClientboundPlayerInfoUpdatePacket(
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                player
            );

        var playerList = server.getPlayerList();

        playerList.broadcastAll(packet);
    }

    private static void setShowInTabList(
        CommandContext<CommandSourceStack> context,
        boolean showInTabList
    ) throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        var playerUUID = player.getUUID();
        var server = context.getSource().getServer();
        var playerList = server.getPlayerList();

        PronounDisplaySettings displaySettings = PronounDisplaySettings.get(
            context.getSource().getServer()
        );

        PronounDisplaySettings.DisplayConfig displayConfig =
            displaySettings.getDisplayConfig(playerUUID);

        displayConfig.showInTabList = showInTabList;

        player.connection.send(
            new ClientboundPlayerInfoUpdatePacket(
                EnumSet.of(
                    ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME
                ),
                playerList.getPlayers()
            )
        );

        displaySettings.setDisplayConfig(playerUUID, displayConfig);
    }

    private static void setShowInChat(
        CommandContext<CommandSourceStack> context,
        boolean showInChat
    ) throws CommandSyntaxException {
        var playerUUID = context.getSource().getPlayerOrException().getUUID();

        PronounDisplaySettings displaySettings = PronounDisplaySettings.get(
            context.getSource().getServer()
        );

        PronounDisplaySettings.DisplayConfig displayConfig =
            displaySettings.getDisplayConfig(playerUUID);

        displayConfig.showInChat = showInChat;

        displaySettings.setDisplayConfig(playerUUID, displayConfig);
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("pronouns")
                .then(
                    Commands.literal("set").then(
                        Commands.argument(
                            "pronouns",
                            StringArgumentType.greedyString()
                        ).suggests((context, builder) -> {
                            List<String> presets = List.of(
                                "he/him",
                                "she/her",
                                "they/them",
                                "he/they",
                                "she/they",
                                "they/he",
                                "they/she",
                                "it/its",
                                "any",
                                "none",
                                "xe/xem",
                                "ze/zir",
                                "ze/hir",
                                "ey/em",
                                "fae/faer",
                                "per/per",
                                "ve/ver",
                                "ae/aer",
                                "thon/thons"
                            );

                            String remaining = builder.getRemaining();

                            if (remaining == null || remaining.isBlank()) {
                                return builder.buildFuture();
                            }

                            for (String preset : presets) {
                                if (preset.startsWith(remaining)) {
                                    builder.suggest(preset);
                                }
                            }

                            return builder.buildFuture();
                        }).executes(context -> {
                            String newPronouns = StringArgumentType.getString(
                                context,
                                "pronouns"
                            );

                            if (newPronouns.length() > 11) {
                                context
                                    .getSource()
                                    .sendFailure(
                                        Component.literal(
                                            "[Pronoun Mod] Pronouns must be 11 characters or less."
                                        ).withStyle(ChatFormatting.AQUA)
                                    );
                                return 0;
                            }

                            var player = context
                                .getSource()
                                .getPlayerOrException();

                            setPronouns(
                                newPronouns,
                                context.getSource().getServer(),
                                player
                            );

                            context
                                .getSource()
                                .sendSuccess(
                                    () ->
                                        Component.literal(
                                            "[Pronoun Mod] Your pronouns are now: " +
                                                newPronouns
                                        ).withStyle(ChatFormatting.AQUA),
                                    false
                                );

                            return 1;
                        })
                    )
                )
                .then(
                    Commands.literal("clear").executes(context -> {
                        var player = context.getSource().getPlayerOrException();

                        clearPronouns(context.getSource().getServer(), player);

                        context
                            .getSource()
                            .sendSuccess(
                                () ->
                                    Component.literal(
                                        "[Pronoun Mod] Your pronouns have been cleared."
                                    ).withStyle(ChatFormatting.AQUA),
                                false
                            );

                        return 1;
                    })
                )
                .then(
                    Commands.literal("setother")
                        .requires(source -> source.hasPermission(1))
                        .then(
                            Commands.argument(
                                "player",
                                EntityArgument.player()
                            ).then(
                                Commands.argument(
                                    "pronouns",
                                    StringArgumentType.greedyString()
                                ).executes(context -> {
                                    String newPronouns =
                                        StringArgumentType.getString(
                                            context,
                                            "pronouns"
                                        );

                                    var player = EntityArgument.getPlayer(
                                        context,
                                        "player"
                                    );

                                    setPronouns(
                                        newPronouns,
                                        context.getSource().getServer(),
                                        player
                                    );

                                    context
                                        .getSource()
                                        .sendSuccess(
                                            () ->
                                                Component.literal(
                                                    "[Pronoun Mod] " +
                                                        player
                                                            .getName()
                                                            .getString() +
                                                        "'s pronouns are now: " +
                                                        newPronouns
                                                ).withStyle(
                                                    ChatFormatting.AQUA
                                                ),
                                            false
                                        );

                                    return 1;
                                })
                            )
                        )
                )
                .then(
                    Commands.literal("clearother")
                        .requires(source -> source.hasPermission(1))
                        .then(
                            Commands.argument(
                                "player",
                                EntityArgument.player()
                            ).executes(context -> {
                                var player = EntityArgument.getPlayer(
                                    context,
                                    "player"
                                );

                                clearPronouns(
                                    context.getSource().getServer(),
                                    player
                                );

                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] " +
                                                    player
                                                        .getName()
                                                        .getString() +
                                                    "'s pronouns have been cleared."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );

                                return 1;
                            })
                        )
                )
                .then(
                    Commands.literal("show")
                        .then(
                            Commands.literal("tablist").executes(context -> {
                                setShowInTabList(context, true);

                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] Tab list pronoun displays shown."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                        .then(
                            Commands.literal("chat").executes(context -> {
                                setShowInChat(context, true);
                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] Chat pronoun displays shown."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                        .then(
                            Commands.literal("all").executes(context -> {
                                setShowInTabList(context, true);
                                setShowInChat(context, true);

                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] All pronoun displays shown."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                )
                .then(
                    Commands.literal("hide")
                        .then(
                            Commands.literal("tablist").executes(context -> {
                                setShowInTabList(context, false);

                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] Tab list pronoun displays hidden."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                        .then(
                            Commands.literal("chat").executes(context -> {
                                setShowInChat(context, false);
                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] Chat pronoun displays hidden."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                        .then(
                            Commands.literal("all").executes(context -> {
                                setShowInTabList(context, false);
                                setShowInChat(context, false);

                                context
                                    .getSource()
                                    .sendSuccess(
                                        () ->
                                            Component.literal(
                                                "[Pronoun Mod] All pronoun displays hidden."
                                            ).withStyle(ChatFormatting.AQUA),
                                        false
                                    );
                                return 1;
                            })
                        )
                )
        );
    }
}
