package org.mythic_goose.amalgamation.api.abilties_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import org.mythic_goose.amalgamation.api.abilities_v1.client.AbilityHud;
import org.mythic_goose.amalgamation.api.abilities_v1.client.AbilityKeys;
import org.mythic_goose.amalgamation.api.abilities_v1.client.ClientAbilityState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.ChatScreen;

/** Call {@link #init()} from your ClientModInitializer. Registers the five ability slot keybinds. */
public final class FabricAbilitiesClient {
    private FabricAbilitiesClient() {}

    public static void init() {
        AbilityKeys.createAll(KeyMappingHelper::registerKeyMapping);
        ClientTickEvents.END_CLIENT_TICK.register(AbilityKeys::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientAbilityState.clear());

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                AbilityApi.id("ability_hud"), AbilityHud::render);

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            ClientAbilityState.setScreen(true, screen instanceof ChatScreen);
            ScreenEvents.remove(screen).register(s -> ClientAbilityState.setScreen(false, false));
            if (screen instanceof ChatScreen) {
                ScreenMouseEvents.allowMouseScroll(screen).register(
                        (s, mx, my, horizontal, vertical) -> !AbilityHud.onScroll(vertical));
            }
        });
    }
}