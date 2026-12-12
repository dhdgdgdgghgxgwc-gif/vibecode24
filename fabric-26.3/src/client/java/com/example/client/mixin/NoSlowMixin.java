package com.example.client.mixin;

import com.example.client.Modules;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class NoSlowMixin {
    @Inject(method = "isSlowDueToUsingItem", at = @At("HEAD"), cancellable = true)
    private void disableItemSlowdown(CallbackInfoReturnable<Boolean> info) {
        if (Modules.Module.NO_SLOW.enabled) info.setReturnValue(false);
    }
}
