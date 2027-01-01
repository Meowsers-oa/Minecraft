package net.meowsers.minecraft.render;

import net.meowsers.minecraft.entity.Player;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.level.LevelListener;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.physics.AABB;
import net.meowsers.minecraft.physics.HitResult;

import static org.lwjgl.opengl.GL11.*;

public class LevelRenderer implements LevelListener {

    private static final int CHUNK_SIZE = 16;

    private final Tessellator tessellator;
    private final Level level;
    private final ChunkRenderer[] chunkRenderers;

    private final int chunkAmountX;
    private final int chunkAmountY;
    private final int chunkAmountZ;

    public LevelRenderer(Level level) {
        level.addListener(this);

        this.tessellator = new Tessellator();
        this.level = level;

        // Calculate amount of chunkRenderers of level
        this.chunkAmountX = level.width / CHUNK_SIZE;
        this.chunkAmountY = level.height / CHUNK_SIZE;
        this.chunkAmountZ = level.depth / CHUNK_SIZE;

        this.chunkRenderers = new ChunkRenderer[this.chunkAmountX * this.chunkAmountY * this.chunkAmountZ];

        // Fill level with chunkRenderers
        for (int x = 0; x < this.chunkAmountX; x++) {
            for (int y = 0; y < this.chunkAmountY; y++) {
                for (int z = 0; z < this.chunkAmountZ; z++) {
                    // Calculate min bounds for chunk
                    int minChunkX = x * CHUNK_SIZE;
                    int minChunkY = y * CHUNK_SIZE;
                    int minChunkZ = z * CHUNK_SIZE;

                    // Calculate max bounds for chunk
                    int maxChunkX = (x + 1) * CHUNK_SIZE;
                    int maxChunkY = (y + 1) * CHUNK_SIZE;
                    int maxChunkZ = (z + 1) * CHUNK_SIZE;

                    // Check for chunk bounds out of level
                    maxChunkX = Math.min(level.width, maxChunkX);
                    maxChunkY = Math.min(level.height, maxChunkY);
                    maxChunkZ = Math.min(level.depth, maxChunkZ);

                    // Create chunk based on bounds
                    ChunkRenderer chunkRenderer = new ChunkRenderer(level, minChunkX, minChunkY, minChunkZ, maxChunkX, maxChunkY, maxChunkZ);
                    this.chunkRenderers[(x + y * this.chunkAmountX) * this.chunkAmountZ + z] = chunkRenderer;
                }
            }
        }
    }

    public void render(int layer) {
        Frustum frustum = Frustum.getFrustum();
        ChunkRenderer.rebuiltThisFrame = 0; // Reset global chunk rebuild stats

        for (ChunkRenderer chunkRenderer : this.chunkRenderers) {
            if (frustum.cubeInFrustum(chunkRenderer.boundingBox)) {

                chunkRenderer.render(layer);
            }
        }
    }

    public void setDirty(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        // To chunk coordinates
        minX /= CHUNK_SIZE;
        minY /= CHUNK_SIZE;
        minZ /= CHUNK_SIZE;
        maxX /= CHUNK_SIZE;
        maxY /= CHUNK_SIZE;
        maxZ /= CHUNK_SIZE;

        // Minimum limit
        minX = Math.max(minX, 0);
        minY = Math.max(minY, 0);
        minZ = Math.max(minZ, 0);

        // Maximum limit
        maxX = Math.min(maxX, this.chunkAmountX - 1);
        maxY = Math.min(maxY, this.chunkAmountY - 1);
        maxZ = Math.min(maxZ, this.chunkAmountZ - 1);

        // Mark all chunkRenderers as dirty
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    ChunkRenderer chunkRenderer = this.chunkRenderers[(x + y * this.chunkAmountX) * this.chunkAmountZ + z];

                    chunkRenderer.setDirty();
                }
            }
        }
    }

    public void pick(Player player) {
        float radius = 3.0F;
        AABB boundingBox = player.boundingBox.grow(radius, radius, radius);

        int minX = (int) boundingBox.minX;
        int maxX = (int) (boundingBox.maxX + 1.0f);
        int minY = (int) boundingBox.minY;
        int maxY = (int) (boundingBox.maxY + 1.0f);
        int minZ = (int) boundingBox.minZ;
        int maxZ = (int) (boundingBox.maxZ + 1.0f);

        glInitNames();
        for (int x = minX; x < maxX; x++) {
            glPushName(x);
            for (int y = minY; y < maxY; y++) {
                glPushName(y);
                for (int z = minZ; z < maxZ; z++) {
                    glPushName(z);

                    Block block = level.getBlock(x, y, z);
                    if (block != Blocks.AIR) {

                        glPushName(0);

                        // Render all faces
                        for (int face = 0; face < 6; face++) {

                            glPushName(face);

                            this.tessellator.init();
                            block.renderFace(this.tessellator, level, x, y, z, face);
                            this.tessellator.flush();

                            glPopName();
                        }
                        glPopName();
                    }
                    glPopName();
                }
                glPopName();
            }
            glPopName();
        }
    }

    public void renderHit(HitResult hitResult) {
        // Setup blending and color
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE);
        glColor4f(1.0f, 1.0f, 1.0f, (float) Math.sin(System.currentTimeMillis() / 100.0) * 0.2f + 0.4f);

        Block block = level.getBlock(hitResult.x, hitResult.y, hitResult.z);
        this.tessellator.init();
        if(block.isCross()) {
            glEnable(GL_TEXTURE_2D);
            glBindTexture(GL_TEXTURE_2D, ChunkRenderer.TEXTURE);
            block.renderCross(tessellator, hitResult.x, hitResult.y, hitResult.z);
        } else {
            block.renderFace(tessellator, level, hitResult.x, hitResult.y, hitResult.z, hitResult.face);
        }
        this.tessellator.flush();
        glDisable(GL_TEXTURE_2D);

        glDisable(GL_BLEND);
    }

    @Override
    public void lightColumnChanged(int x, int z, int minY, int maxY) {
        setDirty(x - 1, minY - 1, z - 1, x + 1, maxY + 1, z + 1);
    }

    @Override
    public void blockChanged(int x, int y, int z) {
        setDirty(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
    }

    @Override
    public void allChanged() {
        setDirty(0, 0, 0, this.level.width, this.level.height, this.level.depth);
    }
}
