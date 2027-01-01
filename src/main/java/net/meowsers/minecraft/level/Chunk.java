package net.meowsers.minecraft.level;

import java.util.Arrays;

import net.meowsers.minecraft.Mathz;

public class Chunk {

	public static final int SIZE = 16;
	private final Block[] blocks = new Block[SIZE * SIZE * SIZE];

	public Chunk() {
		Arrays.fill(this.blocks, Blocks.AIR);
	}
	

    public Block getBlock(int x, int y, int z) {
        return blocks[Mathz.arrayIndex(x, y, z, SIZE, SIZE)];
    }

    public void setBlock(int x, int y, int z, Block block) {
        blocks[Mathz.arrayIndex(x, y, z, SIZE, SIZE)] = block;
    }
	
}
