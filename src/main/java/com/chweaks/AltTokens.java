package com.chweaks;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;

public final class AltTokens {
	public static final String WHEEL_UP = "wheel_up";
	public static final String WHEEL_DOWN = "wheel_down";
	public static final String WHEEL_BOTH = "wheel_both";

	private AltTokens() {
	}

	public static Component display(String token) {
		if (token == null || token.isEmpty()) {
			return Component.translatable("chweaks.binds.none");
		}

		if (WHEEL_UP.equals(token)) {
			return Component.translatable("chweaks.binds.wheel_up");
		}

		if (WHEEL_DOWN.equals(token)) {
			return Component.translatable("chweaks.binds.wheel_down");
		}

		if (WHEEL_BOTH.equals(token)) {
			return Component.translatable("chweaks.binds.wheel_both");
		}

		try {
			return InputConstants.getKey(token).getDisplayName();
		} catch (RuntimeException e) {
			return Component.literal(token);
		}
	}
}
