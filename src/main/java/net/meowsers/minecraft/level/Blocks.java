package net.meowsers.minecraft.level;

import java.util.ArrayList;
import java.util.List;

public class Blocks {
	public static final List<Block> BLOCKS = new ArrayList<>();
	public static final List<Block> ORE_BLOCKS = new ArrayList<>();

	public static final Block AIR = register(0, 0).transparent();
	public static final Block STONE = register(1, 0);
	public static final Block COBBLESTONE = register(2, 1);
	public static final Block DIRT = register(3, 2);
	public static final Block GRASS = register(4, new int[] {3, 4, 2}).tintTop(0x92d95c);
	public static final Block LOG = register(5, new int[] {6, 5});
	public static final Block PLANKS = register(6, 7);
	public static final Block LEAVES = register(7, 8).transparent().tint(0x65bb43);
	public static final Block FERN = register(8, 9).tint(0x92d95c).cross();
	public static final Block TALL_GRASS = register(9, 10).tint(0x92d95c).cross();
	public static final Block ROSE = register(10, 11).cross();
	public static final Block DANDELION = register(11, 12).cross();
	public static final Block WATER = register(12, 13).transparent();
	public static final Block GLOWSTONE = register(13, 14);
	public static final Block BRICKS = register(14, 15);
	public static final Block SAND = register(15, 16);
	public static final Block BEDROCK = register(16, 17);
	public static final Block COAL_ORE = registerOre(17, 18); 
	public static final Block IRON_ORE = registerOre(18, 19); 
	public static final Block GOLD_ORE = registerOre(19, 20); 
	public static final Block DIAMOND_ORE = registerOre(20, 21); 

	
	
	private static Block register(int id, int... texIds) {
		Block block = new Block(id, texIds);
		BLOCKS.add(block);
		return block;
	}
	
	private static Block registerOre(int id, int... texIds) {
		Block block = new Block(id, texIds);
		BLOCKS.add(block);
		ORE_BLOCKS.add(block);
		return block;
	}

	public static Block fromId(int id) {
		for(Block block : BLOCKS) {
			if(block.id() == id) return block;
		}
		return AIR;
	}
}
