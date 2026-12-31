package com.novaris.donut;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class DashboardScreen extends Screen {
    private static final int GAP = 7;
    private static final int MARGIN = 8;
    private static final int PANEL_TOP = 8;
    private static final int PANEL_BOTTOM = 8;
    private static final String[][] COLUMNS = {
            {"MINING", "Mining Tracker", "Reset Timer"},
            {"WAYPOINTS", "Save Position", "Remove Latest"},
            {"PLAYER WATCH", "Player Watch"},
            {"SESSION", "Tracked Time", "Saved Waypoints", "Movement Flags"},
            {"CONFIGS", "default", "Local Save", "Right Shift"}
    };
    private String notice = "Ready";

    public DashboardScreen() {
        super(Component.literal("Novaris ClickGUI"));
    }

    @Override
    protected void init() {
        int available = width - MARGIN * 2 - GAP * (COLUMNS.length - 1);
        int colWidth = Math.max(112, Math.min(156, available / COLUMNS.length));
        int total = colWidth * COLUMNS.length + GAP * (COLUMNS.length - 1);
        int startX = Math.max(MARGIN, (width - total) / 2);
        int panelHeight = Math.max(210, height - PANEL_TOP - PANEL_BOTTOM - 26);

        for (int c = 0; c < COLUMNS.length; c++) {
            final int column = c;
            int x = startX + c * (colWidth + GAP);
            int y = PANEL_TOP + 39;
            for (int i = 1; i < COLUMNS[c].length; i++) {
                final int item = i;
                String label = moduleLabel(column, item);
                addRenderableWidget(Button.builder(Component.literal(label), button -> {
                    activate(column, item);
                    rebuildWidgets();
                }).bounds(x + 7, y + (i - 1) * 29, colWidth - 14, 23).build());
            }
        }
    }

    private String moduleLabel(int column, int item) {
        return switch (column) {
            case 0 -> item == 1
                    ? (NovarisData.isMiningTrackerEnabled() ? "● Mining Tracker" : "Mining Tracker")
                    : "Reset Timer";
            case 1 -> item == 1 ? "Save Position" : "Remove Latest";
            case 2 -> SuspicionMonitor.isEnabled() ? "● Player Watch" : "Player Watch";
            case 3 -> COLUMNS[column][item];
            default -> COLUMNS[column][item];
        };
    }

    private void activate(int column, int item) {
        if (column == 0 && item == 1) {
            NovarisData.setMiningTrackerEnabled(!NovarisData.isMiningTrackerEnabled());
            notice = NovarisData.isMiningTrackerEnabled() ? "Mining tracker enabled" : "Mining tracker disabled";
        } else if (column == 0 && item == 2) {
            NovarisData.resetMiningMillis();
            notice = "Mining timer reset";
        } else if (column == 1 && item == 1) {
            boolean saved = NovarisData.saveCurrentLocation(Minecraft.getInstance());
            notice = saved ? "Waypoint saved" : "No player or waypoint already saved";
        } else if (column == 1 && item == 2) {
            NovarisData.removeLastLocation();
            notice = "Latest waypoint removed";
        } else if (column == 2) {
            SuspicionMonitor.setEnabled(!SuspicionMonitor.isEnabled());
            notice = SuspicionMonitor.isEnabled() ? "Player Watch enabled" : "Player Watch disabled";
        } else {
            notice = "Information panel";
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int available = width - MARGIN * 2 - GAP * (COLUMNS.length - 1);
        int colWidth = Math.max(112, Math.min(156, available / COLUMNS.length));
        int total = colWidth * COLUMNS.length + GAP * (COLUMNS.length - 1);
        int startX = Math.max(MARGIN, (width - total) / 2);
        int panelHeight = Math.max(210, height - PANEL_TOP - PANEL_BOTTOM - 26);

        // Subtle darkened world backdrop and compact top-aligned module panels.
        g.fill(0, 0, width, height, 0x72050A14);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = startX + c * (colWidth + GAP);
            int y = PANEL_TOP;
            g.fill(x - 1, y - 1, x + colWidth + 1, y + panelHeight + 1, 0xFF070B13);
            g.fill(x, y, x + colWidth, y + panelHeight, 0xE8172232);
            g.fill(x, y, x + colWidth, y + 30, 0xFF111A28);
            g.fill(x, y + 29, x + colWidth, y + 30, 0xFF33445B);
            g.text(font, "◇  " + COLUMNS[c][0], x + 8, y + 10, 0xFFE6ECF6);
            g.text(font, String.format(Locale.ROOT, "%d", COLUMNS[c].length - 1),
                    x + colWidth - 15, y + 10, 0xFF8295AF);
        }

        // Live values in the information and config columns.
        int infoX = startX + 3 * (colWidth + GAP);
        g.text(font, formatTime(NovarisData.getMiningMillis()), infoX + 10, PANEL_TOP + 39, 0xFFBDAAFF);
        g.text(font, NovarisData.getLocations().size() + " saved", infoX + 10, PANEL_TOP + 68, 0xFFBDAAFF);
        g.text(font, SuspicionMonitor.getAlerts().size() + " flags", infoX + 10, PANEL_TOP + 97, 0xFFE5BD72);

        int configX = startX + 4 * (colWidth + GAP);
        g.fill(configX + 7, PANEL_TOP + 133, configX + colWidth - 7, PANEL_TOP + 158, 0xFF202C3D);
        g.text(font, "● default", configX + 14, PANEL_TOP + 142, 0xFFBDAAFF);
        g.text(font, "Saved automatically", configX + 9, PANEL_TOP + 190, 0xFF9AA8BD);
        g.text(font, "Open: Right Shift", configX + 9, PANEL_TOP + 208, 0xFF9AA8BD);

        g.text(font, "NOVARIS  •  " + notice, startX + 2, height - 17, 0xFFBDAAFF);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private static String formatTime(long millis) {
        long seconds = millis / 1000L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d",
                seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }
}
