package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public abstract class Ability {
    private final AbilityProperties properties;

    protected Ability(AbilityProperties properties) {
        this.properties = properties;
    }

    public AbilityProperties properties() { return properties; }

    /** Runs on the server when the player activates the ability. */
    public abstract void activate(ServerPlayer player);

    /**
     * Server-side gate: unlocked, in the right dimension, etc.
     * Cooldown and resource costs (mana, ...) are handled by the API, so there is no need to check them here.
     */
    public boolean canActivate(ServerPlayer player) { return true; }

    /** Server side: true if the player holds enough of every resource this ability costs. Does not charge. */
    public final boolean canAfford(ServerPlayer player) {
        return PlayerResources.canAfford(player, properties.costs());
    }

    /**
     * Server side: charges every resource cost, or nothing at all.
     * @return false (and charges nothing) if the player can't afford it
     */
    public final boolean tryPay(ServerPlayer player) {
        return PlayerResources.tryConsume(player, properties.costs());
    }

    /** Whether the HUD should list this ability. Client side; override for per-player unlocks. */
    public boolean isVisibleTo(net.minecraft.world.entity.player.Player player) { return true; }

    /** Lang key: ability.<namespace>.<path> */
    public Component name(Identifier id) {
        return Component.translatable(langKey(id));
    }

    /** Lang key: ability.<namespace>.<path>.description */
    public Component description(Identifier id) {
        return Component.translatable(langKey(id) + ".description");
    }

    public static String langKey(Identifier id) {
        return "ability." + id.getNamespace() + "." + id.getPath();
    }
}