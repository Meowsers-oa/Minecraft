package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.gen.features.OreFeature;
import net.meowsers.minecraft.level.gen.features.ores.CoalOreFeature;
import net.meowsers.minecraft.level.gen.features.ores.DiamondOreFeature;
import net.meowsers.minecraft.level.gen.features.ores.GoldOreFeature;
import net.meowsers.minecraft.level.gen.features.ores.IronOreFeature;

public class OrePass {
	
	private final Level level;
	private final WorldGenerator mainGenerator;
	
	private static final int ORE_VEINS = 7 * 1024; 
	
	public OrePass(Level level, WorldGenerator generator) { this.level = level; this.mainGenerator = generator; }
	
	public void generate() {

		OreFeature[] ores = {
				new CoalOreFeature(level),
				new IronOreFeature(level),
				new GoldOreFeature(level),
				new DiamondOreFeature(level)
		};

		double[] weights = new double[ores.length];
		double totalWeight = 0;
		
		for(int i = 0; i < ores.length; i++) {
			weights[i] = Math.pow(1.5, ores[i].abundance - 1);
			totalWeight += weights[i];
		}
		
		
		for(int i = 0; i < ORE_VEINS; i++) {
			double random = Mathz.random.nextDouble(totalWeight);

			for(int j = 0; j < ores.length; j++) {
				random -= weights[j];

				if(random < 0) {
					OreFeature ore = ores[j];

					int x = Mathz.random.nextInt(level.width);
					int z = Mathz.random.nextInt(level.depth);
					int maxY = Math.min(ore.maxY, mainGenerator.getHeightAt(x, z));

					if(maxY > ore.minY) {
						int y = ore.distribution.getY(ore.minY, maxY);
						ore.place(x, y, z);
					}

					break;
				}
			}
		}
	}
	

	
}
