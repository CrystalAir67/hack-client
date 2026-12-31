package com.novaris.donut;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class DashboardScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 350;
    private static final String[] TABS = {
            "Overview", "Mining Tracker", "Base Notes", "Home Manager", "Detection", "Discord", "Settings"
    };

    private int selectedTab = 0;
    private String notice = "Ready";

    public DashboardScreen() {
        super(Component.literal("Novaris Donut Client"));
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), button -> {
                selectedTab = tab;
                notice = "Opened " + TABS[tab];
                rebuildWidgets();
            }).bounds(left + 10, top + 61 + i * 39, 130, 25).build());
        }

        int x = left + 174;
        int y = top + 245;
        if (selectedTab == 1) {
            addRenderableWidget(Button.builder(Component.literal(
                    NovarisData.isMiningTrackerEnabled() ? "Stop tracking" : "Start tracking"),
                    button -> {
                        NovarisData.setMiningTrackerEnabled(!NovarisData.isMiningTrackerEnabled());
                        notice = NovarisData.isMiningTrackerEnabled() ? "Mining tracker enabled" : "Mining tracker paused";
                        rebuildWidgets();
                    }).bounds(x, y, 150, 27).build());
            addRenderableWidget(Button.builder(Component.literal("Reset timer"), button -> {
                NovarisData.resetMiningMillis();
                notice = "Mining timer reset";
                rebuildWidgets();
            }).bounds(x + 160, y, 120, 27).build());
        } else if (selectedTab == 2 || selectedTab == 3) {
            addRenderableWidget(Button.builder(Component.literal("Save current location"), button -> {
                boolean saved = NovarisData.saveCurrentLocation(Minecraft.getInstance());
                notice = saved ? "Location saved locally" : "No player, or location already saved";
                rebuildWidgets();
            }).bounds(x, y, 170, 27).build());
            addRenderableWidget(Button.builder(Component.literal("Remove latest"), button -> {
                NovarisData.removeLastLocation();
                notice = "Latest saved location removed";
                rebuildWidgets();
            }).bounds(x + 180, y, 130, 27).build());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        graphics.fill(left, top, right, bottom, 0xF011151D);
        graphics.fill(left, top, right, top + 48, 0xFF191F2A);
        graphics.fill(left, top + 48, left + 150, bottom, 0xFF151B24);
        graphics.fill(left, top + 47, right, top + 49, 0xFF303B4B);
        graphics.fill(left + 149, top + 48, left + 151, bottom, 0xFF303B4B);

        graphics.text(font, "NOVARIS", left + 18, top + 12, 0xFFFFFFFF);
        graphics.text(font, "DONUT CLIENT", left + 88, top + 15, 0xFF8D9AAF);
        graphics.text(font, "RIGHT SHIFT  -  CLOSE WITH ESC", right - 205, top + 18, 0xFF8290A4);

        int x = left + 174;
        int y = top + 78;
        graphics.text(font, TABS[selectedTab], x, y, 0xFFFFFFFF);

        if (selectedTab == 0) {
            drawInfo(graphics, x, y + 34, "Client", "Loaded");
            drawInfo(graphics, x, y + 70, "Minecraft", "26.2 target");
            drawInfo(graphics, x, y + 106, "Dashboard key", "Right Shift");
            graphics.text(font, "Local utilities are saved on this computer.", x, y + 160, 0xFF9AA7B8);
        } else if (selectedTab == 1) {
            graphics.text(font, "Tracks time while you hold the normal attack key.", x, y + 38, 0xFFB1BDCC);
            graphics.text(font, "It does not mine or automate gameplay.", x, y + 57, 0xFFB1BDCC);
            graphics.text(font, "Status: " + (NovarisData.isMiningTrackerEnabled() ? "RUNNING" : "PAUSED"),
                    x, y + 95, NovarisData.isMiningTrackerEnabled() ? 0xFF7FC6A4 : 0xFFDBB66B);
            graphics.text(font, "Tracked time: " + formatTime(NovarisData.getMiningMillis()), x, y + 120, 0xFFFFFFFF);
        } else if (selectedTab == 2 || selectedTab == 3) {
            graphics.text(font, selectedTab == 2
                    ? "Record locations you can access and inspect."
                    : "Save coordinates as local home bookmarks.", x, y + 38, 0xFFB1BDCC);
            List<String> locations = NovarisData.getLocations();
            if (locations.isEmpty()) {
                graphics.text(font, "No saved locations yet.", x, y + 78, 0xFF9AA7B8);
            } else {
                int shown = Math.min(locations.size(), 6);
                for (int i = 0; i < shown; i++) {
                    graphics.fill(x, y + 68 + i * 24, x + 330, y + 89 + i * 24, 0xFF1B2430);
                    graphics.text(font, (i + 1) + ". " + locations.get(locations.size() - shown + i),
                            x + 8, y + 75 + i * 24, 0xFFDCE4EF);
                }
            }
        } else if (selectedTab == 4) {
            graphics.text(font, "Nearby player movement monitor (48-block radius).", x, y + 38, 0xFFB1BDCC);
            graphics.text(font, "Flags repeated movement spikes; this is not proof of cheating.", x, y + 58, 0xFF9AA7B8);
            List<SuspicionMonitor.Alert> alerts = SuspicionMonitor.getAlerts();
            if (alerts.isEmpty()) {
                graphics.text(font, "No unusual movement patterns currently flagged.", x, y + 98, 0xFF7FC6A4);
            } else {
                int shown = Math.min(alerts.size(), 5);
                for (int i = 0; i < shown; i++) {
                    SuspicionMonitor.Alert alert = alerts.get(i);
                    int color = alert.score() >= 90 ? 0xFFFF7777 : 0xFFE8C36A;
                    graphics.fill(x, y + 88 + i * 43, x + 340, y + 126 + i * 43, 0xFF1B2430);
                    graphics.text(font, alert.name() + "  /  " + alert.score() + "% indicator",
                            x + 8, y + 94 + i * 43, color);
                    graphics.text(font, alert.reason(), x + 8, y + 109 + i * 43, 0xFFB1BDCC);
                }
            }
        } else if (selectedTab == 5) {
            graphics.text(font, "Discord webhook notifications are not connected yet.", x, y + 38, 0xFFB1BDCC);
            graphics.text(font, "Next step: add a private webhook URL in local settings.", x, y + 60, 0xFF9AA7B8);
            graphics.text(font, "Never share your webhook URL or commit it to GitHub.", x, y + 95, 0xFFDBB66B);
        } else {
            graphics.text(font, "Dashboard key: Right Shift", x, y + 38, 0xFFB1BDCC);
            graphics.text(font, "Local data file: config/novaris-donut-client.properties", x, y + 60, 0xFF9AA7B8);
        }

        graphics.text(font, notice, x, bottom - 44, 0xFF7FC6A4);
        graphics.text(font, "NOVARIS  /  CLIENT DASHBOARD", left + 18, bottom - 22, 0xFF647286);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private static String formatTime(long millis) {
        long seconds = millis / 1000L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }

    private void drawInfo(GuiGraphicsExtractor graphics, int x, int y, String label, String value) {
        graphics.fill(x, y - 7, x + 330, y + 23, 0xFF1B2430);
        graphics.text(font, label, x + 10, y + 3, 0xFF9AA7B8);
        graphics.text(font, value, x + 220, y + 3, 0xFF7FC6A4);
    }
}
