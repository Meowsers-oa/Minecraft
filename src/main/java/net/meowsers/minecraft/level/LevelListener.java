package net.meowsers.minecraft.level;

public interface LevelListener {
    void lightColumnChanged(int x, int z, int minY, int maxY);

    void blockChanged(int x, int y, int z);

    void allChanged();
}
