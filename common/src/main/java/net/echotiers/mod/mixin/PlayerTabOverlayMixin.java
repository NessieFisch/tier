package net.echotiers.mod.mixin;

import net.echotiers.mod.TierConfig;
import net.echotiers.mod.TierData;
import net.echotiers.mod.TierText;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Player list (hold TAB). */
@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true, require = 0)
    private void echotiers$addTier(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        if (!TierConfig.get().showInTabList) return;
        String tier = TierData.tierFor(info.getProfile().name());
        if (tier != null) cir.setReturnValue(TierText.withSpace(tier, cir.getReturnValue()));
    }
}
