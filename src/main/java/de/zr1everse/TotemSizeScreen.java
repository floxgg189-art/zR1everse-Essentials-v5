package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemSizeScreen extends ZScreen {
    @Override protected String pageName() { return "Totem Size"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.TOTEM_OF_UNDYING); }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ZSlider(left + 10, top + 32, panelW / 2 - 14, "Size",
                () -> Config.get.totemSize, v -> Config.get.totemSize = v, 200));
        backButton(() -> Config.get.totemSize = 100);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        preview(g, left + panelW / 2 + 4, top + 30, panelW / 2 - 14, panelH - 62,
                new ItemStack(Items.TOTEM_OF_UNDYING), Config.get.totemSize,
                "Totem Size - " + Config.get.totemSize + "%", -1);
        g.drawString(font, Status.hand ? "In der Hand: aktiv" : "In der Hand: noch nicht erkannt",
                left + 10, top + 60, Status.hand ? 0xFF7CFF9A : 0xFFFFD36B, true);
    }
}
