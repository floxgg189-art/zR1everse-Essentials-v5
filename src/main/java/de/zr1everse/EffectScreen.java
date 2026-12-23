package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Eine Seite fuer Kill- oder Mace-Effekte. */
public class EffectScreen extends ZScreen {
    private final boolean mace;

    public EffectScreen(boolean mace) {
        this.mace = mace;
    }

    @Override protected int baseWidth() { return 240; }
    @Override protected String pageName() { return mace ? "Mace Effects" : "Kill Effects"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(mace ? Items.MACE : Items.NETHER_STAR); }

    private boolean on() {
        return mace ? Config.get.maceEffects : Config.get.killEffects;
    }

    private int style() {
        int value = mace ? Config.get.maceStyle : Config.get.killStyle;
        return Math.max(0, Math.min(value, KillEffect.STYLES.length - 1));
    }

    private void setStyle(int value) {
        int max = KillEffect.STYLES.length - 1;
        value = Math.max(0, Math.min(value, max));
        if (mace) Config.get.maceStyle = value;
        else Config.get.killStyle = value;
    }

    private void cycle(int delta) {
        int max = KillEffect.STYLES.length;
        int value = (style() + delta) % max;
        if (value < 0) value += max;
        setStyle(value);
    }

    @Override
    protected void init() {
        super.init();
        int w = panelW - 20;
        button(left + 10, top + 30, w, 18, () -> pageName() + (on() ? " On" : " Off"), () -> {
            if (mace) Config.get.maceEffects = !Config.get.maceEffects;
            else Config.get.killEffects = !Config.get.killEffects;
        });
        button(left + 10, top + 52, (w - 4) / 2, 18, () -> "< Prev", () -> cycle(-1));
        button(left + 12 + (w - 4) / 2, top + 52, (w - 4) / 2, 18, () -> "Next >", () -> cycle(1));
        button(left + 10, top + 74, w, 18, () -> "Style: " + KillEffect.STYLES[style()], () -> {});
        button(left + 10, top + 98, w, 18, () -> "Test in game", () -> {
            if (minecraft.player == null) return;
            KillEffect.test(minecraft.player, style());
            minecraft.setScreen(null);
        });
        backButton(() -> {
            if (mace) Config.get.maceEffects = true;
            else Config.get.killEffects = true;
            setStyle(0);
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Aktueller Style: " + (style() + 1) + "/" + KillEffect.STYLES.length,
                left + panelW / 2, top + 126, 0xFFFFFFFF);
        g.drawCenteredString(font, KillEffect.STYLES[style()],
                left + panelW / 2, top + 138, 0xFFFFFFFF);
        g.drawCenteredString(font, "Treffer erkannt: " + Status.attacks, left + panelW / 2, top + 160, 0xFFFFFFFF);
        g.drawCenteredString(font, "Animationen gestartet: " + Status.animations,
                left + panelW / 2, top + 172, 0xFFFFFFFF);
    }
}
