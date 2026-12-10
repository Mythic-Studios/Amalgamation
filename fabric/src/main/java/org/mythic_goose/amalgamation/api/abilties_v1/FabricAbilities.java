package org.mythic_goose.amalgamation.api.abilties_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityHandler;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityInitializer;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityRegistry;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Call {@link #init()} from your ModInitializer, after AmalgamationCore.init(). */
public final class FabricAbilities {
    private FabricAbilities() {}

    public static void init() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                AbilityHandler.clear(handler.getPlayer().getUUID()));

        // Always send the player's abilities on join (a stale cache must never hide them).
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                AbilityManager.refresh(handler.getPlayer()));

        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerList().getPlayers().forEach(AbilityManager::tick));

        // Addons declare an "abilityapi" entrypoint implementing AbilityInitializer.
        for (AbilityInitializer init : FabricLoader.getInstance()
                .getEntrypoints("abilityapi", AbilityInitializer.class)) {
            init.registerAbilities();
        }
        AbilityRegistry.freeze();
    }
}