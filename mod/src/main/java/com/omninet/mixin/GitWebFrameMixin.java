package com.omninet.mixin;

import com.omninet.OmniNet;
import com.ultreon.devices.api.task.Callback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Devices Mod GitWeb: loads pages through OmniNet, which falls back to the other archives when a page has moved
 * and shows a "site not found" page instead of the raw "404: Not Found" text.
 */
@Pseudo
@Mixin(targets = "com.ultreon.devices.programs.gitweb.component.GitWebFrame", remap = false)
public abstract class GitWebFrameMixin {
    @Shadow(remap = false)
    private Callback<String> loadedCallback;

    @Shadow(remap = false)
    private void generateLayout(String websiteData, boolean dynamic) {
    }

    @Inject(method = "load", at = @At("HEAD"), cancellable = true, remap = false)
    private void omninet$load(String url, CallbackInfo ci) {
        if (!OmniNet.handles(url)) {
            return;
        }
        ci.cancel();
        OmniNet.fetch(url, page -> {
            generateLayout(page, true);
            if (loadedCallback != null) {
                loadedCallback.execute(page, true);
            }
        });
    }
}
