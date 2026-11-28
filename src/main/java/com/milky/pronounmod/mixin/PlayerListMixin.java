package com.milky.pronounmod.mixin;

import com.milky.pronounmod.PacketSender;
import com.milky.pronounmod.PronounData;
import com.mojang.logging.LogUtils;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PlayerList.class)
public class PlayerListMixin {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Redirect(
        method = "placeNewPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"
        )
    )
    private void redirectSend(
        ServerGamePacketListenerImpl connection,
        Packet<?> packet
    ) {
        PacketSender.sendPlayerInfo(connection, packet, (PlayerList) (Object) this);
    }

    @Redirect(
        method = "broadcastAll(Lnet/minecraft/network/protocol/Packet;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"
        )
    )
    private void redirectBroadcastSend(
        ServerGamePacketListenerImpl connection,
        Packet<?> packet
    ) {
        PacketSender.sendPlayerInfo(connection, packet, (PlayerList) (Object) this);
    }

    @Redirect(
        method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;sendChatMessage(Lnet/minecraft/network/chat/OutgoingChatMessage;ZLnet/minecraft/network/chat/ChatType$Bound;)V"
        )
    )
    private void redirectBroadcastChatMessage(
        ServerPlayer recipient,
        OutgoingChatMessage message,
        boolean filtered,
        ChatType.Bound boundType
    ) {
        boolean accepts = (
            (ServerPlayerInvoker) (Object) recipient
        ).invokeAcceptsChatMessages();

        if (accepts) {
            String pronouns = null;

            if (message instanceof OutgoingChatMessage.Player playerMessage) {
                UUID senderUUID = playerMessage.message().sender();

                MinecraftServer server = (
                    (PlayerList) (Object) this
                ).getServer();

                pronouns = PronounData.get(server).getPronouns(senderUUID);
            }

            Component displayName =
                pronouns != null
                    ? Component.empty()
                          .append(boundType.name())
                          .append(
                              Component.literal(" (" + pronouns + ")")
                                  .withStyle(ChatFormatting.GRAY)
                                  .withStyle(ChatFormatting.ITALIC)
                          )
                    : boundType.name();

            ChatType.Bound newBound = new ChatType.Bound(
                boundType.chatType(),
                displayName,
                boundType.targetName()
            );

            message.sendToPlayer(recipient, filtered, newBound);
        }
    }
}
