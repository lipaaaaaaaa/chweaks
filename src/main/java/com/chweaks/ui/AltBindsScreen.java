package com.chweaks.ui;

import com.chweaks.AltTokens;
import com.chweaks.Config;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class AltBindsScreen extends OptionsSubScreen {
	private static final Component TITLE = Component.translatable("chweaks.binds.title");
	private final List<AbstractWidget> footerButtons = new ArrayList<>();
	private AltBindsList bindsList;
	private @Nullable KeyMapping capturing;

	public AltBindsScreen(Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, TITLE);
	}

	@Override
	protected void init() {
		this.layout.removeChildren();
		this.footerButtons.clear();
		this.addTitle();
		this.addContents();
		this.addFooter();
		this.layout.visitWidgets(this::addRenderableWidget);
		this.repositionElements();
	}

	@Override
	protected void addContents() {
		this.bindsList = this.layout.addToContents(new AltBindsList(this, this.minecraft));
	}

	@Override
	protected void addOptions() {
	}

	@Override
	protected void addFooter() {
		if (this.capturing == null) {
			this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).width(200).build());
			return;
		}

		Button wheelUp = Button.builder(Component.translatable("chweaks.binds.wheel_up"), button -> this.bind(AltTokens.WHEEL_UP)).width(58).build();
		Button wheelDown = Button.builder(Component.translatable("chweaks.binds.wheel_down"), button -> this.bind(AltTokens.WHEEL_DOWN)).width(70).build();
		Button wheelBoth = Button.builder(Component.translatable("chweaks.binds.wheel_both"), button -> this.bind(AltTokens.WHEEL_BOTH)).width(70).build();
		Button clear = Button.builder(Component.translatable("chweaks.binds.clear"), button -> this.bind("")).width(44).build();
		Button cancel = Button.builder(Component.translatable("chweaks.binds.cancel"), button -> this.cancelCapture()).width(46).build();
		this.footerButtons.add(wheelUp);
		this.footerButtons.add(wheelDown);
		this.footerButtons.add(wheelBoth);
		this.footerButtons.add(clear);
		this.footerButtons.add(cancel);
		LinearLayout row = LinearLayout.horizontal().spacing(4);
		row.addChild(wheelUp);
		row.addChild(wheelDown);
		row.addChild(wheelBoth);
		row.addChild(clear);
		row.addChild(cancel);
		this.layout.addToFooter(row);
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		if (this.bindsList != null) {
			this.bindsList.updateSize(this.width, this.layout);
		}
	}

	public @Nullable KeyMapping capturingKey() {
		return this.capturing;
	}

	public void onMainClick(KeyMapping mapping) {
		if (this.capturing != null) {
			return;
		}

		this.capturing = mapping;
		this.refreshScreen();
	}

	public void clearBinding(KeyMapping mapping) {
		Config.get().setAlternate(mapping.getName(), "");
		this.bindsList.refreshEntries();
	}

	private void bind(String token) {
		if (this.capturing == null) {
			return;
		}

		Config.get().setAlternate(this.capturing.getName(), token);
		this.capturing = null;
		this.refreshScreen();
	}

	private void cancelCapture() {
		if (this.capturing == null) {
			return;
		}

		this.capturing = null;
		this.refreshScreen();
	}

	private void refreshScreen() {
		double scroll = this.bindsList == null ? 0.0 : this.bindsList.scrollAmount();
		this.rebuildWidgets();
		if (this.bindsList != null) {
			this.bindsList.setScrollAmount(scroll);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.capturing != null) {
			// footer buttons still need clicks while another key is being captured
			for (AbstractWidget button : this.footerButtons) {
				if (button.isMouseOver(event.x(), event.y())) {
					return super.mouseClicked(event, doubleClick);
				}
			}

			this.bind(InputConstants.Type.MOUSE.getOrCreate(event.button()).getName());
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (this.capturing != null) {
			double delta = scrollY != 0.0 ? scrollY : scrollX;
			if (delta > 0.0) {
				this.bind(AltTokens.WHEEL_UP);
			} else if (delta < 0.0) {
				this.bind(AltTokens.WHEEL_DOWN);
			}

			return true;
		}

		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.capturing != null) {
			if (event.isEscape()) {
				this.cancelCapture();
			} else {
				InputConstants.Key key = InputConstants.getKey(event);
				if (!key.equals(InputConstants.UNKNOWN)) {
					this.bind(key.getName());
				}
			}

			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		this.capturing = null;
		super.onClose();
	}
}
