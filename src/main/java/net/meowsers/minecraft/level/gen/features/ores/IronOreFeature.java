package net.meowsers.minecraft.level.gen.features.ores;

import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.OreDistribution;
import net.meowsers.minecraft.level.gen.features.OreFeature;

public class IronOreFeature extends OreFeature{

	public IronOreFeature(Level level) {
		super(level, Blocks.IRON_ORE, 5, 64, 2, 9, OreDistribution.Linear, 3);
	}

}
