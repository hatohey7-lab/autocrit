package com.ornek.autocrit.mixin;

import com.ornek.autocrit.AutoCrit;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void autocrit$doAttack(CallbackInfoReturnable<Boolean> cir) {
        if (AutoCrit.onAttack((MinecraftClient) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
