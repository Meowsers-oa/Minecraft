 package net.meowsers.minecraft.level.gen;

import java.util.Random;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;

public class CavePass {

	private final Level level;
	private final WorldGenerator mainGenerator;
	
	private static final int CAVE_COUNT = 60;
	private static final int CAVE_ENTRANCES = 4;
	private static final float CAVE_RADIUS = 2.2f;
	
	
	public CavePass(Level level, WorldGenerator generator) { this.level = level; this.mainGenerator = generator; }
	
	public void generate() {
		Random random = new Random(this.level.getSeed() + 5);
		byte[] carvers = new byte[level.width * level.height * level.depth];
		
		
		for(int i = 0; i < CAVE_COUNT; i++) {
			boolean entrance = i < CAVE_ENTRANCES;
			
			float x = random.nextInt(16, level.width - 16);
			float z = random.nextInt(16, level.depth - 16);
			int height = mainGenerator.getHeightAt((int) x, (int) z);
			float y = entrance ? height : random.nextInt(6, height - 8);
			
			float angle = random.nextFloat() * (float) Math.PI * 2;
			float turn = 0;
			float slope = 0;
			float radius = CAVE_RADIUS;
			int cooldown = 0;
			int length = random.nextInt(100, 181);
		
			for(int step = 0; step < length; step++) {
				if(level.isOutOfBounds((int) x, 0, (int) z)) break;
				
				boolean intersection = carveTunnel(x, y, z, radius, entrance && step < 16, carvers, (byte) (i + 1));
				if(intersection && cooldown == 0) {
					radius = 4.5f;
					cooldown = 20;
				} else {
					radius = Math.max(CAVE_RADIUS, radius - 0.15f);
					if(cooldown > 0) cooldown--;
				}
				
				turn = turn * 0.8f + random.nextFloat(-0.09f, 0.09f);
				angle += turn;
				
				slope = slope * 0.9f + random.nextFloat(-0.12f, 0.12f);
				
				if(entrance && step < 16) slope = -0.55f;
				if(y < 6) slope = 0.25f;
				
				x += Math.cos(angle);
				z += Math.sin(angle);
				y += slope;
			}
			
		}
	}
	
	private boolean carveTunnel(float x, float y, float z, float radius, boolean nearEntrance, byte[] carvers, byte carverId) {
		boolean intersection = false;
		for(int blockX = (int) Math.ceil(x - radius); blockX <= x + radius; blockX++) {
			for(int blockZ = (int) Math.ceil(z - radius); blockZ <= z + radius; blockZ++) {
				if(level.isOutOfBounds(blockX, 0, blockZ)) continue;
				
				for(int blockY = (int) Math.ceil(y - radius); blockY <= y + radius; blockY++) {
					if(blockY < 1 || blockY >= level.height) continue;
					if(!nearEntrance && blockY > mainGenerator.getHeightAt(blockX, blockZ) - 4) continue;
					
					float offsetX = blockX - x;
					float offsetY = blockY - y;
					float offsetZ = blockZ - z;
					
					float distanceSquared = offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ;
					
					if(distanceSquared <= radius * radius) {
						int index = Mathz.levelIndex(level, blockX, blockY, blockZ);

						if(carvers[index] != 0 && carvers[index] != carverId) intersection = true;
						if(carvers[index] == 0) carvers[index] = carverId;

						level.setBlockNoUpdate(blockX, blockY, blockZ, Blocks.AIR);
					}
				}
			}
		}
		return intersection;
	}
	
}
