package com.chweaks.mixin;

import com.chweaks.AlternateBindings;
import com.chweaks.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void chweaks$onScroll(long handle, double xoffset, double yoffset, CallbackInfo ci) {
		if (handle == 0L || handle != this.minecraft.getWindow().handle()) {
			return;
		}

		// alt wheel bind wins so its action does not also change the hotbar slot
		if (AlternateBindings.onScroll(this.minecraft, yoffset)) {
			ci.cancel();
			return;
		}

		if (!Config.get().blockHotbarScroll) {
			return;
		}

		if (this.minecraft.gui.screen() != null || this.minecraft.gui.overlay() != null || this.minecraft.player == null || this.minecraft.player.isSpectator()) {
			return;
		}

		ci.cancel();
	}
}
