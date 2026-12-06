package net.meowsers.minecraft.level;

import java.util.ArrayList;
import java.util.List;

public class Blocks {
	private static final List<Block> BLOCKS = new ArrayList<>(); 
	
	public static final Block AIR = registerBlock(0, 0);
	public static final Block COBBLESTONE = registerBlock(1, 0);
	public static final Block STONE = registerBlock(2, 1);
	public static final Block GRASS = registerBlock(3, 2, 0x91bd59);
	
	
	public static Block byId(int id) {
		for(Block block : BLOCKS) {
			if(id == block.id()) return block;
		}
		return Blocks.AIR;
	}
	
	public static Block registerBlock(int id, int texId) { return registerBlock(id, texId, 0xFFFFFF); }
	private static Block registerBlock(int id, int texId, int tint) {
		Block block = new Block(id, texId, tint);
		Blocks.BLOCKS.add(block);
		return block;
	}
}
