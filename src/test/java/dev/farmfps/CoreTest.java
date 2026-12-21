package dev.farmfps;

import dev.farmfps.core.CrowdLimiter;
import dev.farmfps.core.Governor;

public final class CoreTest {
	public static void main(String[] args) {
		CrowdLimiter crowd = new CrowdLimiter();
		for (int frame = 0; frame < 100; frame++) {
			crowd.nextFrame();
			int drawn = 0;
			// 100,000 items: 1,000 blocks, 2 item types, 50 of each per block
			for (int i = 0; i < 100_000; i++) if (crowd.admit(i % 1000, (i / 1000) % 2, 2)) drawn++;
			check(drawn == 4000, "every type in every block keeps exactly 2, got " + drawn);
		}
		Governor g = new Governor();
		for (int i = 0; i < 100; i++) g.update(20, 200);
		check(Math.abs(g.scale() - 0.4) < 1e-9, "floor");
		for (int i = 0; i < 100; i++) g.update(400, 200);
		check(g.scale() == 1.0, "recovery");
		long start = System.nanoTime();
		for (int f = 0; f < 100; f++) {
			crowd.nextFrame();
			for (int i = 0; i < 10_000; i++) crowd.admit(i % 500, i % 3, 2);
		}
		System.out.printf("PASS. 10,000 items: %.3f ms per frame%n", (System.nanoTime() - start) / 1e8);
	}

	private static void check(boolean ok, String message) {
		if (!ok) throw new AssertionError(message);
	}
}
