package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

public class WorldGenerator {
	private Level level;
	private long seed;
	private int[][] heights;

	private PerlinNoise terrainNoise;
	private PerlinNoise mountainNoise;
	
	public void generate(Level level, long seed) {
		this.seed = seed;
		this.level = level;
		this.heights = new int[level.width][level.depth];
		Mathz.setRandomSeed(seed);
		
		this.terrainNoise = new PerlinNoise(seed, 72, 3);
		this.mountainNoise = new PerlinNoise(seed + 1, 128, 2);
		
		terrainPass();
		
	}
	
	private void terrainPass() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				
				float terrain = (float) terrainNoise.sample(x, z);
				float mountain = (float) mountainNoise.sample(x, z);
				mountain = Math.clamp(mountain * 5f, 0f, 1f);
				
				float hills = terrain * (5 + mountain * 30);
				float elevation = mountain * mountain * 32;
				
				heights[x][z] = (int) Math.floor(59 + hills + elevation);
				
				for(int y = 0; y < level.height; y++) {
					if(heights[x][z] >= y) level.setBlockNoUpdate(x, y, z, Blocks.STONE);
					else level.setBlockNoUpdate(x, y, z, Blocks.AIR);
				}
			} 
		}
	}
	
	public int getHeightAt(int x, int z) { return this.heights[x][z]; }
	
}
