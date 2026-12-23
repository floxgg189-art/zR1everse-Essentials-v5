package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DropGuard {
    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static boolean isLocked(ItemStack stack, boolean fromInventory) {
        Config c = Config.get;
        if (!c.enabled || !c.dropProtection || stack.isEmpty()) return false;
        boolean all = fromInventory ? c.inventoryLock : c.hotbarLock;
        return all || c.protectedItems.contains(id(stack));
    }

    /** Kleines Schloss oben links auf dem Item-Feld. */
    public static void drawLock(GuiGraphics g, int x, int y) {
        g.fill(x + 1, y, x + 4, y + 1, 0xFFE0E6EE);
        g.fill(x + 1, y + 1, x + 2, y + 3, 0xFFE0E6EE);
        g.fill(x + 3, y + 1, x + 4, y + 3, 0xFFE0E6EE);
        g.fill(x, y + 3, x + 5, y + 7, 0xFFFFC83D);
        g.fill(x + 2, y + 4, x + 3, y + 6, 0xFF5A3D00);
    }

    /** true = dieser Drop wird verhindert */
    public static boolean blocks(ItemStack stack, boolean fromInventory) {
        if (!isLocked(stack, fromInventory)) return false;

        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.literal("§9[zR1everse] §fDrop verhindert"), true);
        }
        return true;
    }
}
