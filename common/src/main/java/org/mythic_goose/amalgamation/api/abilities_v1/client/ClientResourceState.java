package org.mythic_goose.amalgamation.api.abilities_v1.client;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityCost;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityResource;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client-side copy of the local player's resource amounts, filled by the sync packet
 * (call {@link #set} from the packet handler). Used by the HUD only; the server stays authoritative.
 */
public final class ClientResourceState {
    private record Value(float current, float max) {}

    private static final Map<AbilityResource, Value> VALUES = new HashMap<>();

    private ClientResourceState() {}

    /** Called from the client packet handler. Unknown resource ids are ignored. */
    public static void set(Identifier resourceId, float current, float max) {
        AbilityResource r = AbilityResource.get(resourceId);
        if (r != null) VALUES.put(r, new Value(current, max));
    }

    public static float current(AbilityResource r) {
        Value v = VALUES.get(r);
        return v == null ? r.defaultMax() : v.current();
    }

    public static float max(AbilityResource r) {
        Value v = VALUES.get(r);
        return v == null ? r.defaultMax() : v.max();
    }

    public static boolean canAfford(List<AbilityCost> costs) {
        for (AbilityCost c : costs) {
            if (current(c.resource()) < c.amount()) return false;
        }
        return true;
    }

    /** Call on disconnect. */
    public static void clear() { VALUES.clear(); }
}