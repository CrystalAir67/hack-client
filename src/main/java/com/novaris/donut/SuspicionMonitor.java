package com.novaris.donut;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SuspicionMonitor {
    public record Alert(String name, int score, String reason, double distance) {}

    private static final Map<UUID, Sample> SAMPLES = new HashMap<>();
    private static final List<Alert> ALERTS = new ArrayList<>();
    private static int tick;
    private static int lastOverlayTick = -1000;

    private SuspicionMonitor() {}

    public static synchronized void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            SAMPLES.clear();
            ALERTS.clear();
            return;
        }
        tick++;
        if (tick % 5 != 0) return;

        List<Alert> next = new ArrayList<>();
        for (Player other : client.level.players()) {
            if (other == client.player || other.isRemoved()) continue;
            double distance = other.distanceTo(client.player);
            if (distance > 48.0) continue;

            Sample previous = SAMPLES.get(other.getUUID());
            double horizontal = 0.0;
            double vertical = 0.0;
            int spikes = 0;
            if (previous != null) {
                horizontal = Math.hypot(other.getX() - previous.x, other.getZ() - previous.z);
                vertical = Math.abs(other.getY() - previous.y);
                spikes = previous.spikes;
                if (horizontal > 1.35 || vertical > 1.65) spikes++;
                else spikes = Math.max(0, spikes - 1);
            }

            SAMPLES.put(other.getUUID(), new Sample(other.getX(), other.getY(), other.getZ(), spikes));
            int score = Math.min(100, spikes * 30);
            if (score >= 60) {
                String reason = horizontal > 1.35
                        ? "Repeated unusually large horizontal movement"
                        : "Repeated unusually large vertical movement";
                next.add(new Alert(other.getName().getString(), score, reason, distance));
            }
        }

        SAMPLES.keySet().removeIf(id -> client.level.players().stream()
                .noneMatch(player -> player.getUUID().equals(id)));
        next.sort(Comparator.comparingInt(Alert::score).reversed());
        ALERTS.clear();
        ALERTS.addAll(next);

        if (!ALERTS.isEmpty() && tick - lastOverlayTick >= 40) {
            Alert alert = ALERTS.get(0);
            client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Novaris Watch: unusual movement observed near " + alert.name()
                            + " (" + alert.score() + "% indicator)"), false);
            lastOverlayTick = tick;
        }
    }

    public static synchronized List<Alert> getAlerts() {
        return List.copyOf(ALERTS);
    }

    private record Sample(double x, double y, double z, int spikes) {}
}
