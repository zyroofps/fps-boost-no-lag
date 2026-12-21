package dev.farmfps.core;

/** Shrinks render distances while FPS is low and restores them slowly. */
public final class Governor {
	private double scale = 1.0;

	public double update(int fps, int target) {
		if (fps < target * 0.85) scale = Math.max(0.4, scale - 0.05);
		else if (fps > target * 1.1) scale = Math.min(1.0, scale + 0.02);
		return scale;
	}

	public double scale() { return scale; }

	public void reset() { scale = 1.0; }
}
