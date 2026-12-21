package dev.farmfps;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FarmFps implements ClientModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("farmfps");
	private int ticks;

	@Override
	public void onInitializeClient() {
		Optimizer.CONFIG.load();
		Optimizer.reloadFarmItems();

		KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.farmfps.config", InputConstants.Type.KEYBOARD, InputConstants.KEY_O, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (open.consumeClick()) client.gui.setScreen(new ConfigScreen(null));
			if (++ticks % 10 != 0) return;
			if (client.level != null && Optimizer.CONFIG.dynamic) {
				Optimizer.GOVERNOR.update(client.getFps(), Optimizer.CONFIG.targetFps);
			} else {
				Optimizer.GOVERNOR.reset();
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("farmfps", "stats"), (graphics, delta) -> {
			if (!Optimizer.CONFIG.hud) return;
			var font = Minecraft.getInstance().font;
			graphics.text(font, stats(), 4, 4, 0xFFFFFFFF, true);
		});
	}

	static String stats() {
		return "FPS " + Minecraft.getInstance().getFps()
				+ " | items in view " + Optimizer.lastItems
				+ " | hidden " + (Optimizer.lastCrowdHidden + Optimizer.lastFarHidden)
				+ " | simplified " + Optimizer.lastSimplified
				+ " | mobs hidden " + Optimizer.lastOthers
				+ " | range " + Math.round((Optimizer.CONFIG.dynamic ? Optimizer.GOVERNOR.scale() : 1) * 100) + "%";
	}
}
