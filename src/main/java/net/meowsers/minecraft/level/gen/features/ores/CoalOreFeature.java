package net.meowsers.minecraft.level.gen.features.ores;

import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.OreDistribution;
import net.meowsers.minecraft.level.gen.features.OreFeature;

public class CoalOreFeature extends OreFeature{

	public CoalOreFeature(Level level) {
		super(level, Blocks.COAL_ORE, 5, 128, 2, 12, OreDistribution.TopBias, 4);
	}

}
