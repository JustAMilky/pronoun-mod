package com.milky.pronounmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.server.level.ServerPlayer;

@Mixin(ServerPlayer.class)
public interface ServerPlayerInvoker {
    @Invoker ("acceptsChatMessages")
    boolean invokeAcceptsChatMessages();
}
