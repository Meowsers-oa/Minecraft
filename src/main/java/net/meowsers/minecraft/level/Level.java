package net.meowsers.minecraft.level;

import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.gen.WorldGenerator;
import net.meowsers.minecraft.physics.AABB;
import net.meowsers.minecraft.physics.Direction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Level {

    public final int width;
    public final int height;
    public final int depth;

    private final Block[] blocks;
    private final int[] lightDepths;

    private final ArrayList<LevelListener> levelListeners = new ArrayList<>();
    private final WorldGenerator generator;
    
    private long seed = 55;

    public Level(int width, int height, int depth) {
        this.width = width;
        this.height = height;
        this.depth = depth;

        this.blocks = new Block[width * height * depth];
        this.lightDepths = new int[width * depth];
        this.generator = new WorldGenerator(this);
        generate();
    }
    
    public void generate() {
    	this.generator.generate();
        calcLightDepths(0, 0, width, depth);

        for (LevelListener levelListener : this.levelListeners) {
            levelListener.allChanged();
        }
    }

    public void load() {
        if (!java.nio.file.Files.exists(java.nio.file.Path.of("level.dat"))) return;
        try (DataInputStream dis = new DataInputStream(new GZIPInputStream(new FileInputStream("level.dat")))) {
            byte[] ids = new byte[blocks.length];
            dis.readFully(ids);
            for(int i = 0; i < ids.length; i++) blocks[i] = Blocks.fromId(Byte.toUnsignedInt(ids[i]));
            calcLightDepths(0, 0, this.width, this.depth);

            for (LevelListener levelListener : this.levelListeners) {
                levelListener.allChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try (DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(new FileOutputStream("level.dat")))) {
            byte[] ids = new byte[blocks.length];
            for(int i = 0; i < ids.length; i++) ids[i] = (byte) blocks[i].id();
            dos.write(ids);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void calcLightDepths(int minX, int minZ, int maxX, int maxZ) {
        for (int x = minX; x < minX + maxX; x++) {
            for (int z = minZ; z < minZ + maxZ; z++) {

                int prevDepth = this.lightDepths[x + z * this.width];

                // Calculate new light depth
                int depth = this.height - 1;
                while (depth > 0 && !isLightBlocker(x, depth, z)) {
                    depth--;
                }

                this.lightDepths[x + z * this.width] = depth;

                if (prevDepth != depth) {
                    // Get changed range
                    int minBlockChangeY = Math.min(prevDepth, depth);
                    int maxBlockChangeY = Math.max(prevDepth, depth);

                    // Notify block column changed
                    for (LevelListener levelListener : this.levelListeners) {
                        levelListener.lightColumnChanged(x, z, minBlockChangeY, maxBlockChangeY);
                    }
                }
            }
        }
    }

    public Block getBlock(int x, int y, int z) {
        if(x < 0 || y < 0 || z < 0 || x >= width || y >= height || z >= depth) return Blocks.AIR;
        return blocks[(y * depth + z) * width + x];
    }

    public boolean isSolidBlock(int x, int y, int z) {
        Block block = getBlock(x, y, z);
        return block != Blocks.AIR && block != Blocks.WATER && !block.isCross();
    }

    public boolean isLightBlocker(int x, int y, int z) {
        return !getBlock(x, y, z).isTransparent();
    }

    public float getBrightness(int x, int y, int z) {
        float dark = 0.8F;
        float light = 1.0F;

        if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.depth) return light;
        if (y < this.lightDepths[x + z * this.width]) return dark;

        return light;
    }


    public ArrayList<AABB> getCubes(AABB boundingBox) {
        ArrayList<AABB> boundingBoxList = new ArrayList<>();

        int minX = (int) (Math.floor(boundingBox.minX) - 1);
        int maxX = (int) (Math.ceil(boundingBox.maxX) + 1);
        int minY = (int) (Math.floor(boundingBox.minY) - 1);
        int maxY = (int) (Math.ceil(boundingBox.maxY) + 1);
        int minZ = (int) (Math.floor(boundingBox.minZ) - 1);
        int maxZ = (int) (Math.ceil(boundingBox.maxZ) + 1);

        minX = Math.max(0, minX);
        minY = Math.max(0, minY);
        minZ = Math.max(0, minZ);

        maxX = Math.min(this.width, maxX);
        maxY = Math.min(this.height, maxY);
        maxZ = Math.min(this.depth, maxZ);

        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    if (isSolidBlock(x, y, z)) {
                        boundingBoxList.add(new AABB(x, y, z, x + 1, y + 1, z + 1));
                    }
                }
            }
        }
        return boundingBoxList;
    }


    public void setBlock(int x, int y, int z, Block block) {
        if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.depth) {
            return;
        }

        this.blocks[(y * this.depth + z) * this.width + x] = block;

        this.calcLightDepths(x, z, 1, 1);

        for (LevelListener levelListener : this.levelListeners) {
            levelListener.blockChanged(x, y, z);
        }
    }
    
    public void setBlockNoUpdate(int x, int y, int z, Block block) {
    	if(isOutOfBounds(x, y, z)) return;
    	blocks[Mathz.levelIndex(this, x, y, z)] = block;
    }

    public void addListener(LevelListener levelListener) {
        this.levelListeners.add(levelListener);
    }
    
    public WorldGenerator getGenerator() { return this.generator; }
    public boolean isOutOfBounds(int x, int y, int z) {
    	return x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.depth;
    }
    
    public Block[] getNeighboringBlocks(int x, int y, int z) {
    	Block[] neighboringBlocks = new Block[6];
    	int i = 0;
    	for(Direction direction : Direction.values()) {
    		i++;
    		Block block = getBlock(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ);
    		neighboringBlocks[i] = block;
    	}
    	
    	return neighboringBlocks;
    }
    
    public void setSeed(long seed) { this.seed = seed; } 
    public long getSeed() { return this.seed; }
}
