package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.features.TreeFeature;

public class DecorationPass {
	private final Level level;
	private final WorldGenerator mainGenerator;
	
	// I'm pulling these numbers straight out of my ass btw
	// The chances are: 1 in N
	private static final int GRASS_CHANCE = 15;
	private static final int GRASS_PATCH_CHANCE = 200;
	private static final int FLOWER_CHANCE = 200;
	private static final int FLOWER_PATCH_CHANCE = 500;
	private static final int TREE_CHANCE = 350;
	
	public DecorationPass(Level level, WorldGenerator generator) { this.level = level; this.mainGenerator = generator; }
	
	public void generate() {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				
				int y = this.mainGenerator.getHeightAt(x, z) + 1;
				
				if(Mathz.random.nextInt(GRASS_CHANCE) == 1) placeGrass(x, y, z);
				else if(Mathz.random.nextInt(FLOWER_CHANCE) == 1) placeFlower(x, y, z);
				else if(Mathz.random.nextInt(FLOWER_PATCH_CHANCE) == 1) placePatch(x, z, 5, 9, Blocks.ROSE, Blocks.DANDELION);
				else if(Mathz.random.nextInt(TREE_CHANCE) == 1) placeTree(x, y, z);
				else if(Mathz.random.nextInt(GRASS_PATCH_CHANCE) == 1) placePatch(x, z, 7, 18, Blocks.TALL_GRASS);
			}
		}
	}

	private boolean canGenerate(int x, int y, int z) {
		return this.level.getBlock(x, y - 1, z) == Blocks.GRASS;
	}
	
	private void placeGrass(int x, int y, int z) {
		if(!canGenerate(x, y, z)) return; 
		this.level.setBlockNoUpdate(x, y, z, Blocks.TALL_GRASS);
	}

	private void placeFlower(int x, int y, int z) {
		if(!canGenerate(x, y, z)) return;
		this.level.setBlockNoUpdate(x, y, z, Mathz.random.nextFloat() <= 0.5f ? Blocks.ROSE : Blocks.DANDELION);
	}

	private void placeTree(int x, int y, int z) {
		if(!canGenerate(x, y, z)) return;
		new TreeFeature(this.level).place(x, y, z);
	}

	private void placePatch(int x, int z, int radius, int attempts, Block... blocks) {
		for(int i = 0; i < attempts; i++) {
			// Favors blocks closer to the center
			int offsetX = Mathz.random.nextInt(radius + 1) - Mathz.random.nextInt(radius + 1);
			int offsetZ = Mathz.random.nextInt(radius + 1) - Mathz.random.nextInt(radius + 1);
			
			int blockX = x + offsetX;
			int blockZ = z + offsetZ;
			
			if(this.level.isOutOfBounds(blockX, 0, blockZ)) continue;
			
			int blockY = this.mainGenerator.getHeightAt(blockX, blockZ) + 1;
			if(!canGenerate(blockX, blockY, blockZ)) continue;
			if(this.level.getBlock(blockX, blockY, blockZ) != Blocks.AIR) continue;
			
	        Block block = blocks[Mathz.random.nextInt(blocks.length)];
	        level.setBlockNoUpdate(blockX, blockY, blockZ, block);
			
		}
	}
	
}
