package net.meowsers.minecraft;

import java.util.Random;

import net.meowsers.minecraft.level.Level;

public class Mathz {

	public static final Random random = new Random(55);
	
	public static int levelIndex(Level level, int x, int y, int z) {
		return (y * level.depth + z) * level.width + x;
	}

	public static int arrayIndex(int x, int y, int z, int width, int depth) {
		return (y * depth + z) * width + x;
	}
	
	public static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}
	
	
	public static void setRandomSeed(long seed) { random.setSeed(seed); }
}
