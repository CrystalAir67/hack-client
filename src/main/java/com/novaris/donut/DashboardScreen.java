package com.novaris.donut;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class DashboardScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 350;
    private static final String[] TABS = {
            "Overview", "Auto Miner", "Base Finder", "Home Manager", "Discord", "Settings"
    };

    private int selectedTab = 0;

    public DashboardScreen() {
        super(Text.literal("Novaris Donut Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        context.fill(left, top, right, bottom, 0xF011151D);
        context.fill(left, top, right, top + 48, 0xFF191F2A);
        context.fill(left, top + 48, left + 150, bottom, 0xFF151B24);
        context.fill(left, top + 47, right, top + 49, 0xFF303B4B);
        context.fill(left + 149, top + 48, left + 151, bottom, 0xFF303B4B);

        context.drawTextWithShadow(this.textRenderer, "NOVARIS", left + 18, top + 12, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "DONUT CLIENT", left + 88, top + 15, 0xFF8D9AAF);
        context.drawTextWithShadow(this.textRenderer, "RIGHT SHIFT  •  CLOSE WITH ESC", right - 190, top + 18, 0xFF8290A4);

        for (int i = 0; i < TABS.length; i++) {
            int tabTop = top + 65 + i * 39;
            boolean selected = i == selectedTab;
            int color = selected ? 0xFF29384A : 0x00151B24;
            context.fill(left + 10, tabTop - 5, left + 140, tabTop + 24, color);
            if (selected) {
                context.fill(left + 10, tabTop - 5, left + 13, tabTop + 24, 0xFF65A9FF);
            }
            context.drawTextWithShadow(this.textRenderer, TABS[i], left + 23, tabTop + 4,
                    selected ? 0xFFFFFFFF : 0xFF9AA7B8);
        }

        int contentLeft = left + 174;
        int contentTop = top + 78;
        context.drawTextWithShadow(this.textRenderer, TABS[selectedTab], contentLeft, contentTop, 0xFFFFFFFF);

        if (selectedTab == 0) {
            drawInfo(context, contentLeft, contentTop + 34, "Client", "Loaded");
            drawInfo(context, contentLeft, contentTop + 70, "Minecraft", "26.2 target");
            drawInfo(context, contentLeft, contentTop + 106, "GUI key", "Right Shift");
            context.drawTextWithShadow(this.textRenderer,
                    "Choose a section from the left to view its controls.",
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
            context.drawTextWithShadow(this.textRenderer, description,
                    contentLeft, contentTop + 38, 0xFFB1BDCC);
            context.drawTextWithShadow(this.textRenderer, "STATUS: NOT CONFIGURED",
                    contentLeft, contentTop + 78, 0xFFDBB66B);
        }

        context.drawTextWithShadow(this.textRenderer, "NOVARIS  /  CLIENT DASHBOARD",
                left + 18, bottom - 22, 0xFF647286);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawInfo(DrawContext context, int x, int y, String label, String value) {
        context.fill(x, y - 7, x + 330, y + 23, 0xFF1B2430);
        context.drawTextWithShadow(this.textRenderer, label, x + 10, y + 3, 0xFF9AA7B8);
        context.drawTextWithShadow(this.textRenderer, value, x + 220, y + 3, 0xFF7FC6A4);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            for (int i = 0; i < TABS.length; i++) {
                int tabTop = top + 60 + i * 39;
                if (mouseX >= left + 10 && mouseX <= left + 140
                        && mouseY >= tabTop && mouseY <= tabTop + 29) {
                    selectedTab = i;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
