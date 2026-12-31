package com.novaris.donut;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class DashboardScreen extends Screen {
    private static final int PANEL_WIDTH = 540;
    private static final int PANEL_HEIGHT = 330;
    private static final String[] TABS = {
            "Dashboard", "Mining", "Waypoints", "Player Watch", "Discord", "Settings"
    };
    private static final String[] ICONS = {"OV", "MN", "WP", "PW", "DC", "ST"};

    private int selectedTab;
    private String notice = "Ready";

    public DashboardScreen() {
        super(Component.literal("Novaris | DonutSMP"));
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addRenderableWidget(Button.builder(Component.literal(ICONS[i] + "   " + TABS[i]), button -> {
                selectedTab = tab;
                notice = "Opened " + TABS[tab];
                rebuildWidgets();
            }).bounds(left + 10, top + 78 + i * 34, 140, 26).build());
        }

        int x = left + 165;
        int y = top + PANEL_HEIGHT - 48;
        if (selectedTab == 1) {
            addRenderableWidget(Button.builder(Component.literal(
                    NovarisData.isMiningTrackerEnabled() ? "Pause tracker" : "Start tracker"), button -> {
                NovarisData.setMiningTrackerEnabled(!NovarisData.isMiningTrackerEnabled());
                notice = NovarisData.isMiningTrackerEnabled() ? "Mining tracker started" : "Mining tracker paused";
                rebuildWidgets();
            }).bounds(x, y, 125, 26).build());
            addRenderableableReset(x + 142, y);
        } else if (selectedTab == 2) {
            addRenderableWidget(Button.builder(Component.literal("Save current position"), button -> {
                boolean saved = NovarisData.saveCurrentLocation(Minecraft.getInstance());
                notice = saved ? "Waypoint saved on this device" : "No player, or waypoint already exists";
                rebuildWidgets();
            }).bounds(x, y, 170, 28).build());
            addRenderableWidget(Button.builder(Component.literal("Remove latest"), button -> {
                NovarisData.removeLastLocation();
                notice = "Latest waypoint removed";
                rebuildWidgets();
            }).bounds(x + 180, y, 125, 26).build());
        } else if (selectedTab == 3) {
            addRenderableWidget(Button.builder(Component.literal(
                    SuspicionMonitor.isEnabled() ? "Disable Player Watch" : "Enable Player Watch"), button -> {
                SuspicionMonitor.setEnabled(!SuspicionMonitor.isEnabled());
                notice = SuspicionMonitor.isEnabled() ? "Player Watch enabled" : "Player Watch disabled";
                rebuildWidgets();
            }).bounds(x, y, 170, 26).build());
        }
    }

    private void addRenderableableReset(int x, int y) {
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
            NovarisData.resetMiningMillis();
            notice = "Mining session timer reset";
            rebuildWidgets();
        }).bounds(x, y, 90, 28).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int l = (width - PANEL_WIDTH) / 2;
        int t = (height - PANEL_HEIGHT) / 2;
        int r = l + PANEL_WIDTH;
        int b = t + PANEL_HEIGHT;

        g.fill(l - 1, t - 1, r + 1, b + 1, 0xFF080B12);
        g.fill(l, t, r, b, 0xF0121722);
        g.fill(l, t, r, t + 66, 0xFF171E2B);
        g.fill(l, t + 66, l + 155, b, 0xFF101621);
        g.fill(l + 154, t + 66, l + 156, b, 0xFF283244);
        g.fill(l, t + 65, r, t + 67, 0xFF283244);
        g.fill(l + 12, t + 12, l + 40, t + 40, 0xFF7655D9);
        g.text(font, "N", l + 22, t + 21, 0xFFFFFFFF);
        g.text(font, "NOVARIS", l + 50, t + 12, 0xFFFFFFFF);
        g.text(font, "DONUTSMP CLIENT", l + 50, t + 28, 0xFF9AA8BD);
        g.fill(r - 140, t + 15, r - 12, t + 37, 0xFF242D3B);
        g.text(font, "●  DSMP TOOLKIT", r - 130, t + 22, 0xFFBBA8FF);
        g.text(font, "MODULES", l + 12, t + 68, 0xFF65738A);
        g.text(font, "NOVARIS  /  BUILD 01", l + 12, b - 16, 0xFF65738A);

        int x = l + 178;
        int y = t + 78;
        g.text(font, TABS[selectedTab].toUpperCase(Locale.ROOT), x, y, 0xFFFFFFFF);
        g.text(font, subtitle(), x, y + 18, 0xFF91A0B5);

        if (selectedTab == 0) {
            card(g, x, y + 49, 170, 68, "MINING TRACKER",
                    NovarisData.isMiningTrackerEnabled() ? "ACTIVE" : "PAUSED",
                    NovarisData.isMiningTrackerEnabled() ? 0xFF8DDBB4 : 0xFFE5BD72);
            card(g, x + 180, y + 49, 205, 76, "TRACKED TIME",
                    formatTime(NovarisData.getMiningMillis()), 0xFFBDAAFF);
            card(g, x, y + 138, 205, 76, "SAVED WAYPOINTS",
                    String.valueOf(NovarisData.getLocations().size()), 0xFFBDAAFF);
            card(g, x + 180, y + 138, 170, 76, "PLAYER WATCH",
                    (SuspicionMonitor.isEnabled() ? SuspicionMonitor.getAlerts().size() + " active flags" : "DISABLED"), 0xFFE5BD72);
            g.text(font, "Client-side tools for your DonutSMP sessions.", x, y + 220, 0xFF9AA8BD);
            g.text(font, "No server permissions or hidden data are required.", x, y + 236, 0xFF738198);
        } else if (selectedTab == 1) {
            card(g, x, y + 49, 350, 72, "MINING SESSION",
                    formatTime(NovarisData.getMiningMillis()), 0xFFBDAAFF);
            g.text(font, "Tracks time while your normal attack key is held.", x, y + 151, 0xFFB5C0D0);
            g.text(font, "It does not automate mining or interact with server mechanics.", x, y + 171, 0xFF8290A5);
        } else if (selectedTab == 2) {
            g.text(font, "Saved coordinates from places you have visited.", x, y + 48, 0xFFB5C0D0);
            List<String> locations = NovarisData.getLocations();
            if (locations.isEmpty()) {
                g.text(font, "No waypoints saved. Save your current position below.", x, y + 88, 0xFF8290A5);
            } else {
                int shown = Math.min(7, locations.size());
                for (int i = 0; i < shown; i++) {
                    String item = locations.get(locations.size() - shown + i);
                    g.fill(x, y + 72 + i * 27, x + 420, y + 96 + i * 27, 0xFF1B2432);
                    g.text(font, item, x + 10, y + 80 + i * 27, 0xFFE0E6F0);
                }
            }
        } else if (selectedTab == 3) {
            List<SuspicionMonitor.Alert> alerts = SuspicionMonitor.getAlerts();
            g.text(font, SuspicionMonitor.isEnabled() ? "Nearby player movement observations (48-block radius)." : "Player Watch is disabled.", x, y + 48, 0xFFB5C0D0);
            g.text(font, "Movement flags are estimates, not proof of cheating.", x, y + 68, 0xFFE5BD72);
            if (!SuspicionMonitor.isEnabled()) {
                g.text(font, "Enable it below to resume observations.", x, y + 111, 0xFF8290A5);
            } else if (alerts.isEmpty()) {
                g.text(font, "No unusual movement patterns currently flagged.", x, y + 111, 0xFF8DDBB4);
            } else {
                for (int i = 0; i < Math.min(5, alerts.size()); i++) {
                    SuspicionMonitor.Alert a = alerts.get(i);
                    g.fill(x, y + 98 + i * 43, x + 420, y + 136 + i * 43, 0xFF1B2432);
                    g.text(font, a.name() + "  /  " + a.score() + "% indicator", x + 10, y + 105 + i * 43,
                            a.score() >= 90 ? 0xFFFF8585 : 0xFFE5BD72);
                    g.text(font, a.reason(), x + 10, y + 120 + i * 43, 0xFF9AA8BD);
                }
            }
        } else if (selectedTab == 4) {
            card(g, x, y + 49, 423, 83, "DISCORD NOTIFICATIONS", "NOT CONNECTED", 0xFFE5BD72);
            g.text(font, "Webhook support is planned; no URL is stored or sent yet.", x, y + 151, 0xFFB5C0D0);
            g.text(font, "Keep webhook URLs private and out of source control.", x, y + 171, 0xFF8290A5);
        } else {
            card(g, x, y + 49, 423, 83, "DASHBOARD KEY", "RIGHT SHIFT", 0xFFBDAAFF);
            g.text(font, "Local data: config/novaris-donut-client.properties", x, y + 151, 0xFFB5C0D0);
            g.text(font, "Utilities run client-side and store data on this device.", x, y + 171, 0xFF8290A5);
        }

        g.text(font, notice, x, b - 25, 0xFF8DDBB4);
        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    private String subtitle() {
        return switch (selectedTab) {
            case 0 -> "Your DonutSMP session at a glance";
            case 1 -> "Track your mining time";
            case 2 -> "Keep coordinates for your routes and builds";
            case 3 -> "Review nearby movement indicators";
            case 4 -> "External notifications";
            default -> "Client preferences and local data";
        };
    }

    private void card(GuiGraphicsExtractor g, int x, int y, int w, int h,
                      String heading, String value, int valueColor) {
        g.fill(x, y, x + w, y + h, 0xFF1B2432);
        g.fill(x, y, x + 3, y + h, 0xFF7655D9);
        g.text(font, heading, x + 13, y + 13, 0xFF8290A5);
        g.text(font, value, x + 13, y + 39, valueColor);
    }

    private static String formatTime(long millis) {
        long seconds = millis / 1000L;
        return String.format(Locale.ROOT, "%02d:%02d:%02d",
                seconds / 3600, (seconds / 60) % 60, seconds % 60);
    }
}
