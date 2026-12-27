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
	private PerlinNoise warpX;
	private PerlinNoise warpZ;
	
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
		
		terrainPass();
		
	}
	
	private void terrainPass() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {

				float mountain = getMountain(x, z);
				float height = getHeight(x, z, mountain);
				
				
				for(int y = 0; y < level.height; y++) {
					float density = getDensity(x, y, z, height, mountain);
					if(density >= 0) {
						level.setBlockNoUpdate(x, y, z, Blocks.STONE);
						heights[x][z] = y;
					}
					else level.setBlockNoUpdate(x, y, z, Blocks.AIR);
				}
			} 
		}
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
		
		float hills = height * (5 + mountain * 30);
		float elevation = mountain * mountain * 32;
		
		return 59 + hills + elevation;
	}
	
	private float getDensity(int x, int y, int z, float height, float mountain) {
		float gradient = height - y;
		float strength = 5 + mountain * 25;
		float terrain = (float) terrainNoise.sample(x, y * 2, z);
		return gradient + terrain * strength;
	}
	
	
	public int getHeightAt(int x, int z) { return this.heights[x][z]; }
	
}
