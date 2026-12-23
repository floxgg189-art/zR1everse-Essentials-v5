package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ZButton extends AbstractWidget {
    private final Supplier<String> label;
    private final Runnable action;
    private final ItemStack icon;
    private BooleanSupplier selected = () -> false;

    public ZButton(int x, int y, int w, int h, Supplier<String> label, ItemStack icon, Runnable action) {
        super(x, y, w, h, Component.literal(label.get()));
        this.label = label;
        this.icon = icon;
        this.action = action;
    }

    public ZButton selectedWhen(BooleanSupplier value) {
        selected = value;
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        boolean active = isHoveredOrFocused() || selected.getAsBoolean();
        ZScreen.round(g, getX(), getY(), width, height, ZScreen.button(active));
        var font = Minecraft.getInstance().font;
        int cx = getX() + width / 2;
        String text = label.get();
        if (icon != null && text.isEmpty()) {
            g.renderItem(icon, cx - 8, getY() + (height - 16) / 2);
        } else if (icon != null) {
            String[] lines = text.split("\n");
            int y = getY() + (height - 20 - lines.length * 10) / 2;
            g.renderItem(icon, cx - 8, y);
            for (int i = 0; i < lines.length; i++) {
                g.drawCenteredString(font, lines[i], cx, y + 20 + i * 10, 0xFFFFFFFF);
            }
        } else {
            g.drawCenteredString(font, text, cx, getY() + (height - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
        Config.save();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
