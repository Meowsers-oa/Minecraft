package net.meowsers.minecraft.level;

import net.meowsers.minecraft.render.Tessellator;

public class Block {
	private final int id;
	private final int[] texIds;
	private final String name;

	private int tint = 0xffffff;
	private int topTint = 0xffffff;
	private boolean transparent = false;
	private boolean crossTex = false;

	public Block(int id, int[] texIds, String name) {
		this.id = id;
		this.texIds = texIds;
		this.name = name;
	}

	public int id() { return this.id; }
	public int texId() { return this.texIds[0]; }
	public int topTexId() { return this.texIds.length > 1 ? this.texIds[1] : texId(); }
	public int bottomTexId() { return this.texIds.length > 2 ? this.texIds[2] : topTexId(); }
	public int getTopTint() { return this.topTint; }
	public int getTint() { return this.tint; }
	public String name() { return this.name; }

	public Block tintTop(int tint) { this.topTint = tint; return this; }
	public Block tint(int tint) { this.tint = tint; return tintTop(tint); }

	public Block transparent() { this.transparent = true; return this; }
	public boolean isTransparent() { return this.transparent; }

	public Block cross() { this.crossTex = true; return transparent(); }
	public boolean isCross() { return this.crossTex; }

	private void color(Tessellator tessellator, float brightness, int tint) {
		float red = (tint >> 16 & 255) / 255f;
		float green = (tint >> 8 & 255) / 255f;
		float blue = (tint & 255) / 255f;

		tessellator.color(red * brightness, green * brightness, blue * brightness);
	}

    private void plantFace(Tessellator t, int x0, int z0, int x1, int z1, int y) {
        float u = (texId() % 16) / 16f;
        float v = (texId() / 16) / 16f;
        float size = 1f / 16;

        t.texture(u, v);
        t.vertex(x0, y + 1, z0);
        t.texture(u, v + size);
        t.vertex(x0, y, z0);
        t.texture(u + size, v + size);
        t.vertex(x1, y, z1);
        t.texture(u + size, v);
        t.vertex(x1, y + 1, z1);
    }

    public void renderCross(Tessellator tessellator, int x, int y, int z) {
        // Both sides of each diagonal are visible.
        plantFace(tessellator, x, z, x + 1, z + 1, y);
        plantFace(tessellator, x + 1, z + 1, x, z, y);
        plantFace(tessellator, x, z + 1, x + 1, z, y);
        plantFace(tessellator, x + 1, z, x, z + 1, y);
    }

    public void render(Tessellator tessellator, Level level, int layer, int x, int y, int z) {
        boolean shadow = layer == 1;
        if(isCross()) {
            float brightness = level.getBrightness(x, y, z);
            if(shadow != (brightness < 1f)) return;
            color(tessellator, brightness, tint);
            renderCross(tessellator, x, y, z);
            return;
        }

        float minU = (bottomTexId() % 16) / 16f;
        float maxU = minU + 1f / 16;
        float minV = (bottomTexId() / 16) / 16f;
        float maxV = minV + 1f / 16;

        float shadeX = 0.6f;
        float shadeY = 1.0f;
        float shadeZ = 0.8f;

        float minX = x + 0.0F;
        float maxX = x + 1.0F;
        float minY = y + 0.0F;
        float maxY = y + 1.0F;
        float minZ = z + 0.0F;
        float maxZ = z + 1.0F;

        // Layer 0 draws lit faces, layer 1 draws faces in shadow.
        // Render bottom face
        if (level.getBlock(x, y - 1, z).isTransparent()) {
            float brightness = level.getBrightness(x, y - 1, z) * shadeY;

            if (shadow == (brightness < shadeY)) {
                color(tessellator, brightness, tint);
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
        if (level.getBlock(x, y + 1, z).isTransparent()) {
            float brightness = level.getBrightness(x, y + 1, z) * shadeY;

            if (shadow == (brightness < shadeY)) {
                minU = (topTexId() % 16) / 16f;
                maxU = minU + 1f / 16;
                minV = (topTexId() / 16) / 16f;
                maxV = minV + 1f / 16;

                color(tessellator, brightness, topTint);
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

        minU = (texId() % 16) / 16f;
        maxU = minU + 1f / 16;
        minV = (texId() / 16) / 16f;
        maxV = minV + 1f / 16;

        // Render side faces Z
        if (level.getBlock(x, y, z - 1).isTransparent()) {
            float brightness = level.getBrightness(x, y, z - 1) * shadeZ;

            if (shadow == (brightness < shadeZ)) {
                color(tessellator, brightness, tint);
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
        if (level.getBlock(x, y, z + 1).isTransparent()) {
            float brightness = level.getBrightness(x, y, z + 1) * shadeZ;

            if (shadow == (brightness < shadeZ)) {
                color(tessellator, brightness, tint);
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
        if (level.getBlock(x - 1, y, z).isTransparent()) {
            float brightness = level.getBrightness(x - 1, y, z) * shadeX;

            if (shadow == (brightness < shadeX)) {
                color(tessellator, brightness, tint);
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
        if (level.getBlock(x + 1, y, z).isTransparent()) {
            float brightness = level.getBrightness(x + 1, y, z) * shadeX;

            if (shadow == (brightness < shadeX)) {
                color(tessellator, brightness, tint);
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


    public void renderFace(Tessellator tessellator, int x, int y, int z, int face) {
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
