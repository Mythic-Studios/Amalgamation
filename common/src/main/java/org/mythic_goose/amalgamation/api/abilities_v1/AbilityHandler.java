package org.mythic_goose.amalgamation.api.abilities_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.network.SyncCooldownPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.mythic_goose.amalgamation.api.networking_v1.ServerPlayNetworking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-side activation + cooldown tracking. */
public final class AbilityHandler {
    private static final Map<UUID, Map<Identifier, Long>> COOLDOWNS = new HashMap<>();

    private AbilityHandler() {}

    public static void handle(ServerPlayer player, Identifier id) {
        Ability ability = AbilityRegistry.get(id);
        if (ability == null) return;
        if (!AbilityManager.has(player, id)) return; // not unlocked / item not equipped: never trust the client
        if (!ability.canActivate(player)) return;

        long now = player.level().getGameTime();
        Map<Identifier, Long> map = COOLDOWNS.computeIfAbsent(player.getUUID(), u -> new HashMap<>());
        if (map.getOrDefault(id, 0L) > now) return;

        ability.activate(player);

        int cd = ability.properties().cooldownTicks();
        if (cd > 0) {
            map.put(id, now + cd);
            ServerPlayNetworking.send(player, new SyncCooldownPayload(id, cd));
        }
    }

    public static boolean isOnCooldown(ServerPlayer player, Identifier id) {
        Map<Identifier, Long> map = COOLDOWNS.get(player.getUUID());
        return map != null && map.getOrDefault(id, 0L) > player.level().getGameTime();
    }

    /** Loaders call this when a player disconnects. */
    public static void clear(UUID player) {
        COOLDOWNS.remove(player);
        AbilityManager.clear(player);
    }
}