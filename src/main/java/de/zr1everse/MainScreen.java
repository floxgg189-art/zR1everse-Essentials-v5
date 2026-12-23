package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public class MainScreen extends ZScreen {
    private ZButton drop;
    private EditBox search;

    @Override
    protected void init() {
        super.init();
        int inner = panelW - 20;
        int gridTop = top + s(62);
        int tileW = (inner - 18) / 4;
        int tileH = (top + panelH - 44 - gridTop - 6) / 2;

        ZButton[] tiles = {
                tile(0, gridTop, tileW, tileH, "Drop\nProtection", ItemStack.EMPTY, DropScreen::new),
                tile(1, gridTop, tileW, tileH, "Dropped\nLoot", new ItemStack(Items.CHEST), LootScreen::new),
                tile(2, gridTop, tileW, tileH, "Kill\nEffects", new ItemStack(Items.NETHER_STAR),
                        () -> new EffectScreen(false)),
                tile(3, gridTop, tileW, tileH, "Mace\nEffects", new ItemStack(Items.MACE),
                        () -> new EffectScreen(true)),
                tile(4, gridTop, tileW, tileH, "Dropped Item\nScale", new ItemStack(Items.ITEM_FRAME),
                        ItemScaleScreen::new),
                tile(5, gridTop, tileW, tileH, "Totem\nSize", new ItemStack(Items.TOTEM_OF_UNDYING),
                        TotemSizeScreen::new),
                tile(6, gridTop, tileW, tileH, "Totem Pop\nSize", new ItemStack(Items.ENCHANTED_GOLDEN_APPLE),
                        TotemPopScreen::new),
                tile(7, gridTop, tileW, tileH, "Shield\nSize", new ItemStack(Items.SHIELD), ShieldScreen::new)
        };
        drop = tiles[0];

        search = new EditBox(font, left + 16, top + s(42) + 4, inner - 12, 12, Component.literal("Search"));
        search.setBordered(false);
        search.setResponder(text -> {
            for (ZButton tile : tiles) {
                String name = tile.getMessage().getString().replace('\n', ' ').toLowerCase();
                tile.visible = name.contains(text.toLowerCase());
            }
        });
        addRenderableWidget(search);
        for (ZButton tile : tiles) addRenderableWidget(tile);

        button(left + panelW - 40, top + 7, 16, 16, () -> "x", this::onClose);

        int third = (inner - 12) / 3;
        int y = top + panelH - 36;
        button(left + 10, y, third, 18, () -> "Scale " + Config.get.menuScale + "%", () -> {
            Config.get.menuScale = Config.get.menuScale >= 130 ? 80 : Config.get.menuScale + 10;
            rebuildWidgets();
        });
        button(left + 16 + third, y, third, 18,
                () -> "Mod enabled - " + (Config.get.enabled ? "ON" : "OFF"),
                () -> Config.get.enabled = !Config.get.enabled);
        button(left + 22 + third * 2, y, third, 18,
                () -> "Design: " + (Config.get.design == 0 ? "Frost" : "Nacht"),
                () -> Config.get.design = Config.get.design == 0 ? 1 : 0);
    }

    private ZButton tile(int index, int gridTop, int w, int h, String name, ItemStack icon,
                         Supplier<Screen> screen) {
        int x = left + 10 + (index % 4) * (w + 6);
        int y = gridTop + (index / 4) * (h + 6);
        return new ZButton(x, y, w, h, () -> name, icon, () -> minecraft.setScreen(screen.get()));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        round(g, left + 10, top + s(42), panelW - 20, 16, button(false));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Snow Edition", left + panelW / 2, top + s(27), 0xFFDCEBFA);
        g.drawCenteredString(font, "zR1everse", left + panelW / 2, top + panelH - 13, 0xFF8FDCFF);
        if (search.getValue().isEmpty()) {
            g.drawCenteredString(font, "Search", left + panelW / 2, top + s(42) + 4, 0xFFDCEBFA);
        }
        if (!drop.visible) return;
        int x = drop.getX() + drop.getWidth() / 2;
        int y = drop.getY() + (drop.getHeight() - 40) / 2;
        g.fill(x - 4, y, x + 4, y + 2, 0xFFE0E6EE);
        g.fill(x - 4, y + 2, x - 2, y + 7, 0xFFE0E6EE);
        g.fill(x + 2, y + 2, x + 4, y + 7, 0xFFE0E6EE);
        g.fill(x - 6, y + 7, x + 6, y + 16, 0xFFFFC83D);
        g.fill(x - 1, y + 9, x + 1, y + 13, 0xFF5A3D00);
    }
}
