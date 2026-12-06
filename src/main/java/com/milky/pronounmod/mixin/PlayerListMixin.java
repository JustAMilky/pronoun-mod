package com.milky.pronounmod.mixin;

import com.milky.pronounmod.PronounData;
import com.milky.pronounmod.PronounDisplaySettings;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PlayerList.class)
public class PlayerListMixin {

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

            MinecraftServer server = ((PlayerList) (Object) this).getServer();

            PronounDisplaySettings pronounDisplaySettings =
                PronounDisplaySettings.get(server);

            PronounDisplaySettings.DisplayConfig displayConfig = pronounDisplaySettings.getDisplayConfig(
                recipient.getUUID()
            );

            if (
                message instanceof OutgoingChatMessage.Player playerMessage &&
                displayConfig.showInChat
            ) {
                UUID senderUUID = playerMessage.message().sender();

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
