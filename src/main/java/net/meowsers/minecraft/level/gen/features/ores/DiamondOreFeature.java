package net.meowsers.minecraft.level.gen.features.ores;

import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.OreDistribution;
import net.meowsers.minecraft.level.gen.features.OreFeature;

public class DiamondOreFeature extends OreFeature{

	public DiamondOreFeature(Level level) {
		super(level, Blocks.DIAMOND_ORE, 5, 35, 1, 7, OreDistribution.BottomBias, 1);
	}

}
