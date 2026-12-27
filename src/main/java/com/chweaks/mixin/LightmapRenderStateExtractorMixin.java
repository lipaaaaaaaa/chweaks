package com.chweaks.mixin;

import com.chweaks.Config;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {
	@Inject(method = "extract", at = @At("TAIL"))
	private void chweaks$fullbright(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
		if (!Config.get().fullbright) {
			return;
		}

		// white ambient light keeps every lightmap texel at full brightness
		renderState.ambientColor = LightmapRenderStateExtractor.WHITE;
		renderState.bossOverlayWorldDarkening = 0.0F;
		renderState.darknessEffectScale = 0.0F;
	}
}
