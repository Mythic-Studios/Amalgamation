package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AbilityRegistry {
    private static final Map<Identifier, Ability> ABILITIES = new LinkedHashMap<>();
    private static boolean frozen;

    private AbilityRegistry() {}

    public static <T extends Ability> T register(Identifier id, T ability) {
        if (frozen) throw new IllegalStateException("Ability registry is frozen, cannot register " + id);
        if (ABILITIES.putIfAbsent(id, ability) != null)
            throw new IllegalArgumentException("Duplicate ability id: " + id);
        return ability;
    }

    /** Loaders call this once every addon has had the chance to register. */
    public static void freeze() { frozen = true; }
    public static boolean isFrozen() { return frozen; }

    public static Ability get(Identifier id) { return ABILITIES.get(id); }
    public static Map<Identifier, Ability> all() { return Collections.unmodifiableMap(ABILITIES); }
}