package net.meowsers.minecraft.level;

import java.util.ArrayList;
import java.util.List;

public class Blocks {
	private static final List<Block> blocks = new ArrayList<>();

	public static final Block AIR = register(0, 0, "Air").transparent();
	public static final Block STONE = register(1, 0, "Stone");
	public static final Block COBBLESTONE = register(2, 1, "Cobblestone");
	public static final Block DIRT = register(3, 2, "Dirt");
	public static final Block GRASS = register(4, new int[] {3, 4, 2}, "Grass").tintTop(0x92d95c);
	public static final Block LOG = register(5, new int[] {6, 5}, "Log");
	public static final Block PLANKS = register(6, 7, "Planks");
	public static final Block LEAVES = register(7, 8, "Leaves").transparent().tint(0x65bb43);
	public static final Block FERN = register(8, 9, "Fern").tint(0x92d95c).cross();
	public static final Block TALL_GRASS = register(9, 10, "Tall Grass").tint(0x92d95c).cross();
	public static final Block ROSE = register(10, 11, "Rose").cross();
	public static final Block DANDELION = register(11, 12, "Dandelion").cross();

	private static Block register(int id, int texId, String name) {
		return register(id, new int[] {texId}, name);
	}

	private static Block register(int id, int[] texIds, String name) {
		Block block = new Block(id, texIds, name);
		blocks.add(block);
		return block;
	}

	public static int count() { return blocks.size(); }

	public static Block fromId(int id) {
		for(Block block : blocks) {
			if(block.id() == id) return block;
		}
		return AIR;
	}
}
