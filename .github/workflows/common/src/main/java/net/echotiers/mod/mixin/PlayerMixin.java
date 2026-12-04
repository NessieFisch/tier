package net.echotiers.mod.mixin;

import net.echotiers.mod.TierConfig;
import net.echotiers.mod.TierData;
import net.echotiers.mod.TierText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Name tag above a player's head (and anywhere else the game uses the player's display name). */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true, require = 0)
    private void echotiers$addTier(CallbackInfoReturnable<Component> cir) {
        if (!TierConfig.get().showAboveHead) return;
        Player self = (Player) (Object) this;
        String tier = TierData.tierFor(self.getName().getString());
        if (tier != null) cir.setReturnValue(TierText.withBar(tier, cir.getReturnValue()));
    }
}
