package net.meowsers.minecraft.level.gen.features;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

public class TreeFeature extends Feature {

	private static final int LEAVES_RADIUS = 2;
	
	public TreeFeature(Level level) {
		super(level);
	}

	@Override
	public void place(int x, int y, int z) {
		int height = Mathz.random.nextInt(4, 7);
		
		leafLayer(x, y + height - 2, z, LEAVES_RADIUS, false);
		leafLayer(x, y + height - 1, z, LEAVES_RADIUS, false);
		leafLayer(x, y + height, z, LEAVES_RADIUS - 1, false);
		leafLayer(x, y + height + 1, z, LEAVES_RADIUS - 1, true);

		for(int currentY = y; currentY < y + height; currentY++) {
			level.setBlockNoUpdate(x, currentY, z, Blocks.LOG);
		}
	}

	private void leafLayer(int x, int y, int z, int radius, boolean skipCorners) {
	    for (int offsetX = -radius; offsetX <= radius; offsetX++) {
	        for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
	            if(Math.abs(offsetX) == radius && Math.abs(offsetZ) == radius) {
	                if(skipCorners) continue;
	                if(Mathz.random.nextInt(2) == 1) continue;
	            }

	            level.setBlockNoUpdate(x + offsetX, y, z + offsetZ, Blocks.LEAVES);
	        }
	    }
	}

}
