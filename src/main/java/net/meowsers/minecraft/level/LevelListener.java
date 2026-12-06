package net.meowsers.minecraft.level;

public interface LevelListener {
    /**
     * Gets called when a block changed it's light level
     *
     * @param x    Block position x
     * @param z    Block position z
     * @param minY Minimum block position Y (Start range)
     * @param maxY Maximum block position Y (End range)
     */
    void lightColumnChanged(int x, int z, int minY, int maxY);

    /**
     * Gets called when a block changed it's type
     *
     * @param x Block position x
     * @param y Block position y
     * @param z Block position z
     */
    void blockChanged(int x, int y, int z);

    /**
     * Gets called when the entire level changed
     */
    void allChanged();
}