package net.meowsers.minecraft.level;

public record Block(int id, int texId, int tint) {

    public boolean isAir() {
        return id == 0;
    }

    public boolean isSolid() {
        return !isAir();
    }

    public boolean blocksLight() {
        return isSolid();
    }
}
