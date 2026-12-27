package com.chweaks.mixin;

import com.chweaks.Config;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	@Inject(
		method = "aiStep",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/player/ClientInput;tick()V",
			shift = At.Shift.AFTER
		)
	)
	private void chweaks$alwaysSprint(CallbackInfo ci) {
		if (!Config.get().alwaysSprint) {
			return;
		}

		LocalPlayer player = (LocalPlayer) (Object) this;
		Input keys = player.input.keyPresses;
		if (keys.sprint()) {
			return;
		}

		// same as holding sprint so vanilla handles every restriction
		player.input.keyPresses = new Input(
			keys.forward(),
			keys.backward(),
			keys.left(),
			keys.right(),
			keys.jump(),
			keys.shift(),
			true
		);
	}
}
