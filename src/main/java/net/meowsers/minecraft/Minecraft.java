package net.meowsers.minecraft;

import net.meowsers.minecraft.entity.Player;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.physics.HitResult;
import net.meowsers.minecraft.render.ChunkRenderer;
import net.meowsers.minecraft.render.Gui;
import net.meowsers.minecraft.render.LevelRenderer;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;

public class Minecraft implements Runnable {

    private final Timer timer = new Timer(60);

    private Level level;
    private LevelRenderer levelRenderer;
    private Player player;

    private final FloatBuffer fogColor = BufferUtils.createFloatBuffer(4);

    private final int width = (int) Math.round(1280 * 1.3);
    private final int height = (int) Math.round(720 * 1.3);

    private final IntBuffer selectBuffer = BufferUtils.createIntBuffer(2000);
    private HitResult hitResult;

    public void init() {
        try {
            Display.setDisplayMode(new DisplayMode(width, height));
            Display.setTitle("Minecraft rd-132211");
            Display.create();
            Display.setVSyncEnabled(true);
        } catch (LWJGLException e) {
            throw new IllegalStateException("Cannot create Minecraft window", e);
        }
        glViewport(0, 0, width, height);

        this.fogColor.put(new float[]{
                14 / 255.0F,
                11 / 255.0F,
                10 / 255.0F,
                255 / 255.0F
        }).flip();

        glEnable(GL_TEXTURE_2D);
        glShadeModel(GL_SMOOTH);
        glClearColor(0.5F, 0.8F, 1.0F, 0.0F);
        glClearDepth(1.0);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glDepthFunc(GL_LEQUAL);

        // Create level and player (Has to be in main thread)
        this.level = new Level(256, 128, 256);
        this.levelRenderer = new LevelRenderer(this.level);
        this.player = new Player(this.level);

        Mouse.setGrabbed(true);
    }

    @Override
    public void run() {
        int frames = 0;
        long lastTime = System.currentTimeMillis();

        try {
            init();
            while (!Keyboard.isKeyDown(Keyboard.KEY_ESCAPE) && !Display.isCloseRequested()) {
                Display.processMessages();
                this.player.handleInput();
                this.timer.advanceTime();

                for (int i = 0; i < this.timer.ticks; ++i) {
                    tick();
                }

                render(this.timer.partialTicks);

                frames++;

                // Loop if a second passed
                while (System.currentTimeMillis() >= lastTime + 1000L) {
                    System.out.println(frames + " fps, " + ChunkRenderer.updates);

                    ChunkRenderer.updates = 0;

                    // Increase last time printed and reset frame counter
                    lastTime += 1000L;
                    frames = 0;
                }
            }
        } finally {
            Display.destroy();
            if (level != null) level.save();
        }
    }

    private void perspective() {
        double top = 0.05 * Math.tan(Math.toRadians(35));
        double right = top * width / height;
        glFrustum(-right, right, -top, top, 0.05, 1000);
    }

    private void tick() {
        this.player.tick();
    }

    private void moveCameraToPlayer(float partialTicks) {
        Player player = this.player;

        // Eye height
        glTranslatef(0.0f, 0.0f, -0.3f);

        // Rotate camera
        glRotatef(player.xRotation, 1.0f, 0.0f, 0.0f);
        glRotatef(player.yRotation, 0.0f, 1.0f, 0.0f);

        // Smooth movement
        double x = this.player.prevX + (this.player.x - this.player.prevX) * partialTicks;
        double y = this.player.prevY + (this.player.y - this.player.prevY) * partialTicks;
        double z = this.player.prevZ + (this.player.z - this.player.prevZ) * partialTicks;

        // Move camera to players location
        glTranslated(-x, -y, -z);
    }

    private void setupCamera(float partialTicks) {
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();

        perspective();

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        moveCameraToPlayer(partialTicks);
    }

    private void setupPickCamera(float partialTicks, int x, int y) {
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();

        // Scale the five-pixel selection area to the full viewport.
        glTranslatef((width - 2 * x) / 5f, (height - 2 * y) / 5f, 0);
        glScalef(width / 5f, height / 5f, 1);
        perspective();

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        moveCameraToPlayer(partialTicks);
    }

    private void pick(float partialTicks) {
        // Reset select buffer
        this.selectBuffer.clear();

        glSelectBuffer(this.selectBuffer);
        glRenderMode(GL_SELECT);

        this.setupPickCamera(partialTicks, this.width / 2, this.height / 2);

        // Render all possible pick selection faces to the target
        this.levelRenderer.pick(this.player);

        this.selectBuffer.flip();
        this.selectBuffer.limit(this.selectBuffer.capacity());

        long closest = 0L;
        int[] names = new int[10];
        int hitNameCount = 0;

        int hits = glRenderMode(GL_RENDER);
        for (int hitIndex = 0; hitIndex < hits; hitIndex++) {

            int nameCount = this.selectBuffer.get();
            long minZ = this.selectBuffer.get();
            this.selectBuffer.get();

            // Check if the hit is closer to the camera
            if (minZ < closest || hitIndex == 0) {
                closest = minZ;
                hitNameCount = nameCount;

                // Fill names
                for (int nameIndex = 0; nameIndex < nameCount; nameIndex++) {
                    names[nameIndex] = this.selectBuffer.get();
                }
            } else {
                // Skip names
                for (int nameIndex = 0; nameIndex < nameCount; ++nameIndex) {
                    this.selectBuffer.get();
                }
            }
        }

        if (hitNameCount > 0) {
            this.hitResult = new HitResult(names[0], names[1], names[2], names[3], names[4]);
        } else {
            this.hitResult = null;
        }
    }

    private void render(float partialTicks) {
        pick(partialTicks);
        this.player.handleMouse(hitResult);

        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        setupCamera(partialTicks);

//        glEnable(GL_FOG);
//        glFogi(GL_FOG_MODE, GL_LINEAR);
//        glFogf(GL_FOG_START, -10);
//        glFogf(GL_FOG_END, 20);
//        glFog(GL_FOG_COLOR, this.fogColor);
//        glDisable(GL_FOG);

        glEnable(GL_ALPHA_TEST);
        glAlphaFunc(GL_GREATER, 0f);

        this.levelRenderer.render(0);

//        glEnable(GL_FOG);

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        this.levelRenderer.render(1);
        glDisable(GL_BLEND);

        glDisable(GL_ALPHA_TEST);
        glDisable(GL_TEXTURE_2D);

        if (this.hitResult != null) {
            this.levelRenderer.renderHit(this.hitResult);
        }

//        glDisable(GL_FOG);

        Gui.render(width, height, player);
        Display.update(false);
    }

    public static void main(String[] args) {
        new Minecraft().run();
    }
    
    public Level getLevel() { return this.level; }
}
