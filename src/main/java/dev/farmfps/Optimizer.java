package dev.farmfps;

import dev.farmfps.core.CrowdLimiter;
import dev.farmfps.core.Governor;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Render-thread only. Never changes an entity: it only decides what gets drawn. */
public final class Optimizer {
	public static final Config CONFIG = new Config();
	public static final Governor GOVERNOR = new Governor();
	private static final CrowdLimiter CROWD = new CrowdLimiter();
	private static final IdentityHashMap<Item, Boolean> FARM = new IdentityHashMap<>();
	private static Set<String> farmIds = Set.of();

	// Current and last-frame counters
	private static int items, crowdHidden, farHidden, others, simplified;
	public static int lastItems, lastCrowdHidden, lastFarHidden, lastOthers, lastSimplified;
	public static boolean cullHook, modelHook, shadowHook;

	public static void reloadFarmItems() {
		farmIds = Set.of(CONFIG.farmItems.replace(" ", "").split(","));
		FARM.clear();
	}

	public static void beginFrame() {
		lastItems = items;
		lastCrowdHidden = crowdHidden;
		lastFarHidden = farHidden;
		lastOthers = others;
		lastSimplified = simplified;
		items = crowdHidden = farHidden = others = simplified = 0;
		CROWD.nextFrame();
	}

	private static double distanceSq(double x, double y, double z) {
		Entity camera = Minecraft.getInstance().getCameraEntity();
		return camera == null ? 0 : camera.distanceToSqr(x, y, z);
	}

	/** Called only for entities vanilla already considers visible. */
	public static boolean shouldDraw(Entity entity) {
		cullHook = true;
		if (!CONFIG.entities || entity.isCurrentlyGlowing() || entity.hasCustomName()) return true;
		double d = distanceSq(entity.getX(), entity.getY(), entity.getZ());
		double scale = CONFIG.dynamic ? GOVERNOR.scale() : 1.0;

		if (entity instanceof ItemEntity item) {
			if (!CONFIG.items) return true;
			items++;
			// Items within reach are always drawn
			if (d <= CONFIG.nearRadius * CONFIG.nearRadius) return true;
			double range = Math.min(CONFIG.itemDistance, CONFIG.profile.itemDistance) * scale;
			if (d > range * range) {
				farHidden++;
				return false;
			}
			ItemStack stack = item.getItem();
			boolean farm = FARM.computeIfAbsent(stack.getItem(),
					i -> farmIds.contains(BuiltInRegistries.ITEM.getKey(i).toString()));
			int max = farm ? CONFIG.profile.farmPerBlock : CONFIG.profile.perBlock;
			if (CONFIG.aggressive) max = farm ? 1 : Math.min(max, 2);
			long cell = BlockPos.containing(item.getX(), item.getY(), item.getZ()).asLong();
			if (CROWD.admit(cell, ItemStack.hashItemAndComponents(stack), max)) return true;
			crowdHidden++;
			return false;
		}

		// Distant mobs. Players, very large mobs, vehicles and riders are exempt.
		if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.getBbWidth() < 3
				&& !entity.isPassenger() && !entity.isVehicle()) {
			double range = CONFIG.entityDistance * scale;
			if (d > range * range) {
				others++;
				return false;
			}
		}
		return true;
	}

	/** Whether to draw one model for an item stack instead of up to five overlapping copies. */
	public static boolean singleModel(ItemEntity item) {
		modelHook = true;
		if (!CONFIG.entities || !CONFIG.items) return false;
		double range = CONFIG.aggressive ? 0 : CONFIG.profile.fullModelRange;
		if (distanceSq(item.getX(), item.getY(), item.getZ()) <= range * range) return false;
		simplified++;
		return true;
	}

	public static boolean skipShadow(double x, double y, double z) {
		shadowHook = true;
		if (!CONFIG.entities || !CONFIG.items) return false;
		double range = CONFIG.aggressive ? 0 : CONFIG.profile.fullModelRange * 0.66;
		return distanceSq(x, y, z) > range * range;
	}
}
