package net.meowsers.minecraft.entity;

import net.meowsers.minecraft.level.Block;
import net.meowsers.minecraft.level.Blocks;
import net.meowsers.minecraft.level.Level;
import net.meowsers.minecraft.physics.HitResult;
import net.meowsers.minecraft.physics.AABB;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.List;
import java.util.Random;

public class Player {

    private final Level level;

    public double x, y, z;
    public double prevX, prevY, prevZ;
    public double motionX, motionY, motionZ;
    public float xRotation, yRotation;

    private boolean onGround, debug;
    public static final int PAGE_SIZE = 5;
    private Block selectedBlock = Blocks.STONE;

    public AABB boundingBox;

    public Player(Level level) {
        this.level = level;

        setPosition(level.width / 2, level.getGenerator().getHeightAt(level.width / 2, level.width / 2) + 3, level.depth / 2);
    }

    private void setPosition(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;

        // Player size
        float width = 0.3F;
        float height = 0.9F;

        this.boundingBox = new AABB(x - width, y - height, z - width, x + width, y + height, z + width);
    }

    private void resetPosition() {
        float x = (float) Math.random() * this.level.width;
        float y = (float) (this.level.height + 3);
        float z = (float) Math.random() * this.level.depth;

        setPosition(x, y, z);
    }

    public void turn(float x, float y) {
        this.yRotation += x * 0.15F;
        this.xRotation -= y * 0.15F;

        // Pitch limit
        this.xRotation = Math.max(-90.0F, this.xRotation);
        this.xRotation = Math.min(90.0F, this.xRotation);
    }

    public void handleInput() {
        turn(Mouse.getDX(), Mouse.getDY());
        while(Keyboard.next()) {
            if(Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) handleKeyPress(Keyboard.getEventKey());
        }
    }

    public void handleKeyPress(int key) {
        if(key == Keyboard.KEY_RETURN) level.save();
        if(key == Keyboard.KEY_G) debug = !debug;
        if(key == Keyboard.KEY_B) level.generate(new Random().nextLong());
        
        if(key < Keyboard.KEY_1 || key > Keyboard.KEY_9) return;

        boolean command = Keyboard.isKeyDown(Keyboard.KEY_LMETA) || Keyboard.isKeyDown(Keyboard.KEY_RMETA);
        int number = key - Keyboard.KEY_1 + 1;
        if(!command && number > PAGE_SIZE) return;

        Block block = command ? Blocks.fromId((number - 1) * PAGE_SIZE + 1) : getBlockInSlot(number);
        if(block != Blocks.AIR) selectedBlock = block;
    }

    public int getSelectedSlot() {
        return (selectedBlock.id() - 1) % PAGE_SIZE + 1;
    }

    public Block getBlockInSlot(int slot) {
        int pageStart = selectedBlock.id() - getSelectedSlot();
        return Blocks.fromId(pageStart + slot);
    }

    public void scroll(int wheel) {
        int count = Blocks.count() - 1;
        int slot = selectedBlock.id() - Integer.signum(wheel);
        if (slot < 1) slot = count;
        if (slot > count) slot = 1;
        selectedBlock = Blocks.fromId(slot);
    }

    public void handleMouse(HitResult hit) {
        while(Mouse.next()) {
            int wheel = Mouse.getEventDWheel();
            if(wheel != 0) scroll(wheel);
            if(Mouse.getEventButtonState()) handleMouse(Mouse.getEventButton(), hit);
        }
    }

    public void handleMouse(int button, HitResult hit) {
        if (hit == null) return;

        if (button == 0) {
            level.setBlock(hit.x, hit.y, hit.z, Blocks.AIR);
        } else if (button == 1) {
            int x = hit.x;
            int y = hit.y;
            int z = hit.z;

            if (hit.face == 0) y--;
            if (hit.face == 1) y++;
            if (hit.face == 2) z--;
            if (hit.face == 3) z++;
            if (hit.face == 4) x--;
            if (hit.face == 5) x++;

            level.setBlock(x, y, z, selectedBlock);
        }
    }

    public void tick() {
        if(debug) onGround = true;

        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;

        float forward = 0.0F;
        float vertical = 0.0F;

        if (Keyboard.isKeyDown(Keyboard.KEY_R)) resetPosition();

        if (Keyboard.isKeyDown(Keyboard.KEY_W)) forward--;
        if (Keyboard.isKeyDown(Keyboard.KEY_S)) forward++;
        if (Keyboard.isKeyDown(Keyboard.KEY_A)) vertical--;
        if (Keyboard.isKeyDown(Keyboard.KEY_D)) vertical++;
        
        if ((Keyboard.isKeyDown(Keyboard.KEY_SPACE))) {
            if (this.onGround) this.motionY = 0.12F;
        }

        float speed = this.onGround ? 0.02F : 0.005F;
        if(Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) speed *= 2;
        moveRelative(vertical, forward, speed);

        if(debug && Keyboard.isKeyDown(Keyboard.KEY_LMENU)) {
            if(this.motionY < 0) this.motionY = 0;
        } else this.motionY -= 0.005D;

        move(this.motionX, this.motionY, this.motionZ);

        this.motionX *= 0.91F;
        this.motionY *= 0.98F;
        this.motionZ *= 0.91F;

        if (this.onGround) {
            this.motionX *= 0.8F;
            this.motionZ *= 0.8F;
        }
    }

    public void move(double x, double y, double z) {
        double prevX = x;
        double prevY = y;
        double prevZ = z;

        List<AABB> aABBs = this.level.getCubes(this.boundingBox.expand(x, y, z));

        for (AABB abb : aABBs) y = abb.clipYCollide(this.boundingBox, y);
        
        this.boundingBox.move(0.0F, y, 0.0F);

        for (AABB aABB : aABBs) x = aABB.clipXCollide(this.boundingBox, x);
        this.boundingBox.move(x, 0.0F, 0.0F);

        for (AABB aABB : aABBs) z = aABB.clipZCollide(this.boundingBox, z);
        this.boundingBox.move(0.0F, 0.0F, z);

        this.onGround = prevY != y && prevY < 0.0F;

        if (prevX != x) this.motionX = 0.0D;
        if (prevY != y) this.motionY = 0.0D;
        if (prevZ != z) this.motionZ = 0.0D;

        this.x = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0D;
        this.y = this.boundingBox.minY + 1.62D;
        this.z = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0D;
    }

    private void moveRelative(float x, float z, float speed) {
        float distance = x * x + z * z;

        // Stop moving if too slow
        if (distance < 0.01F)
            return;

        // Apply speed to relative movement
        distance = speed / (float) Math.sqrt(distance);
        x *= distance;
        z *= distance;

        double sin = Math.sin(Math.toRadians(this.yRotation));
        double cos = Math.cos(Math.toRadians(this.yRotation));

        // Move the player in facing direction
        this.motionX += x * cos - z * sin;
        this.motionZ += z * cos + x * sin;
    }
}
