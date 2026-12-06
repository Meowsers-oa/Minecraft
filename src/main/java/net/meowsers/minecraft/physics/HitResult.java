package net.meowsers.minecraft.physics;


public class HitResult {

    public int x;
    public int y;
    public int z;

    public int type;
    public int face;

    /**
     * Target block over mouse
     *
     * @param x    Block position x
     * @param y    Block position y
     * @param z    Block position z
     * @param type Type of result
     * @param face Face id of the block
     */
    public HitResult(int x, int y, int z, int type, int face) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.type = type;
        this.face = face;
    }
}
