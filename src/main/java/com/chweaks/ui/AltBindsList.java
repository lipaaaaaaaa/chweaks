package com.chweaks.ui;

import com.chweaks.AltTokens;
import com.chweaks.Config;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

public class AltBindsList extends ContainerObjectSelectionList<AltBindsList.Entry> {
	private static final int MAIN_WIDTH = 245;
	private static final int CLEAR_WIDTH = 50;
	private final AltBindsScreen screen;

	public AltBindsList(AltBindsScreen screen, Minecraft minecraft) {
		super(minecraft, screen.width, screen.layout.getContentHeight(), screen.layout.getHeaderHeight(), 20);
		this.screen = screen;
		KeyMapping[] mappings = minecraft.options.keyMappings.clone();
		Arrays.sort(mappings);
		KeyMapping.Category previousCategory = null;

		for (KeyMapping mapping : mappings) {
			KeyMapping.Category category = mapping.getCategory();
			if (category != previousCategory) {
				previousCategory = category;
				this.addEntry(new CategoryEntry(category));
			}

			this.addEntry(new KeyEntry(mapping));
		}
	}

	public void refreshEntries() {
		for (Entry entry : this.children()) {
			entry.refreshEntry();
		}
	}

	@Override
	public int getRowWidth() {
		return 310;
	}

	public abstract static class Entry extends ContainerObjectSelectionList.Entry<AltBindsList.Entry> {
		public abstract void refreshEntry();
	}

	public class CategoryEntry extends Entry {
		private final Component name;

		public CategoryEntry(KeyMapping.Category category) {
			this.name = category.label().copy().withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			graphics.centeredText(AltBindsList.this.minecraft.font, this.name, AltBindsList.this.width / 2, this.getContentY() + 4, -1);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of();
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of();
		}

		@Override
		public void refreshEntry() {
		}
	}

	public class KeyEntry extends Entry {
		private final KeyMapping key;
		private final Button mainButton;
		private final Button clearButton;

		public KeyEntry(KeyMapping key) {
			this.key = key;
			this.mainButton = Button.builder(Component.empty(), button -> AltBindsList.this.screen.onMainClick(this.key))
				.bounds(0, 0, MAIN_WIDTH, 20)
				.build();
			this.clearButton = Button.builder(Component.translatable("chweaks.binds.clear"), button -> AltBindsList.this.screen.clearBinding(this.key))
				.bounds(0, 0, CLEAR_WIDTH, 20)
				.build();
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			this.updateMessages();
			int right = AltBindsList.this.getRowRight();
			int y = this.getContentY() - 2;
			int clearX = right - CLEAR_WIDTH;
			int mainX = clearX - 5 - MAIN_WIDTH;
			this.mainButton.setPosition(mainX, y);
			this.clearButton.setPosition(clearX, y);
			this.mainButton.extractRenderState(graphics);
			this.clearButton.extractRenderState(graphics);
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return List.of(this.mainButton, this.clearButton);
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return List.of(this.mainButton, this.clearButton);
		}

		@Override
		public void refreshEntry() {
			this.updateMessages();
		}

		private void updateMessages() {
			Component name = Component.translatable(this.key.getName());

			if (AltBindsList.this.screen.capturingKey() == this.key) {
				this.mainButton.setMessage(Component.translatable("chweaks.binds.listening", name));
				this.clearButton.active = false;
				return;
			}

			String token = Config.get().getAlternate(this.key.getName());
			this.mainButton.setMessage(Component.translatable("chweaks.binds.entry", name, AltTokens.display(token)));
			this.clearButton.active = !token.isEmpty();
		}
	}
}
