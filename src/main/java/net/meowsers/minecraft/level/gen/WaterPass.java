package net.meowsers.minecraft.level.gen;

import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

public class WaterPass {

	private final Level level;
	private final WorldGenerator mainGenerator;
	
	private static final int WATER_LEVEL = 62;
	
	
	public WaterPass(Level level, WorldGenerator generator) { this.level = level; this.mainGenerator = generator; }
	
	public void deepenLakes() {
		PerlinNoise lakeNoise = new PerlinNoise(level.getSeed() + 6, 14, 2);

		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				int height = mainGenerator.getHeightAt(x, z);
				if(height >= WATER_LEVEL) continue;

				float distance = distanceToShore(x, z);
				float noise = (float) lakeNoise.sample(x, z);
				int extraDepth = Math.round((distance - 1) * (0.5f + noise * 0.15f));
				int bottom = Math.max(5, height - extraDepth);

				for(int y = height; y > bottom; y--) {
					level.setBlockNoUpdate(x, y, z, Blocks.AIR);
				}
				mainGenerator.setHeightAt(x, z, bottom);
			}
		}
	}

	private float distanceToShore(int x, int z) {
		boolean underwater = mainGenerator.getHeightAt(x, z) < WATER_LEVEL;
		int radius = underwater ? 13 : 6;
		int closest = radius * radius;

		for(int offsetX = -radius; offsetX <= radius; offsetX++) {
			for(int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
				int neighborX = x + offsetX;
				int neighborZ = z + offsetZ;
				if(level.isOutOfBounds(neighborX, 0, neighborZ)) continue;
				boolean neighborUnderwater = mainGenerator.getHeightAt(neighborX, neighborZ) < WATER_LEVEL;
				if(underwater == neighborUnderwater) continue;

				int distanceSquared = offsetX * offsetX + offsetZ * offsetZ;
				closest = Math.min(closest, distanceSquared);
			}
		}

		return (float) Math.sqrt(closest);
	}

	public void generate() {
		PerlinNoise beachNoise = new PerlinNoise(level.getSeed() + 7, 24, 2);

		for(int x = 0; x < level.width; x++) {
			for(int z = 0; z < level.depth; z++) {
				int height = mainGenerator.getHeightAt(x, z);

				if(height < WATER_LEVEL) {
					if(level.getBlock(x, height, z) == Blocks.GRASS) level.setBlockNoUpdate(x, height, z, Blocks.DIRT);
					for(int y = height + 1; y <= WATER_LEVEL; y++) {
						if(level.getBlock(x, y, z) != Blocks.AIR) continue;
						level.setBlockNoUpdate(x, y, z, Blocks.WATER);
					}
				}

				if(height > WATER_LEVEL + 2 || height < WATER_LEVEL - 3) continue;

				if(height >= WATER_LEVEL) {
					float noise = (float) beachNoise.sample(x, z);
					float beachWidth = Math.clamp(3.5f + noise * 5f, 2f, 5f);
					if(distanceToShore(x, z) > beachWidth) continue;
				}

				for(int y = height; y > height - 3; y--) {
					Block block = level.getBlock(x, y, z);
					if(block != Blocks.GRASS && block != Blocks.DIRT) break;
					level.setBlockNoUpdate(x, y, z, Blocks.SAND);
				}
			}
		}
	}

}
