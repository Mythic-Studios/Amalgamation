package org.mythic_goose.amalgamation.api.abilities_v1;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import org.mythic_goose.amalgamation.AmalgamationConstants;

import java.util.*;

/**
 * Permanently unlocked abilities (what injections grant), saved with the world.
 * Each unlock remembers which injection item granted it, so an empty injection can hand it back.
 *
 * NOTE: stored in vanilla SavedData so it works on both loaders. If you would rather use your
 * attachment_v1 system, only this class needs replacing.
 */
public final class PlayerAbilities extends SavedData {
    /** @param source the injection item that granted it, or empty if granted by code (e.g. a command). */
    public record Unlock(Identifier ability, Optional<Identifier> source) {
        public static final Codec<Unlock> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("ability").forGetter(Unlock::ability),
                Identifier.CODEC.optionalFieldOf("source").forGetter(Unlock::source)
        ).apply(i, Unlock::new));
    }

    private static final Codec<PlayerAbilities> CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Unlock.CODEC.listOf()).xmap(
                    map -> {
                        PlayerAbilities d = new PlayerAbilities();
                        AmalgamationConstants.LOG.info("Loaded saved abilities for {} player(s)", map.size());
                        map.forEach((uuid, list) -> {
                            Map<Identifier, Unlock> m = new LinkedHashMap<>();
                            list.forEach(u -> m.put(u.ability(), u));
                            d.unlocked.put(uuid, m);
                        });
                        return d;
                    },
                    d -> {
                        Map<UUID, List<Unlock>> out = new HashMap<>();
                        d.unlocked.forEach((uuid, m) -> out.put(uuid, List.copyOf(m.values())));
                        return out;
                    });

    private static final SavedDataType<PlayerAbilities> TYPE =
            new SavedDataType<>(AbilityApi.id("player_abilities"), () -> {
                AmalgamationConstants.LOG.info("No saved abilities found, starting fresh");
                return new PlayerAbilities();
            }, CODEC, null);

    private final Map<UUID, Map<Identifier, Unlock>> unlocked = new HashMap<>();

    private static PlayerAbilities data(ServerPlayer player) {
        return player.level().getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public static Set<Identifier> unlocked(ServerPlayer player) {
        Map<Identifier, Unlock> m = data(player).unlocked.get(player.getUUID());
        return m == null ? Set.of() : Collections.unmodifiableSet(m.keySet());
    }

    public static boolean has(ServerPlayer player, Identifier id) {
        return unlocked(player).contains(id);
    }

    /** Unlock granted by code (commands, quests). Not returned by an empty injection. */
    public static boolean unlock(ServerPlayer player, Identifier id) {
        return unlock(player, id, null);
    }

    /** @param source the injection item granting it (so it can be extracted again), or null. */
    public static boolean unlock(ServerPlayer player, Identifier id, Identifier source) {
        if (AbilityRegistry.get(id) == null) return false;
        PlayerAbilities d = data(player);
        Map<Identifier, Unlock> m = d.unlocked.computeIfAbsent(player.getUUID(), u -> new LinkedHashMap<>());
        if (m.containsKey(id)) return false;
        m.put(id, new Unlock(id, Optional.ofNullable(source)));
        d.setDirty();
        AmalgamationConstants.LOG.info("Unlocked {} for {} ({} total, will be saved with the world)", id, player.getUUID(), m.size());
        AbilityManager.refresh(player);
        return true;
    }

    /** @return true if it was unlocked and is now removed */
    public static boolean lock(ServerPlayer player, Identifier id) {
        PlayerAbilities d = data(player);
        Map<Identifier, Unlock> m = d.unlocked.get(player.getUUID());
        boolean removed = m != null && m.remove(id) != null;
        if (removed) {
            d.setDirty();
            AbilityManager.refresh(player);
        }
        return removed;
    }

    /** Removes every permanent unlock and returns what was removed (empty if none). */
    public static List<Unlock> clearAll(ServerPlayer player) {
        PlayerAbilities d = data(player);
        Map<Identifier, Unlock> m = d.unlocked.remove(player.getUUID());
        if (m == null || m.isEmpty()) return List.of();
        d.setDirty();
        AbilityManager.refresh(player);
        return List.copyOf(m.values());
    }
}