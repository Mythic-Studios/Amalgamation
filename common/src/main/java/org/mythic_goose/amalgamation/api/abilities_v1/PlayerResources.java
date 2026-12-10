package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side current amounts of every {@link AbilityResource} for each player.
 * <p>
 * Players start full. Values are kept in memory only (they reset on server restart);
 * hook {@link #get}/{@link #set} into your existing save data if you want them persisted.
 * <p>
 * Wiring (see the integration notes):
 * <ul>
 *   <li>call {@link #tick} once per server tick per player,</li>
 *   <li>call {@link #syncAll} when a player joins,</li>
 *   <li>call {@link #reset} when the server stops,</li>
 *   <li>call {@link #setSyncer} once to send values to the client.</li>
 * </ul>
 */
public final class PlayerResources {

    /** Sends one resource value to one client. Implement with your networking layer. */
    @FunctionalInterface
    public interface Syncer {
        void send(ServerPlayer player, AbilityResource resource, float current, float max);
    }

    private static Syncer syncer = (player, resource, current, max) -> {};

    private static final Map<UUID, Map<AbilityResource, Float>> VALUES = new HashMap<>();
    private static final Map<UUID, Map<AbilityResource, Float>> LAST_SENT = new HashMap<>();

    private PlayerResources() {}

    public static void setSyncer(Syncer s) { syncer = s == null ? (p, r, c, m) -> {} : s; }

    /** Maximum for this player. Currently the resource default; change here for per-player upgrades. */
    public static float max(ServerPlayer player, AbilityResource resource) {
        return resource.defaultMax();
    }

    public static float get(ServerPlayer player, AbilityResource resource) {
        Map<AbilityResource, Float> m = VALUES.get(player.getUUID());
        Float v = m == null ? null : m.get(resource);
        return v == null ? max(player, resource) : v;
    }

    /** Sets the amount (clamped to 0..max) and syncs immediately. */
    public static void set(ServerPlayer player, AbilityResource resource, float value) {
        store(player, resource, Mth.clamp(value, 0f, max(player, resource)));
        sync(player, resource);
    }

    public static void add(ServerPlayer player, AbilityResource resource, float delta) {
        set(player, resource, get(player, resource) + delta);
    }

    public static boolean canAfford(ServerPlayer player, List<AbilityCost> costs) {
        for (AbilityCost c : costs) {
            if (get(player, c.resource()) < c.amount()) return false;
        }
        return true;
    }

    /**
     * Deducts every cost, or nothing at all.
     * @return true if the player could afford it (and was charged)
     */
    public static boolean tryConsume(ServerPlayer player, List<AbilityCost> costs) {
        if (!canAfford(player, costs)) return false;
        for (AbilityCost c : costs) {
            if (c.amount() > 0f) set(player, c.resource(), get(player, c.resource()) - c.amount());
        }
        return true;
    }

    /** Passive regeneration. Call once per server tick for each player. */
    public static void tick(ServerPlayer player) {
        for (AbilityResource r : AbilityResource.all()) {
            if (r.regenPerTick() <= 0f) continue;
            float cur = get(player, r);
            float max = max(player, r);
            if (cur >= max) continue;

            float next = Math.min(max, cur + r.regenPerTick());
            store(player, r, next);

            // Only sync when it changed by a whole unit (or just filled) to avoid a packet every tick.
            Float last = LAST_SENT.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).get(r);
            if (last == null || next >= max || Math.abs(next - last) >= 1f) sync(player, r);
        }
    }

    /** Sends every registered resource to the player (use on join). */
    public static void syncAll(ServerPlayer player) {
        for (AbilityResource r : AbilityResource.all()) sync(player, r);
    }

    public static void sync(ServerPlayer player, AbilityResource resource) {
        float cur = get(player, resource);
        LAST_SENT.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).put(resource, cur);
        syncer.send(player, resource, cur, max(player, resource));
    }

    /** Forget one player (optional, on disconnect; they will start full again next time). */
    public static void forget(ServerPlayer player) {
        VALUES.remove(player.getUUID());
        LAST_SENT.remove(player.getUUID());
    }

    /** Clear everything. Call when the server stops so singleplayer worlds don't leak into each other. */
    public static void reset() {
        VALUES.clear();
        LAST_SENT.clear();
    }

    private static void store(ServerPlayer player, AbilityResource resource, float value) {
        VALUES.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).put(resource, value);
    }
}