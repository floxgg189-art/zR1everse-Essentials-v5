package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class LootScreen extends ZScreen {
    private static final String[] STYLES = {"3D Spinning (Vanilla)", "3D Facing Camera", "3D Standing",
            "2D Spinning", "2D Facing Camera", "2D Standing", "Flat Loot"};

    @Override protected String pageName() { return "Dropped Loot"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.CHEST); }

    @Override
    protected void init() {
        super.init();
        int w = panelW / 2 - 14;
        int step = (panelH - 60) / 8;
        int y = top + 30;
        button(left + 10, y, w, step - 2, () -> "Dropped Loot " + (Config.get.lootOn ? "On" : "Off"),
                () -> Config.get.lootOn = !Config.get.lootOn);
        for (int i = 0; i < STYLES.length; i++) {
            int style = i;
            button(left + 10, y + (i + 1) * step, w, step - 2, () -> STYLES[style],
                    () -> Config.get.lootStyle = style)
                    .selectedWhen(() -> Config.get.lootStyle == style);
        }
        backButton(() -> {
            Config.get.lootOn = true;
            Config.get.lootStyle = 0;
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int style = Config.get.lootOn ? Math.floorMod(Config.get.lootStyle, STYLES.length) : 0;
        preview(g, left + panelW / 2 + 4, top + 30, panelW / 2 - 14, panelH - 62,
                new ItemStack(Items.TOTEM_OF_UNDYING), Config.get.itemSize,
                STYLES[style] + " - " + Config.get.itemSize + "%", style);
    }
}
