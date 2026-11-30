package com.milky.pronounmod;

import com.milky.pronounmod.mixin.ClientboundPlayerInfoUpdatePacketAccessor;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.scores.PlayerTeam;
import org.slf4j.Logger;

public class PacketSender {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static void sendPlayerInfo(
        ServerGamePacketListenerImpl connection,
        Packet<?> packet,
        PlayerList playerList
    ) {
        switch (packet) {
            case ClientboundPlayerInfoUpdatePacket playerInfoPacket -> {
                var server = playerList.getServer();
                PronounDisplaySettings displaySettings =
                    PronounDisplaySettings.get(server);

                PronounDisplaySettings.DisplayConfig displayConfig =
                    displaySettings.getDisplayConfig(
                        connection.player.getUUID()
                    );

                List<ClientboundPlayerInfoUpdatePacket.Entry> entries =
                    new ArrayList<>(playerInfoPacket.entries());

                if (displayConfig.showInTabList) {
                    PronounData pronounData = PronounData.get(server);

                    for (int i = 0; i < entries.size(); i++) {
                        var e = entries.get(i);

                        String pronouns = null;

                        pronouns = pronounData.getPronouns(e.profileId());

                        if (pronouns == null || pronouns.isEmpty()) {
                            continue;
                        }

                        Component name =
                            e.displayName() != null
                                ? e.displayName()
                                : Component.literal(e.profile().getName());

                        PlayerTeam team = playerList
                            .getServer()
                            .getScoreboard()
                            .getPlayersTeam(e.profile().getName());

                        if (team != null) {
                            name = PlayerTeam.formatNameForTeam(team, name);
                        }

                        Component displayName = Component.empty()
                            .append(name)
                            .append(
                                Component.literal(" (" + pronouns + ")")
                                    .withStyle(ChatFormatting.GRAY)
                                    .withStyle(ChatFormatting.ITALIC)
                            );

                        LOGGER.info(
                            "[Pronoun Mod Send Handler] Player: {}, displayName: {}, team: {}",
                            e.profile().getName(),
                            displayName.getString(),
                            team
                        );

                        entries.set(
                            i,
                            new ClientboundPlayerInfoUpdatePacket.Entry(
                                e.profileId(),
                                e.profile(),
                                e.listed(),
                                e.latency(),
                                e.gameMode(),
                                displayName,
                                e.chatSession()
                            )
                        );
                    }
                }

                ClientboundPlayerInfoUpdatePacket newPacket =
                    new ClientboundPlayerInfoUpdatePacket(
                        playerInfoPacket.actions(),
                        List.of()
                    );

                (
                    (ClientboundPlayerInfoUpdatePacketAccessor) newPacket
                ).pronounmod$setEntries(entries);

                connection.send(newPacket);
                return;
            }
            case ClientboundSetPlayerTeamPacket setPlayerTeamPacket -> {
                for (var teamUpdatePlayerName : setPlayerTeamPacket.getPlayers()) {
                    ServerPlayer player = playerList.getPlayerByName(
                        teamUpdatePlayerName
                    );

                    if (player == null) {
                        continue;
                    }

                    ClientboundPlayerInfoUpdatePacket newPacket =
                        new ClientboundPlayerInfoUpdatePacket(
                            ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME,
                            player
                        );

                    for (var p : playerList.getPlayers()) {
                        PacketSender.sendPlayerInfo(
                            p.connection,
                            newPacket,
                            playerList
                        );
                    }
                }
            }
            default -> {}
        }

        connection.send(packet);
    }
}
