package com.example.client.mixin;

import com.example.client.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class VelocityMixin {
    @Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
    private void cancelPlayerVelocity(ClientboundSetEntityMotionPacket packet, CallbackInfo info) {
        var player = Minecraft.getInstance().player;
        if (Modules.Module.VELOCITY.enabled && player != null && packet.id() == player.getId()) info.cancel();
    }
}
