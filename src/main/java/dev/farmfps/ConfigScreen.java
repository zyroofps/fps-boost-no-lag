package dev.farmfps;

import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
	private final Screen parent;
	private StringWidget stats, hooks;
	private int row;

	public ConfigScreen(Screen parent) {
		super(Component.literal("FPS Boost"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		Config c = Optimizer.CONFIG;
		row = 0;
		option(() -> "Entity optimization: " + on(c.entities), () -> c.entities = !c.entities);
		option(() -> "Dropped items: " + on(c.items), () -> c.items = !c.items);
		option(() -> "Aggressive: " + on(c.aggressive), () -> c.aggressive = !c.aggressive);
		option(() -> "Dynamic visibility: " + on(c.dynamic), () -> c.dynamic = !c.dynamic);
		option(() -> "Mode: " + c.profile, () -> c.profile = Config.Profile.values()[(c.profile.ordinal() + 1) % 3]);
		option(() -> "FPS monitor: " + on(c.hud), () -> c.hud = !c.hud);
		option(() -> "Item distance cap: " + c.itemDistance, () -> c.itemDistance = c.itemDistance >= 64 ? 16 : c.itemDistance + 16);
		option(() -> "Mob distance: " + c.entityDistance, () -> c.entityDistance = c.entityDistance >= 256 ? 32 : c.entityDistance + 32);

		int y = 32 + 4 * 24;
		stats = addRenderableWidget(new StringWidget(10, y + 4, width - 20, 10, Component.empty(), font));
		hooks = addRenderableWidget(new StringWidget(10, y + 18, width - 20, 10, Component.empty(), font));
		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 - 75, y + 34, 150, 20).build());
		tick();
	}

	private void option(Supplier<String> label, Runnable change) {
		int x = width / 2 + (row % 2 == 0 ? -155 : 5);
		int y = 32 + (row++ / 2) * 24;
		addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
			change.run();
			b.setMessage(Component.literal(label.get()));
		}).bounds(x, y, 150, 20).build());
	}

	private static String on(boolean value) { return value ? "ON" : "OFF"; }

	@Override
	public void tick() {
		stats.setMessage(Component.literal(FarmFps.stats()));
		hooks.setMessage(Component.literal("Active hooks: culling " + on(Optimizer.cullHook)
				+ ", models " + on(Optimizer.modelHook) + ", shadows " + on(Optimizer.shadowHook)));
	}

	@Override
	public void onClose() {
		Optimizer.CONFIG.save();
		minecraft.gui.setScreen(parent);
	}
}
