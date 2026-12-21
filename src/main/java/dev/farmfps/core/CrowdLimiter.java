package dev.farmfps.core;

/** Counts entities per (block, item type) each frame. Allocation-free except when it grows. */
public final class CrowdLimiter {
	private long[] keys = new long[1024];
	private int[] counts = new int[1024];
	private int[] stamps = new int[1024];
	private int frame = 1;
	private int size;

	public void nextFrame() {
		size = 0;
		if (++frame == 0) {
			java.util.Arrays.fill(stamps, 0);
			frame = 1;
		}
	}

	/** True if this item should be drawn: fewer than max of its kind already drawn in its block. */
	public boolean admit(long blockPos, int itemHash, int max) {
		if (size * 2 >= keys.length) grow();
		long key = mix(blockPos + mix(itemHash));
		int i = slot(key);
		if (stamps[i] != frame) {
			stamps[i] = frame;
			keys[i] = key;
			counts[i] = 0;
			size++;
		}
		return counts[i]++ < max;
	}

	private int slot(long key) {
		int mask = keys.length - 1;
		int i = (int) key & mask;
		while (stamps[i] == frame && keys[i] != key) i = (i + 1) & mask;
		return i;
	}

	private void grow() {
		long[] oldKeys = keys;
		int[] oldCounts = counts, oldStamps = stamps;
		keys = new long[oldKeys.length * 2];
		counts = new int[keys.length];
		stamps = new int[keys.length];
		for (int j = 0; j < oldKeys.length; j++) {
			if (oldStamps[j] != frame) continue;
			int i = slot(oldKeys[j]);
			keys[i] = oldKeys[j];
			counts[i] = oldCounts[j];
			stamps[i] = frame;
		}
	}

	private static long mix(long z) {
		z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
		z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
		return z ^ (z >>> 31);
	}
}
