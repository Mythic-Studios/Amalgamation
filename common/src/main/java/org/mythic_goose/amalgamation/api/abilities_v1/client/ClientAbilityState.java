package org.mythic_goose.amalgamation.api.abilities_v1.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Client-side mirror of server state, used only for rendering and input. */
public final class ClientAbilityState {
    private static final Map<Identifier, long[]> COOLDOWNS = new HashMap<>(); // {endTick, totalTicks}
    private static Set<Identifier> available = new HashSet<>();
    private static boolean screenOpen;
    private static boolean chatOpen;

    private ClientAbilityState() {}

    /** Abilities the player currently has (synced from the server). */
    public static void setAvailable(Collection<Identifier> ids) { available = new HashSet<>(ids); }
    public static boolean isAvailable(Identifier id) { return available.contains(id); }

    /** Loaders call this when the current screen changes (26.x no longer exposes Minecraft#screen as a field). */
    public static void setScreen(boolean open, boolean isChat) {
        screenOpen = open;
        chatOpen = open && isChat;
    }

    public static boolean isScreenOpen() { return screenOpen; }
    public static boolean isChatOpen() { return chatOpen; }

    public static void setCooldown(Identifier id, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        COOLDOWNS.put(id, new long[]{mc.level.getGameTime() + ticks, ticks});
    }

    /** 0.0 = ready, 1.0 = just started cooling down. */
    public static float cooldownProgress(Identifier id) {
        Minecraft mc = Minecraft.getInstance();
        long[] c = COOLDOWNS.get(id);
        if (c == null || mc.level == null || c[1] <= 0) return 0f;
        long remaining = c[0] - mc.level.getGameTime();
        if (remaining <= 0) { COOLDOWNS.remove(id); return 0f; }
        return Math.min(1f, remaining / (float) c[1]);
    }

    public static void clear() {
        COOLDOWNS.clear();
        available = new HashSet<>();
        setScreen(false, false);
    }
}