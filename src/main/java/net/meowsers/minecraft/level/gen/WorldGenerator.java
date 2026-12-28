package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

// Great resource: https://github.com/frankischilling/minecraft-c/blob/main/docs/reference/density.md

public class WorldGenerator {
	private final Level level;
	private int[][] heights;

	private PerlinNoise heightNoise;
	private PerlinNoise roughnessNoise;

	private PerlinNoise terrainNoise;
	private PerlinNoise secondaryNoise;
	private PerlinNoise selectorNoise;
	
	private PerlinNoise caveNoise;
	private PerlinNoise secondaryCaveNoise;
	private PerlinNoise entranceNoise;
	
	private static final float CAVE_WIDTH = 0.85f;
	private static final float ENTRANCE_THRESHOLD = 0.32f;
	private static final int HORIZONTAL_STEP = 4;
	private static final int VERTICAL_STEP = 8;
	private float[][][] densityMap;
	
	public WorldGenerator(Level level) { this.level = level;}
	
	public void generate(long seed) {
		this.heights = new int[level.width][level.depth];
		Mathz.setRandomSeed(seed);
		
		this.heightNoise = new PerlinNoise(seed, 128, 4);
		this.roughnessNoise = new PerlinNoise(seed + 1, 86 , 3);
 	
		this.terrainNoise = new PerlinNoise(seed + 2, 112, 03);
		this.secondaryNoise = new PerlinNoise(seed + 3, 48, 4);
		this.selectorNoise = new PerlinNoise(seed + 4, 48, 4);
		this.caveNoise = new PerlinNoise(seed + 5, 36, 2);
		this.secondaryCaveNoise = new PerlinNoise(seed + 6, 42, 2);
		this.entranceNoise = new PerlinNoise(seed + 7, 48, 2);
		
		generateDensityMap();
		
		terrainPass();
		surfacePass();
		cavesPass();
		new DecorationPass(this.level, this).generate(seed);
	}
	
	
	private void terrainPass() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				for(int y = 0; y < level.height; y++) {
					float density = getInterpolatedDensity(x, y, z);
					if(density >= 0) {
						level.setBlockNoUpdate(x, y, z, Blocks.STONE);
						heights[x][z] = y;
					}
					else level.setBlockNoUpdate(x, y, z, Blocks.AIR);
				}
			} 
		}
	}
	
	private void surfacePass() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				int dirtDepth = Math.round(Mathz.random.nextFloat(3.2f, 4.7f));
				
				for(int y = heights[x][z]; y > heights[x][z] - dirtDepth; y--) {
					if(y == heights[x][z]) level.setBlockNoUpdate(x, y, z, Blocks.GRASS);
					else level.setBlockNoUpdate(x, y, z, Blocks.DIRT);
				}
			}
		}
	}
	
	private void cavesPass() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				int height = getHeightAt(x, z);
				boolean entrance = entranceNoise.sample(x, z) > ENTRANCE_THRESHOLD;

				for(int y = 1; y <= height; y++) {
					float width = CAVE_WIDTH;
					if(!entrance) width *= Math.min(1f, (height - y) / 8f);

					double first = caveNoise.sample(x, y * 1.6, z);
					if(Math.abs(first) >= width) continue;

					double second = secondaryCaveNoise.sample(x, y * 1.6, z);
					if(first * first + second * second < width * width) level.setBlockNoUpdate(x, y, z, Blocks.AIR);
				}
			}
		}
	}
	
	
	
	
	
	private void generateDensityMap() {
		int width = level.width / HORIZONTAL_STEP + 1;
		int height = level.height / VERTICAL_STEP + 1;
		int depth = level.depth / HORIZONTAL_STEP + 1;
		
		densityMap = new float[width][height][depth];
		
		for(int x = 0; x < width; x++) {
			for(int z = 0; z < depth; z++) {
				int blockX = x * HORIZONTAL_STEP;
				int blockZ = z * HORIZONTAL_STEP;
				
				float elevation = getHeight(blockX, blockZ);
				float roughness = getRoughness(blockX, blockZ);
				
				for(int y = 0; y < height; y++) {
					int blockY = y * VERTICAL_STEP;
					densityMap[x][y][z] = getDensity(blockX, blockY, blockZ, elevation, roughness);
				}
			}
		}
	}

	
	private float interpolateLayer(int x, int y, int z, float progressX, float progressZ) {
		float near = Mathz.lerp(densityMap[x][y][z], densityMap[x + 1][y][z], progressX);
		float far = Mathz.lerp(densityMap[x][y][z + 1], densityMap[x + 1][y][z + 1], progressX);
		
		return Mathz.lerp(near, far, progressZ);
	}
	
	private float getInterpolatedDensity(int x, int y, int z) {
		int gridX = x / HORIZONTAL_STEP;
		int gridY = y / VERTICAL_STEP;
		int gridZ = z / HORIZONTAL_STEP;
		
		float progressX = (x % HORIZONTAL_STEP) / (float) HORIZONTAL_STEP;
		float progressY = (y % VERTICAL_STEP) / (float) VERTICAL_STEP;
		float progressZ = (z % HORIZONTAL_STEP) / (float) HORIZONTAL_STEP;
		
		float bottom = interpolateLayer(gridX, gridY, gridZ, progressX, progressZ);
		float top = interpolateLayer(gridX, gridY + 1, gridZ, progressX, progressZ);
		
		return Mathz.lerp(bottom, top, progressY);
	}
	
	// Get the estimated terrain elevation
	private float getHeight(int x, int z) {
		float height = (float) heightNoise.sample(x, z);
		return 64 + height * 32;
	}
	
	private float getRoughness(int x, int z) {
		float roughness = (float) roughnessNoise.sample(x, z);
		return Math.clamp(roughness * 2 + 0.5f, 0f, 1f);
	}
	
	private float getShape(int x, int y, int z, float roughness) {
		float terrain = (float) terrainNoise.sample(x, y * 0.45f, z);
		float detail = (float) secondaryNoise.sample(x, y * 1.35f, z);
		float selector = (float) selectorNoise.sample(x, y * 0.5f, z);

		float rise = Math.clamp((terrain + selector * 0.28f) * 3.2f, 0f, 1f);
		float plateau = rise * (12 + 24 * roughness);
		float detailStrength = 8 + 20 * roughness * rise;

		return plateau + detail * detailStrength + terrain * 7;
	}

	private float getDensity(int x, int y, int z, float height, float roughness) {
		float baseHeight = 64 + (height - 64) * 0.65f;
		float gradient = baseHeight - y;
		if(gradient > 0) gradient *= 2;

		return gradient + getShape(x, y, z, roughness);
	}

	public int getHeightAt(int x, int z) { return this.heights[x][z]; }
	
}
