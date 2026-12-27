package com.chweaks;

import com.chweaks.mixin.KeyMappingAccessor;
import com.chweaks.mixin.ToggleKeyMappingAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ToggleKeyMapping;
import net.minecraft.client.player.LocalPlayer;

public final class AlternateBindings {
	private static final int TYPE_KEY = 0;
	private static final int TYPE_WHEEL_UP = 1;
	private static final int TYPE_WHEEL_DOWN = 2;
	private static final int TYPE_WHEEL_BOTH = 3;
	private static final List<State> STATES = new ArrayList<>();
	// input events drive alt keys directly so quick taps are not missed between ticks
	private static final Map<InputConstants.Key, List<State>> KEY_STATES = new HashMap<>();
	private static int builtRevision = -1;
	private static boolean wheelPulseActive;
	private static double wheelAccumulator;

	private AlternateBindings() {
	}

	public static void onKey(InputConstants.Key key, boolean pressed) {
		Config config = Config.get();
		if (!config.alternateBindings) {
			return;
		}

		if (builtRevision != config.revision()) {
			rebuild(config);
		}

		if (STATES.isEmpty()) {
			return;
		}

		if (pressed) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null || !canUseBinds(minecraft)) {
				return;
			}
		}

		List<State> states = KEY_STATES.get(key);
		if (states == null) {
			return;
		}

		for (State state : states) {
			KeyMapping mapping = state.mapping;
			if (key.equals(((KeyMappingAccessor) mapping).chweaks$getKey())) {
				continue;
			}

			if (pressed) {
				press(state);
			} else {
				release(state);
			}
		}
	}

	public static boolean onScroll(Minecraft minecraft, double yoffset) {
		Config config = Config.get();
		if (!config.alternateBindings || yoffset == 0.0) {
			return false;
		}

		if (builtRevision != config.revision()) {
			rebuild(config);
		}

		if (STATES.isEmpty() || !canUseBinds(minecraft)) {
			return false;
		}

		// accumulate notches so trackpads and fast scrolls keep every press
		if (wheelAccumulator != 0.0 && Math.signum(yoffset) != Math.signum(wheelAccumulator)) {
			wheelAccumulator = 0.0;
		}

		wheelAccumulator += yoffset;
		int notches = (int) wheelAccumulator;
		wheelAccumulator -= notches;
		int count = Math.abs(notches);
		boolean up = yoffset > 0.0;
		boolean matched = false;

		for (State state : STATES) {
			if (!state.matchesWheel(up)) {
				continue;
			}

			matched = true;
			// each notch is a separate press so quick scrolls do not merge
			for (int i = 0; i < count; i++) {
				pressWheel(state);
			}
		}

		return matched;
	}

	public static void tick(Minecraft minecraft) {
		Config config = Config.get();
		if (!config.alternateBindings) {
			if (builtRevision != -1) {
				releaseAll();
				clearStates();
				builtRevision = -1;
			}

			return;
		}

		if (builtRevision != config.revision()) {
			rebuild(config);
		}

		if (!canUseBinds(minecraft)) {
			releaseAll();
			wheelAccumulator = 0.0;
			return;
		}

		releaseWheelPulses();
	}

	private static boolean canUseBinds(Minecraft minecraft) {
		if (!Config.get().alternateBindings || minecraft.player == null || minecraft.level == null || minecraft.gameMode == null) {
			return false;
		}

		if (minecraft.gui.screen() != null || minecraft.gui.overlay() != null || minecraft.isPaused() || !minecraft.isWindowActive()) {
			return false;
		}

		LocalPlayer player = minecraft.player;
		return player.isAlive() && !player.isRemoved() && !player.isSpectator() && !player.isSleeping();
	}

	private static void rebuild(Config config) {
		// release old bindings first so stale alt states never survive a config edit
		releaseAll();
		clearStates();

		for (Map.Entry<String, String> entry : config.alternateBinds.entrySet()) {
			String token = entry.getValue();
			if (token == null || token.isEmpty()) {
				continue;
			}

			KeyMapping mapping = KeyMapping.get(entry.getKey());
			if (mapping == null) {
				continue;
			}

			State state = State.parse(mapping, token);
			if (state == null) {
				continue;
			}

			STATES.add(state);
			if (state.type == TYPE_KEY) {
				KEY_STATES.computeIfAbsent(state.key, ignored -> new ArrayList<>()).add(state);
			}
		}

		builtRevision = config.revision();
	}

	private static void clearStates() {
		STATES.clear();
		KEY_STATES.clear();
		wheelPulseActive = false;
		wheelAccumulator = 0.0;
	}

	private static void releaseAll() {
		for (State state : STATES) {
			if (state.wheelPulse) {
				state.wheelPulse = false;
				((AltHeld) state.mapping).chweaks$setAltHeld(false);
			}

			if (state.held) {
				release(state);
			}
		}

		wheelPulseActive = false;
	}

	private static void releaseWheelPulses() {
		if (!wheelPulseActive) {
			return;
		}

		wheelPulseActive = false;
		for (State state : STATES) {
			if (state.wheelPulse) {
				state.wheelPulse = false;
				((AltHeld) state.mapping).chweaks$setAltHeld(false);
			}
		}
	}

	private static boolean isToggleMode(KeyMapping mapping) {
		// toggle keys only switch state when their toggle option is enabled
		return mapping instanceof ToggleKeyMapping toggle && ((ToggleKeyMappingAccessor) toggle).chweaks$getNeedsToggle().getAsBoolean();
	}

	private static void press(State state) {
		if (state.held) {
			return;
		}

		// alt state is separate so releasing alt never clears a held primary key
		state.held = true;
		KeyMapping mapping = state.mapping;
		KeyMappingAccessor access = (KeyMappingAccessor) mapping;
		access.chweaks$setClickCount(access.chweaks$getClickCount() + 1);

		if (isToggleMode(mapping)) {
			mapping.setDown(true);
		} else {
			((AltHeld) mapping).chweaks$setAltHeld(true);
		}
	}

	private static void release(State state) {
		if (!state.held) {
			return;
		}

		state.held = false;
		KeyMapping mapping = state.mapping;
		if (isToggleMode(mapping)) {
			return;
		}

		((AltHeld) mapping).chweaks$setAltHeld(false);
	}

	private static void pressWheel(State state) {
		// wheel actions have no release event so pulse a hold until the next tick
		KeyMapping mapping = state.mapping;
		KeyMappingAccessor access = (KeyMappingAccessor) mapping;
		access.chweaks$setClickCount(access.chweaks$getClickCount() + 1);

		if (isToggleMode(mapping)) {
			mapping.setDown(true);
		} else {
			((AltHeld) mapping).chweaks$setAltHeld(true);
			state.wheelPulse = true;
			wheelPulseActive = true;
		}
	}

	private static final class State {
		private final KeyMapping mapping;
		private final InputConstants.Key key;
		private final int type;
		private boolean held;
		private boolean wheelPulse;

		private State(KeyMapping mapping, InputConstants.Key key, int type) {
			this.mapping = mapping;
			this.key = key;
			this.type = type;
		}

		private static State parse(KeyMapping mapping, String token) {
			if (AltTokens.WHEEL_UP.equals(token)) {
				return new State(mapping, null, TYPE_WHEEL_UP);
			}

			if (AltTokens.WHEEL_DOWN.equals(token)) {
				return new State(mapping, null, TYPE_WHEEL_DOWN);
			}

			if (AltTokens.WHEEL_BOTH.equals(token)) {
				return new State(mapping, null, TYPE_WHEEL_BOTH);
			}

			try {
				InputConstants.Key key = InputConstants.getKey(token);
				if (key.getValue() <= 0) {
					return null;
				}

				return new State(mapping, key, TYPE_KEY);
			} catch (RuntimeException e) {
				return null;
			}
		}

		private boolean matchesWheel(boolean up) {
			return switch (this.type) {
				case TYPE_WHEEL_UP -> up;
				case TYPE_WHEEL_DOWN -> !up;
				case TYPE_WHEEL_BOTH -> true;
				default -> false;
			};
		}
	}
}
