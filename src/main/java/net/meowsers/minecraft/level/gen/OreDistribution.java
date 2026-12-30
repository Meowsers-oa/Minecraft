package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;

public enum OreDistribution {
	Linear,
	TopBias,
	BottomBias,
	MiddleBias;

	public int getY(int minY, int maxY) {
		int y = Mathz.random.nextInt(minY, maxY);

		return switch(this) {
			case Linear -> y;
			case TopBias -> Math.max(y, Mathz.random.nextInt(minY, maxY));
			case BottomBias -> Math.min(y, Mathz.random.nextInt(minY, maxY));
			case MiddleBias -> (y + Mathz.random.nextInt(minY, maxY)) / 2;};
	}
}