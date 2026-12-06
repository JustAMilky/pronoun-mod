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
                    Commands.literal("set")
                        .then(
                            Commands.argument(
                                "pronouns",
                                StringArgumentType.greedyString()
                            )
                                .requires(source ->
                                    ServerConfig.CONFIG.customEntryAllowed.get()
                                )
                                .executes(context -> {
                                    String newPronouns =
                                        StringArgumentType.getString(
                                            context,
                                            "pronouns"
                                        );

                                    var maxLength =
                                        ServerConfig.CONFIG.maxEntryLength.get();

                                    if (newPronouns.length() > maxLength) {
                                        context
                                            .getSource()
                                            .sendFailure(
                                                Component.literal(
                                                    "[Pronoun Mod] Pronouns must be " +
                                                        maxLength +
                                                        " characters or less."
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
                                                ).withStyle(
                                                    ChatFormatting.AQUA
                                                ),
                                            false
                                        );

                                    return 1;
                                })
                        )
                        .then(
                            Commands.argument(
                                "subjective",
                                StringArgumentType.word()
                            )

                                .suggests((context, builder) -> {
                                    var presets =
                                        ServerConfig.CONFIG.subjectiveWhitelist.get();
                                    String remainingSubjective =
                                        builder.getRemaining();
                                    for (String preset : presets) {
                                        if (
                                            preset.startsWith(
                                                remainingSubjective
                                            ) ||
                                            preset.isBlank()
                                        ) {
                                            builder.suggest(preset);
                                        }
                                    }
                                    return builder.buildFuture();
                                })
                                .requires(
                                    source ->
                                        !ServerConfig.CONFIG.customEntryAllowed.get()
                                )
                                .executes(context -> {
                                    String subjective =
                                        StringArgumentType.getString(
                                            context,
                                            "subjective"
                                        );

                                    if (
                                        !ServerConfig.CONFIG.subjectiveWhitelist
                                            .get()
                                            .contains(subjective)
                                    ) {
                                        context
                                            .getSource()
                                            .sendFailure(
                                                Component.literal(
                                                    "[Pronoun Mod] The pronoun you typed was not whitelisted. Refer to the suggestions to see what you can and can't enter."
                                                ).withStyle(ChatFormatting.AQUA)
                                            );
                                        return 0;
                                    }

                                    var player = context
                                        .getSource()
                                        .getPlayerOrException();

                                    setPronouns(
                                        subjective,
                                        context.getSource().getServer(),
                                        player
                                    );

                                    context
                                        .getSource()
                                        .sendSuccess(
                                            () ->
                                                Component.literal(
                                                    "[Pronoun Mod] Your pronouns are now: " +
                                                        subjective
                                                ).withStyle(
                                                    ChatFormatting.AQUA
                                                ),
                                            false
                                        );

                                    return 1;
                                })
                                .then(
                                    Commands.argument(
                                        "objective",
                                        StringArgumentType.word()
                                    )
                                        .suggests((context, builder) -> {
                                            var presets =
                                                ServerConfig.CONFIG.objectiveWhitelist.get();
                                            String remainingObjective =
                                                builder.getRemaining();
                                            for (String preset : presets) {
                                                if (
                                                    preset.startsWith(
                                                        remainingObjective
                                                    ) ||
                                                    preset.isBlank()
                                                ) {
                                                    builder.suggest(preset);
                                                }
                                            }
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            String subjective =
                                                StringArgumentType.getString(
                                                    context,
                                                    "subjective"
                                                );

                                            String objective =
                                                StringArgumentType.getString(
                                                    context,
                                                    "objective"
                                                );

                                            if (
                                                !ServerConfig.CONFIG.subjectiveWhitelist
                                                    .get()
                                                    .contains(subjective) ||
                                                !ServerConfig.CONFIG.objectiveWhitelist
                                                    .get()
                                                    .contains(objective)
                                            ) {
                                                context
                                                    .getSource()
                                                    .sendFailure(
                                                        Component.literal(
                                                            "[Pronoun Mod] One or both of the pronouns you typed were not whitelisted. Refer to the suggestions to see what you can and can't enter."
                                                        ).withStyle(
                                                            ChatFormatting.AQUA
                                                        )
                                                    );
                                                return 0;
                                            }
                                            var player = context
                                                .getSource()
                                                .getPlayerOrException();

                                            setPronouns(
                                                subjective + "/" + objective,
                                                context.getSource().getServer(),
                                                player
                                            );

                                            context
                                                .getSource()
                                                .sendSuccess(
                                                    () ->
                                                        Component.literal(
                                                            "[Pronoun Mod] Your pronouns are now: " +
                                                                subjective +
                                                                "/" +
                                                                objective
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
