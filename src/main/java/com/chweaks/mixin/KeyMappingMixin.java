package com.chweaks.mixin;

import com.chweaks.AltHeld;
import com.chweaks.AlternateBindings;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements AltHeld {
	@Unique
	private boolean chweaks$altHeld;

	@Override
	public void chweaks$setAltHeld(boolean held) {
		this.chweaks$altHeld = held;
	}

	@Inject(method = "set", at = @At("HEAD"))
	private static void chweaks$onSet(InputConstants.Key key, boolean state, CallbackInfo ci) {
		// alt keys react to the input event before the next tick
		AlternateBindings.onKey(key, state);
	}

	@Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
	private void chweaks$isDown(CallbackInfoReturnable<Boolean> cir) {
		if (this.chweaks$altHeld) {
			cir.setReturnValue(true);
		}
	}
}
