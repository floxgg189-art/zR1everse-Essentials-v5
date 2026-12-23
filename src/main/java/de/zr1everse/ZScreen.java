package de.zr1everse;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Gemeinsames Fenster: abgerundet, halbtransparent, Schnee. */
public abstract class ZScreen extends Screen {
    protected int left, top, panelW, panelH;

    protected ZScreen() {
        super(Component.literal("zR1everse Essentials"));
    }

    protected int baseWidth() { return 360; }
    protected int baseHeight() { return 232; }
    protected String pageName() { return ""; }
    protected ItemStack pageIcon() { return ItemStack.EMPTY; }

    protected int s(int value) {
        return value * Config.get.menuScale / 100;
    }

    @Override
    protected void init() {
        panelW = Math.min(s(baseWidth()), width - 16);
        panelH = Math.min(s(baseHeight()), height - 12);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
    }

    static int button(boolean active) {
        if (Config.get.design == 0) return active ? 0xE05A93C8 : 0xA81C3A60;
        return active ? 0xE02A5A96 : 0xA80A1428;
    }

    static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    /** Ohne Weichzeichner, damit man die Welt wie im Vorbild sieht. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        round(g, left, top, panelW, panelH, Config.get.design == 0 ? 0xB86C93BC : 0xC00E1C36);

        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 80; i++) {
            double fall = (time * (9 + i % 7 * 3) + i * 53) % (panelH - 6);
            int x = left + 7 + (int) ((i * 97) % (panelW - 14) + Math.sin(time + i) * 5);
            int y = top + 2 + (int) fall;
            int size = i % 8 == 0 ? 2 : 1;
            g.fill(x, y, x + size, y + size, 0xD0FFFFFF);
        }
    }

    /** Drei Schneekristalle wie ein Zweig an der Ecke. */
    private void corner(GuiGraphics g, int x, int y, int dir) {
        flake(g, x, y, 6);
        flake(g, x + 12 * dir, y - 2, 4);
        flake(g, x + 3 * dir, y + 11, 3);
    }

    private void flake(GuiGraphics g, int x, int y, int r) {
        g.fill(x - r, y, x + r + 1, y + 1, 0xFFFFFFFF);
        g.fill(x, y - r, x + 1, y + r + 1, 0xFFFFFFFF);
        for (int i = -r + 2; i <= r - 2; i++) {
            g.fill(x + i, y + i, x + i + 1, y + i + 1, 0xFFBFE6FF);
            g.fill(x + i, y - i, x + i + 1, y - i + 1, 0xFFBFE6FF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        corner(g, left + 6, top + 3, 1);
        corner(g, left + panelW - 7, top + 3, -1);
        if (pageName().isEmpty()) {
            drawTitle(g);
        } else {
            g.renderItem(pageIcon(), left + 24, top + 8);
            g.drawString(font, pageName(), left + 46, top + 12, 0xFFFFFFFF, true);
        }
    }

    private void drawTitle(GuiGraphics g) {
        String name = "zR1everse";
        Component rest = Component.literal(" Essentials").withStyle(ChatFormatting.BOLD);
        int total = font.width(rest);
        for (char c : name.toCharArray()) total += font.width(bold(c));

        g.pose().pushMatrix();
        g.pose().translate(left + panelW / 2.0F - total * 0.75F, top + 9);
        g.pose().scale(1.5F, 1.5F);
        int x = 0;
        double glint = (System.currentTimeMillis() % 2200) / 2200.0 * (name.length() + 8) - 4;
        for (int i = 0; i < name.length(); i++) {
            double mix = Math.max(0, 1 - Math.abs(i - glint) / 2.0);
            int red = (int) (0x6F + (0xFF - 0x6F) * mix);
            int green = (int) (0xD4 + (0xFF - 0xD4) * mix);
            Component letter = bold(name.charAt(i));
            g.drawString(font, letter, x, 0, 0xFF000000 | red << 16 | green << 8 | 0xFF, true);
            x += font.width(letter);
        }
        g.drawString(font, rest, x, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
    }

    private static Component bold(char c) {
        return Component.literal(String.valueOf(c)).withStyle(ChatFormatting.BOLD);
    }

    /** Vorschau ueber einem Grasblock. style -1 = schweben, sonst Dropped-Loot-Modus. */
    protected void preview(GuiGraphics g, int x, int y, int w, int h, ItemStack stack, int percent,
                           String text, int style) {
        g.drawCenteredString(font, text, x + w / 2, y, 0xFFFFFFFF);
        round(g, x, y + 12, w, h - 12, button(false));
        g.enableScissor(x, y + 13, x + w, y + h - 1);

        int cx = x + w / 2;
        int blockTop = y + h - 62;
        scaled(g, new ItemStack(Items.GRASS_BLOCK), cx, blockTop + 28, 3.5F, 3.5F);

        double time = System.currentTimeMillis() / 1000.0;
        float scale = 2.0F * percent / 100.0F;
        float bob = (style == 2 || style == 5) ? 0 : (float) Math.sin(time * 2.5) * 3;
        float cy = blockTop - 8 * scale + 2 + bob;
        float sx = 1;
        if (style == 0 || style == 3) sx = (float) Math.max(0.12, Math.abs(Math.cos(time * 2)));
        if (style == 2 || style == 5) sx = 0.7F;

        if (style == 6) {
            scaled(g, stack, cx, blockTop + 14, scale, scale * 0.35F);
        } else {
            if (style >= 0 && style <= 2) {
                // 3D: versetzte Schichten zeigen die Dicke
                float depth = style == 0 ? (float) Math.sin(time * 2) * 3 : 3;
                scaled(g, stack, cx + depth * scale, cy, scale * sx, scale);
                scaled(g, stack, cx + depth * scale / 2, cy, scale * sx, scale);
            }
            scaled(g, stack, cx, cy, scale * sx, scale);
        }
        g.disableScissor();
    }

    private void scaled(GuiGraphics g, ItemStack stack, float cx, float cy, float sx, float sy) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(sx, sy);
        g.renderItem(stack, -8, -8);
        g.pose().popMatrix();
    }

    protected ZButton button(int x, int y, int w, int h, java.util.function.Supplier<String> label, Runnable action) {
        return addRenderableWidget(new ZButton(x, y, w, h, label, null, action));
    }

    protected void backButton(Runnable reset) {
        int w = Math.min(100, (panelW - 26) / 2);
        int y = top + panelH - 26;
        button(left + 10, y, w, 18, () -> "Back", () -> minecraft.setScreen(new MainScreen()));
        if (reset != null) {
            button(left + panelW - 10 - w, y, w, 18, () -> "Reset to default", () -> {
                reset.run();
                rebuildWidgets();
            });
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
