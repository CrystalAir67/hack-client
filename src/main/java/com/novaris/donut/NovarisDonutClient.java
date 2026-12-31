package com.novaris.donut;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NovarisDonutClient implements ClientModInitializer {
    public static final String MOD_ID = "novaris_donut_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Novaris Donut Client initialised.");
    }
}
