package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Regler von 10 % bis max, mit Klicken oder Ziehen. */
public class ZSlider extends AbstractWidget {
    private final String name;
    private final IntSupplier get;
    private final IntConsumer set;
    private final int max;

    public ZSlider(int x, int y, int w, String name, IntSupplier get, IntConsumer set, int max) {
        super(x, y, w, 20, Component.literal(name));
        this.name = name;
        this.get = get;
        this.set = set;
        this.max = max;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        ZScreen.round(g, getX(), getY(), width, height, ZScreen.button(isHoveredOrFocused()));
        var font = Minecraft.getInstance().font;
        g.drawString(font, name + "  " + get.getAsInt() + "%", getX() + 6, getY() + 4, 0xFFFFFFFF, true);
        int knob = getX() + 4 + (width - 12) * (get.getAsInt() - 10) / (max - 10);
        g.fill(getX() + 4, getY() + height - 5, getX() + width - 4, getY() + height - 4, 0x80FFFFFF);
        g.fill(knob, getY() + height - 7, knob + 4, getY() + height - 2, 0xFFFFFFFF);
    }

    private void apply(double mouseX) {
        double part = Math.max(0, Math.min(1, (mouseX - getX() - 6) / (width - 12)));
        set.accept((int) Math.round((10 + part * (max - 10)) / 5.0) * 5);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        apply(event.x());
    }

    public void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        apply(event.x());
    }

    public void onRelease(MouseButtonEvent event) {
        Config.save();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
