package com.milky.pronounmod.mixin;

import com.milky.pronounmod.PacketSender;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public class ServerCommonPacketListenerMixin {

    @Unique
    private static final ThreadLocal<Boolean> pronounmod$processing =
        ThreadLocal.withInitial(() -> false);

    @Inject(
        method = "send(Lnet/minecraft/network/protocol/Packet;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void pronounmod$interceptSend(Packet<?> packet, CallbackInfo ci) {
        if (pronounmod$processing.get()) {
            return;
        }

        if (!((Object) this instanceof ServerGamePacketListenerImpl listener)) {
            return;
        }

        ci.cancel();
        pronounmod$processing.set(true);

        try {
            PlayerList playerList = listener
                .getPlayer()
                .getServer()
                .getPlayerList();
            PacketSender.sendPlayerInfo(listener, packet, playerList);
        } finally {
            pronounmod$processing.remove();
        }
    }
}
