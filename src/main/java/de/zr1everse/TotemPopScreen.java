package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemPopScreen extends ZScreen {
    @Override protected int baseWidth() { return 200; }
    @Override protected String pageName() { return "Totem Pop Size"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.TOTEM_OF_UNDYING); }

    @Override
    protected void init() {
        super.init();
        int w = panelW - 20;
        button(left + 10, top + 34, w, 20, () -> "Totem Pop " + (Config.get.totemPopOn ? "On" : "Off"),
                () -> Config.get.totemPopOn = !Config.get.totemPopOn);
        addRenderableWidget(new ZSlider(left + 10, top + 62, w, "Pop Size",
                () -> Config.get.totemPopSize, v -> Config.get.totemPopSize = v, 200));
        button(left + 10, top + 90, w, 18, () -> "Replay", () -> play(false));
        button(left + 10, top + 112, w, 18, () -> "Test in game", () -> play(true));
        backButton(() -> {
            Config.get.totemPopOn = true;
            Config.get.totemPopSize = 100;
        });
    }

    /** Spielt den Totem-Pop nur lokal ab, es geht nichts an den Server. */
    private void play(boolean closeMenu) {
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) return;
        var packet = new ClientboundEntityEventPacket(minecraft.player, (byte) 35);
        if (closeMenu) minecraft.setScreen(null);
        connection.handleEntityEvent(packet);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, Status.totemPop ? "Groesse: aktiv" : "Groesse: noch nicht erkannt",
                left + panelW / 2, top + 138, Status.totemPop ? 0xFF7CFF9A : 0xFFFFD36B);
    }
}
