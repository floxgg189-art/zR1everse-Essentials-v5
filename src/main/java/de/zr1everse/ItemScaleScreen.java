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

/** Groesse am Boden: fuer alle Items oder fuer einzelne. */
public class ItemScaleScreen extends ZScreen {
    private String selected = "";
    private String query = "";
    private final List<ZButton> grid = new ArrayList<>();

    @Override protected String pageName() { return "Dropped Item Scale"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.ITEM_FRAME); }

    @Override
    protected void init() {
        super.init();
        grid.clear();
        int w = panelW / 2 - 14;

        addRenderableWidget(new ZButton(left + 10, top + 28, w, 16, () -> "Alle Items", null, () -> {
            selected = "";
            rebuildWidgets();
        }).selectedWhen(() -> selected.isEmpty()));

        EditBox search = new EditBox(font, left + 10, top + 47, w, 14, Component.literal("Item suchen"));
        search.setHint(Component.literal("Item suchen"));
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            fillGrid();
        });
        addRenderableWidget(search);
        fillGrid();

        addRenderableWidget(new ZSlider(left + 10, top + panelH - 52, w, "Size",
                () -> selected.isEmpty() ? Config.get.itemSize
                        : Config.get.itemSizes.getOrDefault(selected, Config.get.itemSize),
                value -> {
                    if (selected.isEmpty()) Config.get.itemSize = value;
                    else Config.get.itemSizes.put(selected, value);
                }, 300));

        backButton(() -> {
            if (selected.isEmpty()) {
                Config.get.itemSize = 100;
                Config.get.itemSizes.clear();
            } else {
                Config.get.itemSizes.remove(selected);
            }
        });
    }

    /** Ohne Suche: Inventar und schon eingestellte Items. Mit Suche: alle passenden. */
    private void fillGrid() {
        grid.forEach(this::removeWidget);
        grid.clear();

        Map<String, ItemStack> items = new LinkedHashMap<>();
        String q = query.toLowerCase().trim();
        if (q.isEmpty()) {
            if (minecraft.player != null) {
                var inventory = minecraft.player.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) add(items, inventory.getItem(i));
            }
            for (Item item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (Config.get.itemSizes.containsKey(DropGuard.id(stack))) add(items, stack);
            }
        } else {
            for (Item item : BuiltInRegistries.ITEM) {
                ItemStack stack = new ItemStack(item);
                if (DropGuard.id(stack).contains(q.replace(' ', '_'))
                        || stack.getHoverName().getString().toLowerCase().contains(q)) add(items, stack);
            }
        }

        int columns = Math.max(1, (panelW / 2 - 14) / 20);
        int rows = Math.max(1, (panelH - 120) / 20);
        int i = 0;
        for (var entry : items.entrySet()) {
            if (i >= columns * rows) break;
            String id = entry.getKey();
            ZButton button = new ZButton(left + 10 + (i % columns) * 20, top + 65 + (i / columns) * 20, 18, 18,
                    () -> "", entry.getValue(), () -> selected = id)
                    .selectedWhen(() -> selected.equals(id));
            grid.add(button);
            addRenderableWidget(button);
            i++;
        }
    }

    private static void add(Map<String, ItemStack> items, ItemStack stack) {
        if (!stack.isEmpty()) items.putIfAbsent(DropGuard.id(stack), new ItemStack(stack.getItem()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        ItemStack stack = new ItemStack(Items.DIAMOND);
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack candidate = new ItemStack(item);
            if (!candidate.isEmpty() && DropGuard.id(candidate).equals(selected)) stack = candidate;
        }
        int percent = selected.isEmpty() ? Config.get.itemSize
                : Config.get.itemSizes.getOrDefault(selected, Config.get.itemSize);
        String name = selected.isEmpty() ? "Alle Items" : stack.getHoverName().getString();
        preview(g, left + panelW / 2 + 4, top + 28, panelW / 2 - 14, panelH - 72, stack, percent,
                name + " " + percent + "%", -1);
        g.drawString(font, Status.ground && Status.groundRead ? "Am Boden: aktiv" : "Am Boden: noch nicht erkannt",
                left + panelW / 2 + 4, top + panelH - 40, Status.ground && Status.groundRead ? 0xFF7CFF9A : 0xFFFFD36B, true);
    }
}
