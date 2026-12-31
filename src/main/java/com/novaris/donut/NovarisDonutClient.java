package com.novaris.donut;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NovarisDonutClient implements ClientModInitializer {
    public static final String MOD_ID = "novaris_donut_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    private static KeyMapping openDashboardKey;

    @Override
    public void onInitializeClient() {
        NovarisData.load();
        openDashboardKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.novaris_donut_client.open_dashboard",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            NovarisData.tick(client);\n            SuspicionMonitor.tick(client);
            while (openDashboardKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.setScreenAndShow(new DashboardScreen());
                } else if (client.gui.screen() instanceof DashboardScreen) {
                    client.gui.setScreen(null);
                }
            }
        });

        LOGGER.info("Novaris Donut Client initialised. Press Right Shift to open the dashboard.");
    }
}
