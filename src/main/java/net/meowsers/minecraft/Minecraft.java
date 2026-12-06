package net.meowsers.minecraft;

import net.meowsers.minecraft.entity.Player;
import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.physics.HitResult;
import net.meowsers.minecraft.render.Chunk;
import net.meowsers.minecraft.render.LevelRenderer;
import net.meowsers.minecraft.util.Timer;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

import javax.swing.*;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.util.glu.GLU.gluPerspective;
import static org.lwjgl.util.glu.GLU.gluPickMatrix;

public class Minecraft implements Runnable {
    private final Timer timer = new Timer(60);

    private Level level;
    private LevelRenderer levelRenderer;
    private Player player;

    private final FloatBuffer fogColor = BufferUtils.createFloatBuffer(4);

    private final int width = 1024;
    private final int height = 768;

    private final IntBuffer viewportBuffer = BufferUtils.createIntBuffer(16);
    private final IntBuffer selectBuffer = BufferUtils.createIntBuffer(2000);
    private HitResult hitResult;

    public void init() throws LWJGLException {
        this.fogColor.put(new float[]{
                14 / 255.0F,
                11 / 255.0F,
                10 / 255.0F,
                255 / 255.0F
        }).flip();

        Display.setDisplayMode(new DisplayMode(this.width, this.height));

        Display.create();
        Keyboard.create();
        Mouse.create();

        glEnable(GL_TEXTURE_2D);
        glShadeModel(GL_SMOOTH);
        glClearColor(0.5F, 0.8F, 1.0F, 0.0F);
        glClearDepth(1.0);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glDepthFunc(GL_LEQUAL);

        this.level = new Level(256, 64, 256);
        this.levelRenderer = new LevelRenderer(this.level);
        this.player = new Player(this.level);

        Mouse.setGrabbed(true);
    }

    public void destroy() {
        this.level.save();

        Mouse.destroy();
        Keyboard.destroy();
        Display.destroy();
    }

    @Override
    public void run() {
        try { init(); }
         catch (Exception e) {
            JOptionPane.showMessageDialog(null, e, "Failed to start Minecraft", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        int frames = 0;
        long lastTime = System.currentTimeMillis();

        try {
            while (!Keyboard.isKeyDown(1) && !Display.isCloseRequested()) {
                this.timer.advanceTime();

                for (int i = 0; i < this.timer.ticks; ++i)  tick(); 

                update(this.timer.partialTicks); 
                frames++;

                while (System.currentTimeMillis() >= lastTime + 1000L) {
                    System.out.println(frames + " fps, " + Chunk.updates);
                    Chunk.updates = 0;
                    lastTime += 1000l;
                    frames = 0;
                }
            }
        } catch (Exception e) { e.printStackTrace(); } 
        finally { destroy(); }
    }

    private void tick() {
        this.player.tick();
    }

    private void moveCameraToPlayer(float partialTicks) {
        Player player = this.player;

        glTranslatef(0.0f, 0.0f, -0.3f); // Eye height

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

        gluPerspective(70, width / (float) height, 0.05F, 1000);

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        moveCameraToPlayer(partialTicks);
    }

    private void setupPickCamera(float partialTicks, int x, int y) {
        glMatrixMode(GL_PROJECTION);
        glLoadIdentity();

        this.viewportBuffer.clear();
        glGetInteger(GL_VIEWPORT, this.viewportBuffer);

        this.viewportBuffer.flip();
        this.viewportBuffer.limit(16);

        gluPickMatrix(x, y, 5.0f, 5.0f, this.viewportBuffer);
        gluPerspective(70.0f, this.width / (float) this.height, 0.05f, 1000.0f);

        glMatrixMode(GL_MODELVIEW);
        glLoadIdentity();

        moveCameraToPlayer(partialTicks);
    }

    private void pick(float partialTicks) {
        this.selectBuffer.clear();

        glSelectBuffer(this.selectBuffer);
        glRenderMode(GL_SELECT);

        this.setupPickCamera(partialTicks, this.width / 2, this.height / 2);

        this.levelRenderer.pick(this.player); // Render all possible pick selection faces to the target

        this.selectBuffer.flip();
        this.selectBuffer.limit(this.selectBuffer.capacity());

        long closest = 0L;
        int[] names = new int[10];
        int hitNameCount = 0;

        int hits = glRenderMode(GL_RENDER); // Get amount of hits
        for (int hitIndex = 0; hitIndex < hits; hitIndex++) {

            int nameCount = this.selectBuffer.get(); // Get name count
            long minZ = this.selectBuffer.get();
            this.selectBuffer.get();

            if (minZ < closest || hitIndex == 0) { // Check if the hit is closer to the camera
                closest = minZ;
                hitNameCount = nameCount;

                for (int nameIndex = 0; nameIndex < nameCount; nameIndex++) { // Fill names
                    names[nameIndex] = this.selectBuffer.get();
                }
            } else {
                for (int nameIndex = 0; nameIndex < nameCount; ++nameIndex) { // Skip names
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

    
    private void placeBlock(int x, int y, int z, Block block) {
    	this.level.setBlock(x, y, z, block);
    }
    
    private void destroyBlock(int x, int y, int z) {
    	placeBlock(x, y, z, Blocks.AIR);
    }
    
    private void handleMouse(float partialTicks) {
    	float motionX = Mouse.getDX();
        float motionY = Mouse.getDY();

        this.player.turn(motionX, motionY);

        pick(partialTicks);

        while (Mouse.next()) {
            if(Mouse.getEventButtonState() && this.hitResult != null) {
	            switch(Mouse.getEventButton()) {
	            	case 0 -> destroyBlock(this.hitResult.x, this.hitResult.y, this.hitResult.z);
	            	case 1 -> {
	                    int x = this.hitResult.x;
	                    int y = this.hitResult.y;
	                    int z = this.hitResult.z;

	                    if (this.hitResult.face == 0) y--;
	                    if (this.hitResult.face == 1) y++;
	                    if (this.hitResult.face == 2) z--;
	                    if (this.hitResult.face == 3) z++;
	                    if (this.hitResult.face == 4) x--;
	                    if (this.hitResult.face == 5) x++;
	                    placeBlock(x, y, z, this.player.selectedBlock()); 
	            	}
	            }
            }
        }	
    }
    
    private void handleKeyboard() {
    	while (Keyboard.next()) {
            if(Keyboard.getEventKeyState()) {
            	switch(Keyboard.getEventKey()) {
            		case Keyboard.KEY_RETURN -> { this.level.save(); }
            	
            	}
            }            
        }
    }
    
    private void update(float partialTicks) {
    	handleKeyboard();
    	handleMouse(partialTicks);
    	render(partialTicks);
    }


    private void render(float partialTicks) {
    	glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        setupCamera(partialTicks);

        glEnable(GL_FOG);
        glFogi(GL_FOG_MODE, GL_LINEAR);
        glFogf(GL_FOG_START, 64);
        glFogf(GL_FOG_END, 128);
        glFog(GL_FOG_COLOR, this.fogColor);
        glDisable(GL_FOG);

        this.levelRenderer.render(0);
        glEnable(GL_FOG);
        this.levelRenderer.render(1);
        glDisable(GL_TEXTURE_2D);
        
        if (this.hitResult != null) this.levelRenderer.renderHit(this.hitResult);
        
        glDisable(GL_FOG);
        Display.update();
    }
    
    public static void main(String[] args) {
        new Thread(new Minecraft()).start();
    }
}
