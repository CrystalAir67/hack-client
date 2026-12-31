package com.novaris.donut;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class DashboardScreen extends Screen {
    private static final int GAP = 6;
    private static final int MARGIN = 7;
    private static final String[][] COLUMNS = {
            {"PLAYER", "Fullbright", "Sprint"},
            {"HUD", "Coordinates", "FPS Counter", "CPS Counter", "Armour HUD", "Totem Counter", "Elytra HUD"},
            {"WORLD", "Death Coordinates", "Waypoints", "Save Position", "Remove Latest"},
            {"TOOLS", "Price Calculator"},
            {"CONFIGS", "Default Profile", "Reset Modules"}
    };
    private String notice = "Ready";

    public DashboardScreen() { super(Component.literal("Novaris ClickGUI")); }

    @Override
    protected void init() {
        int colWidth = Math.max(105, Math.min(150,
                (width - MARGIN * 2 - GAP * (COLUMNS.length - 1)) / COLUMNS.length));
        int total = colWidth * COLUMNS.length + GAP * (COLUMNS.length - 1);
        int startX = Math.max(MARGIN, (width - total) / 2);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = startX + c * (colWidth + GAP);
            int y = 46;
            for (int i = 1; i < COLUMNS[c].length; i++) {
                final int column = c, item = i;
                addRenderableWidget(Button.builder(Component.literal(label(column, item)), b -> {
                    activate(column, item);
                    rebuildWidgets();
                }).bounds(x + 6, y + (i - 1) * 27, colWidth - 12, 21).build());
            }
        }
    }

    private String label(int column, int item) {
        String name = COLUMNS[column][item];
        if (column == 2 && item >= 3) return name;
        if (column == 3 || column == 4) return name;
        if (name.equals("Save Position") || name.equals("Remove Latest")) return name;
        boolean enabled = NovarisData.isModuleEnabled(name);
        return (enabled ? "● " : "○ ") + name;
    }

    private void activate(int column, int item) {
        String name = COLUMNS[column][item];
        if (name.equals("Save Position")) {
            notice = NovarisData.saveCurrentLocation(Minecraft.getInstance())
                    ? "Waypoint saved" : "Could not save waypoint";
        } else if (name.equals("Remove Latest")) {
            NovarisData.removeLastLocation();
            notice = "Latest waypoint removed";
        } else if (name.equals("Default Profile")) {
            notice = "Module states are saved locally";
        } else if (name.equals("Reset Modules")) {
            NovarisData.resetModules();
            notice = "Module switches reset";
        } else if (name.equals("Price Calculator")) {
            notice = "Price calculator: use chat command /novarisprice <price> <quantity>";
        } else {
            boolean enabled = NovarisData.toggleModule(name);
            notice = name + (enabled ? " enabled" : " disabled");
        }
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int colWidth = Math.max(105, Math.min(150,
                (width - MARGIN * 2 - GAP * (COLUMNS.length - 1)) / COLUMNS.length));
        int total = colWidth * COLUMNS.length + GAP * (COLUMNS.length - 1);
        int startX = Math.max(MARGIN, (width - total) / 2);
        int panelHeight = Math.max(185, height - 42);
        g.fill(0, 0, width, height, 0x72040A14);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = startX + c * (colWidth + GAP);
            g.fill(x - 1, 7, x + colWidth + 1, 7 + panelHeight, 0xFF050912);
            g.fill(x, 8, x + colWidth, 7 + panelHeight, 0xE8172232);
            g.fill(x, 8, x + colWidth, 37, 0xFF111A28);
            g.fill(x, 36, x + colWidth, 37, 0xFF5264A0);
            g.text(font, COLUMNS[c][0], x + 7, 18, 0xFFE8ECF5);
        }
        int worldX = startX + 2 * (colWidth + GAP);
        g.text(font, NovarisData.getLocations().size() + " saved", worldX + 8, 151, 0xFFBDAAFF);
        int toolX = startX + 3 * (colWidth + GAP);
        g.text(font, "Price × quantity", toolX + 8, 77, 0xFF9AA8BD);
        int configX = startX + 4 * (colWidth + GAP);
        g.text(font, "Local profile", configX + 8, 77, 0xFFBDAAFF);
        g.text(font, "Saved automatically", configX + 8, 96, 0xFF9AA8BD);
        g.text(font, "Right Shift: open/close", configX + 8, 115, 0xFF9AA8BD);
        g.text(font, "NOVARIS  •  " + notice, startX + 2, height - 17, 0xFFBDAAFF);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }
}
