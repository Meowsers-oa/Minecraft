package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

public class WorldGenerator {
	private Level level;
	private long seed;
	private int[][] heights;

	private PerlinNoise heightNoise;
	private PerlinNoise mountainNoise;
	private PerlinNoise terrainNoise;
	private PerlinNoise continentNoise;
	private PerlinNoise warpX;
	private PerlinNoise warpZ;
	
	private static final int STEP = 4;
	private float[][][] densityMap;
	
	public void generate(Level level, long seed) {
		this.seed = seed;
		this.level = level;
		this.heights = new int[level.width][level.depth];
		Mathz.setRandomSeed(seed);
		
		this.heightNoise = new PerlinNoise(seed, 72, 3);
		this.mountainNoise = new PerlinNoise(seed + 1, 128, 2);
		this.warpX = new PerlinNoise(seed + 2, 48, 2);
		this.warpZ = new PerlinNoise(seed + 3, 48, 2);
		this.terrainNoise = new PerlinNoise(seed + 4, 32 , 3); 
		this.continentNoise = new PerlinNoise(seed + 5, 32 , 3); 
		
		generateDensityMap();
		
		terrainPass();
		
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
	
	private void generateDensityMap() {
		int width = level.width / STEP + 1;
		int height = level.height / STEP + 1;
		int depth = level.depth / STEP + 1;
		
		densityMap = new float[width][height][depth];
		
		for(int x = 0; x < width; x++) {
			for(int z = 0; z < depth; z++) {
				int blockX = x * STEP;
				int blockZ = z * STEP;
				
				float mountain = getMountain(blockX, blockZ);
				float elevation = getHeight(blockX, blockZ, mountain);
				
				for(int y = 0; y < height; y++) {
					int blockY = y * STEP;
					densityMap[x][y][z] = getDensity(blockX, blockY, blockX, elevation, mountain);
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
		int gridX = x / STEP;
		int gridY = y / STEP;
		int gridZ = z / STEP;
		
		float progressX = (x & STEP) / (float) STEP;
		float progressY = (y & STEP) / (float) STEP;
		float progressZ = (z & STEP) / (float) STEP;
		
		float bottom = interpolateLayer(gridX, gridY, gridZ, progressX, progressZ);
		float top = interpolateLayer(gridX, gridY + 1, gridZ, progressX, progressZ);
		
		return Mathz.lerp(bottom, top, progressY);
	}
	
	// Get mountain intensity
	private float getMountain(int x, int z) {
		float mountain = (float) mountainNoise.sample(x, z);
		return Math.clamp(mountain * 5, 0f, 1f);
	}
	
	// Get estimated height
	private float getHeight(int x, int z, float mountain) {
		float offsetX = (float) warpX.sample(x, z) * 15;
		float offsetZ = (float) warpZ.sample(x, z) * 15;
		
		float height = (float) heightNoise.sample(x + offsetX, z + offsetZ);
		float continent = (float) continentNoise.sample(x, z) * 40;
		
		float hills = height * (5 + mountain * 30);
		float elevation = mountain * mountain * 32;
		
		return 59 + continent + hills + elevation;
	}
	
	private float getDensity(int x, int y, int z, float height, float mountain) {
		float gradient = height - y;
		if(gradient > 0) gradient *= 1.5f;
		float strength = 5 + mountain * 25;
		float terrain = (float) terrainNoise.sample(x, y * 2, z);
		return gradient + terrain * strength;
	}
	
	
	public int getHeightAt(int x, int z) { return this.heights[x][z]; }
	
}
