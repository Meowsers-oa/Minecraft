package net.meowsers.minecraft.render;

import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Level;

public final class BlockRenderer {

    private BlockRenderer() {
    }

    public static void render(Block block, Tessellator tessellator, Level level, int layer, int x, int y, int z) {
        if (block.isAir()) return;

        float red = ((block.tint() >> 16) & 255) / 255.0F;
        float green = ((block.tint() >> 8) & 255) / 255.0F;
        float blue = (block.tint() & 255) / 255.0F;

        float minU = (block.texId() % 16) / 16.0F;
        float maxU = minU + 16 / 256F;
        float minV = (block.texId() / 16) / 16.0F;
        float maxV = minV + 16 / 256F;

        float shadeX = 0.6f;
        float shadeY = 1.0f;
        float shadeZ = 0.8f;

        float minX = x + 0.0F;
        float maxX = x + 1.0F;
        float minY = y + 0.0F;
        float maxY = y + 1.0F;
        float minZ = z + 0.0F;
        float maxZ = z + 1.0F;

        
        // Render bottom face
        if (!level.isSolidBlock(x, y - 1, z)) {
            // Get the brightness of the block below
            float brightness = level.getBrightness(x, y - 1, z) * shadeY;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeY) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(minU, maxV);
                tessellator.vertex(minX, minY, maxZ);
                tessellator.texture(minU, minV);
                tessellator.vertex(minX, minY, minZ);
                tessellator.texture(maxU, minV);
                tessellator.vertex(maxX, minY, minZ);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(maxX, minY, maxZ);
            }
        }

        // Render top face
        if (!level.isSolidBlock(x, y + 1, z)) {
            // Get the brightness of the block above
            float brightness = level.getBrightness(x, y + 1, z) * shadeY;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeY) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(maxX, maxY, maxZ);
                tessellator.texture(maxU, minV);
                tessellator.vertex(maxX, maxY, minZ);
                tessellator.texture(minU, minV);
                tessellator.vertex(minX, maxY, minZ);
                tessellator.texture(minU, maxV);
                tessellator.vertex(minX, maxY, maxZ);
            }
        }

        // Render side faces Z
        if (!level.isSolidBlock(x, y, z - 1)) {
            // Get the brightness of the block next to it
            float brightness = level.getBrightness(x, y, z - 1) * shadeZ;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeZ) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(maxU, minV);
                tessellator.vertex(minX, maxY, minZ);
                tessellator.texture(minU, minV);
                tessellator.vertex(maxX, maxY, minZ);
                tessellator.texture(minU, maxV);
                tessellator.vertex(maxX, minY, minZ);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(minX, minY, minZ);
            }
        }
        if (!level.isSolidBlock(x, y, z + 1)) {
            // Get the brightness of the block next to it
            float brightness = level.getBrightness(x, y, z + 1) * shadeZ;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeZ) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(minU, minV);
                tessellator.vertex(minX, maxY, maxZ);
                tessellator.texture(minU, maxV);
                tessellator.vertex(minX, minY, maxZ);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(maxX, minY, maxZ);
                tessellator.texture(maxU, minV);
                tessellator.vertex(maxX, maxY, maxZ);
            }
        }

        // Render side faces X
        if (!level.isSolidBlock(x - 1, y, z)) {
            // Get the brightness of the block next to it
            float brightness = level.getBrightness(x - 1, y, z) * shadeX;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeX) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(maxU, minV);
                tessellator.vertex(minX, maxY, maxZ);
                tessellator.texture(minU, minV);
                tessellator.vertex(minX, maxY, minZ);
                tessellator.texture(minU, maxV);
                tessellator.vertex(minX, minY, minZ);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(minX, minY, maxZ);
            }
        }
        if (!level.isSolidBlock(x + 1, y, z)) {
            // Get the brightness of the block next to it
            float brightness = level.getBrightness(x + 1, y, z) * shadeX;

            // Don't render face if both conditions are the same (isShadowLayer != isFullBrightness)
            if (layer == 1 ^ brightness == shadeX) {
                tessellator.color(red * brightness, green * brightness, blue * brightness);
                tessellator.texture(minU, maxV);
                tessellator.vertex(maxX, minY, maxZ);
                tessellator.texture(maxU, maxV);
                tessellator.vertex(maxX, minY, minZ);
                tessellator.texture(maxU, minV);
                tessellator.vertex(maxX, maxY, minZ);
                tessellator.texture(minU, minV);
                tessellator.vertex(maxX, maxY, maxZ);
            }
        }
    }

    public static void renderFace(Tessellator tessellator, int x, int y, int z, int face) {
        float minX = x + 0.0f;
        float maxX = x + 1.0f;
        float minY = y + 0.0f;
        float maxY = y + 1.0f;
        float minZ = z + 0.0f;
        float maxZ = z + 1.0f;

        // Render face
        if (face == 0) {
            tessellator.vertex(minX, minY, maxZ);
            tessellator.vertex(minX, minY, minZ);
            tessellator.vertex(maxX, minY, minZ);
            tessellator.vertex(maxX, minY, maxZ);
        }
        if (face == 1) {
            tessellator.vertex(maxX, maxY, maxZ);
            tessellator.vertex(maxX, maxY, minZ);
            tessellator.vertex(minX, maxY, minZ);
            tessellator.vertex(minX, maxY, maxZ);
        }
        if (face == 2) {
            tessellator.vertex(minX, maxY, minZ);
            tessellator.vertex(maxX, maxY, minZ);
            tessellator.vertex(maxX, minY, minZ);
            tessellator.vertex(minX, minY, minZ);
        }
        if (face == 3) {
            tessellator.vertex(minX, maxY, maxZ);
            tessellator.vertex(minX, minY, maxZ);
            tessellator.vertex(maxX, minY, maxZ);
            tessellator.vertex(maxX, maxY, maxZ);
        }
        if (face == 4) {
            tessellator.vertex(minX, maxY, maxZ);
            tessellator.vertex(minX, maxY, minZ);
            tessellator.vertex(minX, minY, minZ);
            tessellator.vertex(minX, minY, maxZ);
        }
        if (face == 5) {
            tessellator.vertex(maxX, minY, maxZ);
            tessellator.vertex(maxX, minY, minZ);
            tessellator.vertex(maxX, maxY, minZ);
            tessellator.vertex(maxX, maxY, maxZ);
        }
    }
}
