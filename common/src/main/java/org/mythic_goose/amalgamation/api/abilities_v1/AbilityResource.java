package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A spendable currency for abilities (Mana, Stamina, Rage, ...).
 * Register your own with {@link #register}; {@link #MANA} is built in.
 * <p>
 * Display name lang key: {@code ability_resource.<namespace>.<path>}
 * (e.g. {@code "ability_resource.amalgamation.mana": "Mana"}).
 */
public final class AbilityResource {
    private static final Map<Identifier, AbilityResource> REGISTRY = new LinkedHashMap<>();

    /** Built-in mana: 100 max, regenerates 1 per second. */
    public static final AbilityResource MANA = register(AbilityApi.id("mana"), 100f, 0.05f, 0x3A7BFF);

    private final Identifier id;
    private final float defaultMax;
    private final float regenPerTick;
    private final int color;

    private AbilityResource(Identifier id, float defaultMax, float regenPerTick, int color) {
        this.id = id;
        this.defaultMax = defaultMax;
        this.regenPerTick = regenPerTick;
        this.color = color & 0xFFFFFF;
    }

    /**
     * @param defaultMax   maximum amount a player can hold
     * @param regenPerTick passive regeneration per game tick (20 ticks = 1 second); 0 for none
     * @param rgb          0xRRGGBB colour of the HUD bar
     */
    public static AbilityResource register(Identifier id, float defaultMax, float regenPerTick, int rgb) {
        if (REGISTRY.containsKey(id)) throw new IllegalStateException("Ability resource already registered: " + id);
        AbilityResource r = new AbilityResource(id, Math.max(1f, defaultMax), Math.max(0f, regenPerTick), rgb);
        REGISTRY.put(id, r);
        return r;
    }

    public static AbilityResource get(Identifier id) { return REGISTRY.get(id); }

    public static Collection<AbilityResource> all() { return Collections.unmodifiableCollection(REGISTRY.values()); }

    public Identifier id() { return id; }
    public float defaultMax() { return defaultMax; }
    public float regenPerTick() { return regenPerTick; }
    public int color() { return color; }

    public Component displayName() {
        return Component.translatable("ability_resource." + id.getNamespace() + "." + id.getPath());
    }
}