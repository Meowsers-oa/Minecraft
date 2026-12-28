package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.features.TreeFeature;

public class DecorationPass {
	private final Level level;
	private final WorldGenerator mainGenerator;
	
	private static final int GRASS_CHANCE = 30;
	private static final int FLOWER_CHANCE = 80;
	private static final int TREE_CHANCE = 250;
	
	public DecorationPass(Level level, WorldGenerator generator) { this.level = level; this.mainGenerator = generator; }
	
	public void generate(long seed) {
		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				
				int y = this.mainGenerator.getHeightAt(x, z) + 1;
				
				if(Mathz.random.nextInt(GRASS_CHANCE) == 1) placeGrass(x, y, z);
				if(Mathz.random.nextInt(FLOWER_CHANCE) == 1) placeFlower(x, y, z);
				if(Mathz.random.nextInt(TREE_CHANCE) == 1) placeTree(x, y, z);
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

	
	
}
