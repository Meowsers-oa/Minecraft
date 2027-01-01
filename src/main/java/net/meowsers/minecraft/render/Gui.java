package net.meowsers.minecraft.render;

import net.meowsers.minecraft.entity.Player;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;

public class Gui {
	private static final int TERRAIN = ChunkRenderer.TEXTURE;
	private static final float TILE = 1.0f / 16;

	private Gui() {}

	public static void render(int width, int height, Player player) {
		Renderer2D.begin(width, height);

		int selected = player.getSelectedSlot();

		for(int slot = 1; slot <= Player.PAGE_SIZE; slot++) {
			int x = 4 + (slot - 1) * 64;
			int y = 8;

			if(slot == selected) Renderer2D.fill(x - 3, y - 3, 62, 62, 0xffffd45a);

			drawSlot(x, y, player.getBlockInSlot(slot));
		}

		drawCrosshair(width / 2, height / 2);
		Renderer2D.end();
	}

	public static void drawSlot(int x, int y, Block block) {
		Renderer2D.fill(x, y, 56, 56, 0xa6000000);
		Renderer2D.fill(x + 2, y + 2, 52, 52, 0xff8c8c8c);

		Renderer2D.fill(x + 2, y + 2, 52, 3, 0xffffffff);
		Renderer2D.fill(x + 2, y + 5, 3, 49, 0xffffffff);

		Renderer2D.fill(x + 5, y + 5, 46, 46, 0xff2e2e2e);

		drawBlock(x + 28, y + 28, block);
	}

	public static void drawBlock(int x, int y, Block block) {
		if(block == Blocks.AIR) return;

		int id = block.texId();
		int tint = block.getTint();
		float u = (id % 16) * TILE;
		float v = (id / 16) * TILE;

		if (block.isCross()) {
			Renderer2D.drawQuad(TERRAIN, u, v, u + TILE, v + TILE, 1f, tint,
					x - 18, y - 18, x + 18, y - 18, x + 18, y + 18, x - 18, y + 18);
			return;
		}

		// Top face
		float topU = (block.topTexId() % 16) * TILE;
		float topV = (block.topTexId() / 16) * TILE;
		Renderer2D.drawQuad(
				TERRAIN,
				topU, topV, topU + TILE, topV + TILE,
				1.0f, block.getTopTint(),

				x,		y - 18,
				x + 18, y - 9,
				x, 		y,
				x - 18, y - 9
		);

		// Left face
		Renderer2D.drawQuad(
				TERRAIN,
				u, v, u + TILE, v + TILE,
				0.8f, tint,

				x - 18, y - 9,
				x,		y,
				x,		y + 18,
				x - 18, y + 9
		);

		// Right face
		Renderer2D.drawQuad(
				TERRAIN,
				u, v, u + TILE, v + TILE,
				0.6f, tint,

				x,		y,
				x + 18, y - 9,
				x + 18, y + 9,
				x,		y + 18
		);
	}

	private static void drawCrosshair(int x, int y) {
		Renderer2D.invert(x - 11, y - 1, 22, 2);
		Renderer2D.invert(x - 1, y - 11, 2, 10);
		Renderer2D.invert(x - 1, y + 1, 2, 10);
	}

}
