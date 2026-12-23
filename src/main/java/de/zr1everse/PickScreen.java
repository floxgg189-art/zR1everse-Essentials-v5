package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Items suchen und schuetzen. */
public class PickScreen extends ZScreen {
    private String query = "";
    private final List<ZButton> grid = new ArrayList<>();
    private final Map<ZButton, ItemStack> shown = new LinkedHashMap<>();

    @Override protected String pageName() { return "Add item protection"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.TRIPWIRE_HOOK); }

    @Override
    protected void init() {
        super.init();
        grid.clear();
        shown.clear();
        EditBox search = new EditBox(font, left + 10, top + 30, panelW - 20, 16,
                Component.literal("Item suchen"));
        search.setHint(Component.literal("Item suchen"));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            fillGrid();
        });
        addRenderableWidget(search);
        fillGrid();
        button(left + 10, top + panelH - 26, 100, 18, () -> "Back",
                () -> minecraft.setScreen(new DropScreen()));
    }

    private void fillGrid() {
        grid.forEach(this::removeWidget);
        grid.clear();
        shown.clear();

        Map<String, ItemStack> items = new LinkedHashMap<>();
        String q = query.toLowerCase().trim();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty()) continue;
            String id = DropGuard.id(stack);
            boolean match = q.isEmpty()
                    ? Config.get.protectedItems.contains(id)
                    : id.contains(q.replace(' ', '_'))
                      || stack.getHoverName().getString().toLowerCase().contains(q);
            if (match) items.put(id, stack);
        }
        if (q.isEmpty() && minecraft.player != null) {
            var inventory = minecraft.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) items.putIfAbsent(DropGuard.id(stack), new ItemStack(stack.getItem()));
            }
        }

        int columns = Math.max(1, (panelW - 20) / 22);
        int rows = Math.max(1, (panelH - 96) / 22);
        int i = 0;
        for (var entry : items.entrySet()) {
            if (i >= columns * rows) break;
            String id = entry.getKey();
            ZButton button = new ZButton(left + 10 + (i % columns) * 22, top + 52 + (i / columns) * 22, 20, 20,
                    () -> "", entry.getValue(), () -> {
                if (!Config.get.protectedItems.remove(id)) Config.get.protectedItems.add(id);
            }).selectedWhen(() -> Config.get.protectedItems.contains(id));
            grid.add(button);
            shown.put(button, entry.getValue());
            addRenderableWidget(button);
            i++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        String hovered = "";
        for (var entry : shown.entrySet()) {
            ZButton button = entry.getKey();
            if (Config.get.protectedItems.contains(DropGuard.id(entry.getValue()))) {
                DropGuard.drawLock(g, button.getX() + 1, button.getY() + 1);
            }
            if (button.isMouseOver(mouseX, mouseY)) hovered = entry.getValue().getHoverName().getString();
        }
        g.drawString(font, hovered, left + 10, top + panelH - 40, 0xFF8FDCFF, true);
    }
}
