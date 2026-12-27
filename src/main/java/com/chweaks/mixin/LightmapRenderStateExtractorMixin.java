package com.chweaks.mixin;

import com.chweaks.Config;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {
	@Unique
	private boolean chweaks$fullbrightActive;
	@Unique
	private Vector3fc chweaks$ambientColor = LightmapRenderStateExtractor.WHITE;
	@Unique
	private float chweaks$bossOverlayWorldDarkening;
	@Unique
	private float chweaks$darknessEffectScale;

	@Inject(method = "extract", at = @At("TAIL"))
	private void chweaks$fullbright(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
		if (!Config.get().fullbright) {
			if (!this.chweaks$fullbrightActive) {
				return;
			}

			// restore vanilla light and force a redraw so disabling works while paused
			renderState.ambientColor = this.chweaks$ambientColor;
			renderState.bossOverlayWorldDarkening = this.chweaks$bossOverlayWorldDarkening;
			renderState.darknessEffectScale = this.chweaks$darknessEffectScale;
			renderState.needsUpdate = true;
			this.chweaks$fullbrightActive = false;
			return;
		}

		if (!this.chweaks$fullbrightActive) {
			this.chweaks$fullbrightActive = true;
			this.chweaks$saveVanilla(renderState);
			renderState.needsUpdate = true;
		} else if (renderState.needsUpdate) {
			this.chweaks$saveVanilla(renderState);
		}

		// white ambient light keeps every lightmap texel at full brightness
		renderState.ambientColor = LightmapRenderStateExtractor.WHITE;
		renderState.bossOverlayWorldDarkening = 0.0F;
		renderState.darknessEffectScale = 0.0F;
	}

	@Unique
	private void chweaks$saveVanilla(LightmapRenderState renderState) {
		this.chweaks$ambientColor = renderState.ambientColor;
		this.chweaks$bossOverlayWorldDarkening = renderState.bossOverlayWorldDarkening;
		this.chweaks$darknessEffectScale = renderState.darknessEffectScale;
	}
}
