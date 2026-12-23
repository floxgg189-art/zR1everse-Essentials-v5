package de.zr1everse.mixin;

import de.zr1everse.LootState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements LootState {
    @Unique private int zr1$percentValue;
    @Unique private float zr1$spinValue;
    @Unique private float zr1$bobValue;

    @Override
    public void zr1$set(int percent, float spin, float bobFix) {
        zr1$percentValue = percent;
        zr1$spinValue = spin;
        zr1$bobValue = bobFix;
    }

    @Override public int zr1$percent() { return zr1$percentValue == 0 ? 100 : zr1$percentValue; }
    @Override public float zr1$spin() { return zr1$spinValue; }
    @Override public float zr1$bobFix() { return zr1$bobValue; }
}
