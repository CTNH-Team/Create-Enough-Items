package com.ctnh.cei.mixin.emi;

import dev.emi.emi.mixinsupport.EmiMixinTransformation;
import dev.emi.emi.runtime.EmiLog;
import dev.emi.emi.runtime.EmiReloadManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ConcurrentModificationException;

/** Prevent optional mixin diagnostics from poisoning EMI's reload-manager initialization. */
@Mixin(value = EmiReloadManager.class, remap = false)
public class EmiReloadManagerMixin {

    @Redirect(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Ldev/emi/emi/mixinsupport/EmiMixinTransformation;preach()V"), require = 1)
    private static void cei$reportMixinsSafely() {
        try {
            // Reporting can load more EMI classes, whose transformation changes the cache
            // being traversed. This can happen even through reentrant class loading.
            EmiMixinTransformation.preach();
        } catch (ConcurrentModificationException exception) {
            EmiLog.warn("Skipped remaining EMI mixin diagnostics because the transformation cache changed during reporting.");
        }
    }
}
