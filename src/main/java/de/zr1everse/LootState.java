package de.zr1everse;

/** Zusatzdaten am Render-Zustand eines Items am Boden. */
public interface LootState {
    void zr1$set(int percent, float spin, float bobFix);
    int zr1$percent();
    float zr1$spin();
    float zr1$bobFix();
}
