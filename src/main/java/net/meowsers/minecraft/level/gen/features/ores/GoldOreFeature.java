package net.meowsers.minecraft.level.gen.features.ores;

import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.OreDistribution;
import net.meowsers.minecraft.level.gen.features.OreFeature;

public class GoldOreFeature extends OreFeature{

	public GoldOreFeature(Level level) {
		super(level, Blocks.GOLD_ORE, 5, 64, 1, 7, OreDistribution.BottomBias, 2);
	}

}
