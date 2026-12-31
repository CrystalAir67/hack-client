package com.novaris.donut;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DashboardScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 350;
    private static final String[] TABS = {
            "Overview", "Auto Miner", "Base Finder", "Home Manager", "Discord", "Settings"
    };

    private int selectedTab = 0;

    public DashboardScreen() {
        super(Component.literal("Novaris Donut Client"));
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), button -> selectedTab = tab)
                    .bounds(left + 10, top + 61 + i * 39, 130, 25)
                    .build());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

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

        int contentLeft = left + 174;
        int contentTop = top + 78;
        graphics.text(font, TABS[selectedTab], contentLeft, contentTop, 0xFFFFFFFF);

        if (selectedTab == 0) {
            drawInfo(graphics, contentLeft, contentTop + 34, "Client", "Loaded");
            drawInfo(graphics, contentLeft, contentTop + 70, "Minecraft", "26.2 target");
            drawInfo(graphics, contentLeft, contentTop + 106, "GUI key", "Right Shift");
            graphics.text(font, "Choose a section from the left to view its controls.",
                    contentLeft, contentTop + 160, 0xFF9AA7B8);
        } else {
            String description = switch (selectedTab) {
                case 1 -> "Mining controls will be added here.";
                case 2 -> "Record observations from areas you can access.";
                case 3 -> "Your saved home coordinates will appear here.";
                case 4 -> "Configure webhook notifications here.";
                case 5 -> "Client appearance and keybind options will appear here.";
                default -> "";
            };
            graphics.text(font, description, contentLeft, contentTop + 38, 0xFFB1BDCC);
            graphics.text(font, "STATUS: NOT CONFIGURED", contentLeft, contentTop + 78, 0xFFDBB66B);
        }

        graphics.text(font, "NOVARIS  /  CLIENT DASHBOARD", left + 18, bottom - 22, 0xFF647286);
    }

    private void drawInfo(GuiGraphicsExtractor graphics, int x, int y, String label, String value) {
        graphics.fill(x, y - 7, x + 330, y + 23, 0xFF1B2430);
        graphics.text(font, label, x + 10, y + 3, 0xFF9AA7B8);
        graphics.text(font, value, x + 220, y + 3, 0xFF7FC6A4);
    }
}
