package dev.farmfps;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
	public enum Profile {
		QUALITY(8, 6, 24, 64), BALANCED(4, 2, 12, 48), EXTREME(2, 1, 0, 32);

		public final int perBlock, farmPerBlock, fullModelRange, itemDistance;

		Profile(int perBlock, int farmPerBlock, int fullModelRange, int itemDistance) {
			this.perBlock = perBlock;
			this.farmPerBlock = farmPerBlock;
			this.fullModelRange = fullModelRange;
			this.itemDistance = itemDistance;
		}
	}

	public boolean entities = true, items = true, aggressive = false, dynamic = true, hud = false;
	public Profile profile = Profile.BALANCED;
	public int itemDistance = 64, entityDistance = 96, nearRadius = 3, targetFps = 200;
	public String farmItems = "minecraft:bamboo,minecraft:bone,minecraft:bone_meal";

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("farmfps.properties");
	}

	public void load() {
		if (!Files.exists(file())) return;
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(file())) {
			p.load(r);
			entities = bool(p, "entities", entities);
			items = bool(p, "items", items);
			aggressive = bool(p, "aggressive", aggressive);
			dynamic = bool(p, "dynamic", dynamic);
			hud = bool(p, "hud", hud);
			profile = Profile.valueOf(p.getProperty("profile", profile.name()));
			itemDistance = num(p, "itemDistance", itemDistance, 16, 128);
			entityDistance = num(p, "entityDistance", entityDistance, 32, 256);
			nearRadius = num(p, "nearRadius", nearRadius, 2, 16);
			targetFps = num(p, "targetFps", targetFps, 30, 500);
			farmItems = p.getProperty("farmItems", farmItems);
		} catch (IOException | IllegalArgumentException e) {
			FarmFps.LOG.warn("Could not read config, using defaults for the rest", e);
		}
	}

	public void save() {
		Properties p = new Properties();
		p.setProperty("entities", "" + entities);
		p.setProperty("items", "" + items);
		p.setProperty("aggressive", "" + aggressive);
		p.setProperty("dynamic", "" + dynamic);
		p.setProperty("hud", "" + hud);
		p.setProperty("profile", profile.name());
		p.setProperty("itemDistance", "" + itemDistance);
		p.setProperty("entityDistance", "" + entityDistance);
		p.setProperty("nearRadius", "" + nearRadius);
		p.setProperty("targetFps", "" + targetFps);
		p.setProperty("farmItems", farmItems);
		try (Writer w = Files.newBufferedWriter(file())) {
			p.store(w, "FarmFPS");
		} catch (IOException e) {
			FarmFps.LOG.warn("Could not save config", e);
		}
	}

	private static boolean bool(Properties p, String key, boolean def) {
		return Boolean.parseBoolean(p.getProperty(key, "" + def));
	}

	private static int num(Properties p, String key, int def, int min, int max) {
		return Math.clamp(Integer.parseInt(p.getProperty(key, "" + def).trim()), min, max);
	}
}
