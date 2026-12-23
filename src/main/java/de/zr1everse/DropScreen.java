package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DropScreen extends ZScreen {
    @Override protected String pageName() { return "Drop Protection"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.TRIPWIRE_HOOK); }

    @Override
    protected void init() {
        super.init();
        int w = panelW - 20;
        button(left + 10, top + 32, w, 20, () -> "Drop Protection " + (Config.get.dropProtection ? "On" : "Off"),
                () -> Config.get.dropProtection = !Config.get.dropProtection);
        button(left + 10, top + 62, w, 18, () -> "Inventory Lock - " + (Config.get.inventoryLock ? "ON" : "OFF"),
                () -> Config.get.inventoryLock = !Config.get.inventoryLock);
        button(left + 10, top + 83, w, 18, () -> "Hotbar Lock - " + (Config.get.hotbarLock ? "ON" : "OFF"),
                () -> Config.get.hotbarLock = !Config.get.hotbarLock);
        button(left + 10, top + 104, w, 18, () -> "Add item protection",
                () -> minecraft.setScreen(new PickScreen()));
        backButton(() -> {
            Config.get.dropProtection = true;
            Config.get.inventoryLock = false;
            Config.get.hotbarLock = false;
            Config.get.protectedItems.clear();
            Config.save();
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawString(font, Config.get.protectedItems.size() + " protected items", left + 10, top + 130,
                0xFFFFFFFF, true);
        int x = left + 10;
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty() || !Config.get.protectedItems.contains(DropGuard.id(stack))) continue;
            if (x + 20 > left + panelW - 10) break;
            round(g, x, top + 142, 20, 20, button(false));
            g.renderItem(stack, x + 2, top + 144);
            x += 23;
        }
    }
}
