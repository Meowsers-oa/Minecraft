package net.meowsers.minecraft.level.gen.features;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.OreDistribution;
import net.meowsers.minecraft.physics.Direction;

public class OreFeature extends Feature {

	public final Block block;
	public final int minY, maxY;
	public final int minVeinSize, maxVeinSize;
	public final OreDistribution distribution;
	public final int abundance; // The higher - the more common
	
	public OreFeature(Level level, Block block, int minY, int maxY, int minVeinSize, int maxVeinSize, OreDistribution distribution, int abundance) {
		super(level);
		this.block = block;
		this.minY = minY;
		this.maxY = maxY;
		this.minVeinSize = minVeinSize;
		this.maxVeinSize = maxVeinSize;
		this.distribution = distribution;
		this.abundance = abundance;
	}

	@Override
	public void place(int x, int y, int z) {
		int veinSize = Mathz.random.nextInt(this.minVeinSize, this.maxVeinSize);
		int blockX = x, blockY = y, blockZ = z;
		for(int i = 0; i < veinSize; i++) {
			if(level.getBlock(blockX, blockY, blockZ) == Blocks.STONE) level.setBlockNoUpdate(blockX, blockY, blockZ, this.block); 
			Direction direction = Direction.values()[Mathz.random.nextInt(6)];
			blockX += direction.offsetX;
			blockY += direction.offsetY;
			blockZ += direction.offsetZ;
		}
		
	}
	
	

}
