package com.omninet.mixin;

import com.omninet.OmniNet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Devices Mod GitWeb: sends each address to the archive that still has its pages. */
@Pseudo
@Mixin(targets = "com.ultreon.devices.util.SiteRegistration", remap = false)
public abstract class SiteRegistrationMixin {
    @Inject(method = "getURL", at = @At("RETURN"), cancellable = true, remap = false)
    private static void omninet$route(String website, CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(OmniNet.route(website, cir.getReturnValue()));
    }
}
