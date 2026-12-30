package net.meowsers.minecraft.render;

import static org.lwjgl.opengl.GL11.*;

public class Renderer2D {

	private Renderer2D() {}

	public static void begin(int width, int height) {
		glPushAttrib(GL_ENABLE_BIT | GL_COLOR_BUFFER_BIT | GL_CURRENT_BIT | GL_TRANSFORM_BIT | GL_TEXTURE_BIT);

		// Projection
		glMatrixMode(GL_PROJECTION);
		glPushMatrix();
		glLoadIdentity();

		glOrtho(0, width, height, 0, -1 , 1);

		// Model view
		glMatrixMode(GL_MODELVIEW);
		glPushMatrix();
		glLoadIdentity();

		// Disable the 3d
		glDisable(GL_DEPTH_TEST);
		glDisable(GL_CULL_FACE);
		glDisable(GL_FOG);
		glDisable(GL_LIGHTING);
		glDisable(GL_ALPHA_TEST);

		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
	}

	public static void end() {
		glMatrixMode(GL_MODELVIEW);
		glPopMatrix();
		glMatrixMode(GL_PROJECTION);
		glPopMatrix();
		glPopAttrib();
	}

	// Color: ARGB
	public static void fill(int x, int y, int width, int height, int color) {
		glDisable(GL_TEXTURE_2D);
		glColor4ub((byte) (color >> 16), (byte) (color >> 8), (byte) color, (byte) (color >> 24));
		glRecti(x, y, x + width, y + height);
	}

	public static void invert(int x, int y, int width, int height) {
		glBlendFunc(GL_ONE_MINUS_DST_COLOR, 0);
		fill(x, y, width, height, 0xffffffff);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
	}

	public static void drawTexture(int tex, int x, int y, int width, int height) {
		drawTexture(tex, x, y, width, height, 0, 0, 1, 1);
	}

	public static void drawTexture(int tex, int x, int y, int width, int height, float u0, float v0, float u1, float v1) {
		drawQuad(tex, u0, v0, u1, v1, 1.0f, 0xffffff, x, y, x + width, y, x + width, y + height, x, y + height);
	}

	public static void drawQuad(int tex, float u0, float v0, float u1, float v1, float shade, int tint, int x0, int y0, int x1, int y1, int x2, int y2, int x3, int y3) {
		glEnable(GL_TEXTURE_2D);
		glBindTexture(GL_TEXTURE_2D, tex);

		float r = ((tint >> 16) & 255) / 255f;
		float g = ((tint >> 8) & 255) / 255f;
		float b = (tint & 255) / 255f;

		glColor3f(r * shade, g * shade, b * shade);

		glBegin(GL_QUADS);

		glTexCoord2f(u0, v0);
		glVertex2i(x0, y0);

		glTexCoord2f(u1, v0);
		glVertex2i(x1, y1);

		glTexCoord2f(u1, v1);
		glVertex2i(x2, y2);

		glTexCoord2f(u0, v1);
		glVertex2i(x3, y3);

		glEnd();
	}

}
