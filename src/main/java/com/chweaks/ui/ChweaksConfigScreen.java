package com.chweaks.ui;

import com.chweaks.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class ChweaksConfigScreen extends OptionsSubScreen {
	private static final Component TITLE = Component.translatable("chweaks.title");

	public ChweaksConfigScreen(@Nullable Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, TITLE);
	}

	@Override
	protected void addOptions() {
		OptionsList optionsList = this.list;
		if (optionsList == null) {
			return;
		}

		Config config = Config.get();
		optionsList.addHeader(Component.translatable("chweaks.options.features"));
		optionsList.addBig(
			CycleButton.onOffBuilder(config.fullbright)
				.create(Component.translatable("chweaks.option.fullbright"), (button, value) -> {
					config.fullbright = value;
					config.save();
				})
		);
		optionsList.addBig(
			CycleButton.onOffBuilder(config.alwaysSprint)
				.create(Component.translatable("chweaks.option.always_sprint"), (button, value) -> {
					config.alwaysSprint = value;
					config.save();
				})
		);
		optionsList.addBig(
			CycleButton.onOffBuilder(config.blockHotbarScroll)
				.create(Component.translatable("chweaks.option.block_hotbar_scroll"), (button, value) -> {
					config.blockHotbarScroll = value;
					config.save();
				})
		);
		optionsList.addBig(
			CycleButton.onOffBuilder(config.alternateBindings)
				.create(Component.translatable("chweaks.option.alternate_bindings"), (button, value) -> {
					config.alternateBindings = value;
					config.save();
				})
		);
		optionsList.addHeader(Component.translatable("chweaks.options.binds"));
		optionsList.addBig(
			Button.builder(Component.translatable("chweaks.options.open_alternate"), button -> this.minecraft.gui.setScreen(new AltBindsScreen(this)))
				.build()
		);
	}
}
