package net.meowsers.minecraft.render;

import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.LevelListener;
import net.meowsers.minecraft.Mathz;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.physics.AABB;

import static org.lwjgl.opengl.GL11.*;

public class ChunkRenderer {

    static final int TEXTURE = Textures.loadTexture("/terrain.png", GL_NEAREST);
    private static final Tessellator TESSELLATOR = new Tessellator();
    public static final int SIZE = 16;

    public static int rebuiltThisFrame;
    public static int updates;

    private final Level level;

    public AABB boundingBox;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;

    private final int lists;
    private boolean dirty = true;
    
    private final Block[] blocks = new Block[16 * 16 * 16];

    public ChunkRenderer(Level level, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.level = level;

        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;

        this.lists = glGenLists(2);

        this.boundingBox = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    
    
    
    
    public void rebuild(int layer) {
        if (rebuiltThisFrame >= 16) return;

        updates++;
        rebuiltThisFrame++;

        this.dirty = false;

        glNewList(this.lists + layer, GL_COMPILE);
        glEnable(GL_TEXTURE_2D);
        glBindTexture(GL_TEXTURE_2D, TEXTURE);
        TESSELLATOR.init();

        boolean waterLayer = layer == 1;
        for (int x = this.minX; x < this.maxX; ++x) {
            for (int y = this.minY; y < this.maxY; ++y) {
                for (int z = this.minZ; z < this.maxZ; ++z) {
                    Block block = level.getBlock(x, y, z);
                    if(block == Blocks.AIR) continue;
                    if(waterLayer != (block == Blocks.WATER)) continue;
                    block.render(TESSELLATOR, level, x, y, z);
                }
            }
        }

        TESSELLATOR.flush();
        glDisable(GL_TEXTURE_2D);
        glEndList();
    }

    public void render(int layer) {
        if (this.dirty) {
            rebuild(0);
            rebuild(1);
        }

        glCallList(this.lists + layer);
    }

    public void setDirty() {
        this.dirty = true;
    }
    

}
