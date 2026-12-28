package net.meowsers.minecraft.level.gen.features;

import net.meowsers.minecraft.level.Level;

public abstract class Feature {
	
	protected Level level;
	
	public Feature(Level level) {
		this.level = level;
	}
	
	public abstract void place(int x, int y, int z);
}
