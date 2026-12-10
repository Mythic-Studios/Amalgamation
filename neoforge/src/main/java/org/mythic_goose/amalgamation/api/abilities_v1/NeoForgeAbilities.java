package org.mythic_goose.amalgamation.api.abilities_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityHandler;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityRegistry;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Call {@link #init(IEventBus)} from your @Mod constructor, after AmalgamationCore.init(). */
public final class NeoForgeAbilities {
    private static boolean initialised;

    private NeoForgeAbilities() {}

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) ->
                AbilityHandler.clear(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) AbilityManager.refresh(sp);
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) AbilityManager.tick(sp);
        });
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(NeoForgeAbilities::initAbilities));
    }

    /**
     * Fires RegisterAbilitiesEvent to every mod, then freezes the registry.
     * Idempotent.
     * Must NOT run in the mod constructor, because other mods haven't attached their listeners yet.
     */
    public static synchronized void initAbilities() {
        if (initialised) return;
        initialised = true;
        ModLoader.postEventWrapContainerInModOrder(new RegisterAbilitiesEvent());
        AbilityRegistry.freeze();
    }
}