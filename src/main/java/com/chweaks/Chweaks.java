package com.chweaks;

import com.chweaks.ui.ChweaksConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class Chweaks implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Config.load();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
			dispatcher.register(ClientCommands.literal("chweaks").executes(context -> {
				Minecraft minecraft = context.getSource().getClient();
				minecraft.execute(() -> minecraft.gui.setScreen(new ChweaksConfigScreen(null)));
				return 1;
			}))
		);
		ClientTickEvents.END_CLIENT_TICK.register(Chweaks::onEndTick);
	}

	private static void onEndTick(Minecraft minecraft) {
		AlternateBindings.tick(minecraft);
	}
}
