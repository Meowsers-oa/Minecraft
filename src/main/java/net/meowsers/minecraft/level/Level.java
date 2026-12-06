package net.meowsers.minecraft.level;

import net.meowsers.minecraft.physics.AABB;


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
    public final int length;

    private final Block[] blocks;
    private final int[] surfaceHeights;

    private final ArrayList<LevelListener> levelListeners = new ArrayList<>();

    /** Creates a world with dimensions along X (width), Y (height), and Z (length). */
    public Level(int width, int height, int length) {
        this.width = width;
        this.height = height;
        this.length = length;

        this.blocks = new Block[width * length * height];
        this.surfaceHeights = new int[width * length];

        // Fill level with blocks
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < length; z++) {
                    int index = (y * this.length + z) * this.width + x;
                    this.blocks[index] = gen(x, y, z);
                }
            }
        }

        calculateSurfaceHeights(0, 0, width, length);
    }

    private Block gen(int x, int y, int z) {
    	int cutoffY = 42;
    	if(y < cutoffY) return Blocks.STONE;
    	if(y == cutoffY) return Blocks.GRASS;
    	
    	return Blocks.AIR;
    }
    
    public void load() {
        try {
            DataInputStream dis = new DataInputStream(new GZIPInputStream(new FileInputStream("level.dat")));
            byte[] levelBytes = new byte[width * length * height];
            dis.readFully(levelBytes);
            for(int i = 0; i < levelBytes.length; i++) this.blocks[i] = Blocks.byId(levelBytes[i]);
            
            calculateSurfaceHeights(0, 0, this.width, this.length);
            dis.close();

            // Notify all blocks changed
            for (LevelListener levelListener : this.levelListeners) {
                levelListener.allChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try {
            DataOutputStream dos = new DataOutputStream(new GZIPOutputStream(new FileOutputStream("level.dat")));
            byte[] levelBytes = new byte[width * height * length];
            for(int i = 0; i < this.blocks.length; i++) levelBytes[i] = (byte) this.blocks[i].id();
            dos.write(levelBytes);
            dos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void calculateSurfaceHeights(int minX, int minZ, int maxX, int maxZ) {
        // For each x/z position in level
        for (int x = minX; x < minX + maxX; x++) {
            for (int z = minZ; z < minZ + maxZ; z++) {

                // Get previous surface height
                int previousSurfaceY = this.surfaceHeights[x + z * this.width];

                // Calculate new surface height
                int surfaceY = this.height - 1;
                while (surfaceY > 0 && !isLightBlocker(x, surfaceY, z)) {
                    surfaceY--;
                }

                // Set new surface height
                this.surfaceHeights[x + z * this.width] = surfaceY;

                // On surface height change
                if (previousSurfaceY != surfaceY) {
                    // Get changed range
                    int minBlockChangeY = Math.min(previousSurfaceY, surfaceY);
                    int maxBlockChangeY = Math.max(previousSurfaceY, surfaceY);

                    // Notify block column changed
                    for (LevelListener levelListener : this.levelListeners) {
                        levelListener.lightColumnChanged(x, z, minBlockChangeY, maxBlockChangeY);
                    }
                }
            }
        }
    }

    public boolean isBlock(int x, int y, int z) {
        return !getBlockAt(x, y, z).isAir();
    }

    public boolean isSolidBlock(int x, int y, int z) {
        return getBlockAt(x, y, z).isSolid();
    }

    public boolean isLightBlocker(final int x, final int y, final int z) {
        return getBlockAt(x, y, z).blocksLight();
    }

    public float getBrightness(int x, int y, int z) {
        // Define brightness
        float dark = 0.8F;
        float light = 1.0F;

        // Is light block
        if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.length) {
            return light;
        }

        // Is dark block
        if (y < this.surfaceHeights[x + z * this.width]) {
            return dark;
        }

        // Unknown brightness
        return light;
    }


    /**
     * Get bounding box of all blocks surrounded by the given bounding box
     *
     * @param boundingBox Target bounding box located in the level
     * @return List of bounding boxes representing the blocks around the given bounding box
     */
    public ArrayList<AABB> getCubes(AABB boundingBox) {
        ArrayList<AABB> boundingBoxList = new ArrayList<>();

        int minX = (int) (Math.floor(boundingBox.minX) - 1);
        int maxX = (int) (Math.ceil(boundingBox.maxX) + 1);
        int minY = (int) (Math.floor(boundingBox.minY) - 1);
        int maxY = (int) (Math.ceil(boundingBox.maxY) + 1);
        int minZ = (int) (Math.floor(boundingBox.minZ) - 1);
        int maxZ = (int) (Math.ceil(boundingBox.maxZ) + 1);

        // Minimum level position
        minX = Math.max(0, minX);
        minY = Math.max(0, minY);
        minZ = Math.max(0, minZ);

        // Maximum level position
        maxX = Math.min(this.width, maxX);
        maxY = Math.min(this.height, maxY);
        maxZ = Math.min(this.length, maxZ);

        // Include all surrounding blocks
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
        // Check if position is out of level
        if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.length) {
            return;
        }

        // Set block
        this.blocks[(y * this.length + z) * this.width + x] = block;

        // Update lightning
        this.calculateSurfaceHeights(x, z, 1, 1);

        // Notify block changed
        for (LevelListener levelListener : this.levelListeners) {
            levelListener.blockChanged(x, y, z);
        }
    }
    public void addListener(LevelListener levelListener) {
        this.levelListeners.add(levelListener);
    }
    
    
    public Block getBlockAt(int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= this.width || y >= this.height || z >= this.length) {
            return Blocks.AIR;
        }

    	int index = (y * this.length + z) * this.width + x;
    	return this.blocks[index];
    }
}
