package org.mythic_goose.amalgamation.neoforge.abilities_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import org.mythic_goose.amalgamation.api.abilities_v1.client.AbilityHud;
import org.mythic_goose.amalgamation.api.abilities_v1.client.AbilityKeys;
import org.mythic_goose.amalgamation.api.abilities_v1.client.ClientAbilityState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Auto-registered via @EventBusSubscriber; nothing to call. */
public final class NeoForgeAbilitiesClient {
    private NeoForgeAbilitiesClient() {}

    @EventBusSubscriber(modid = AbilityApi.MOD_ID, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            AbilityKeys.createAll(event::register);
        }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent event) {
            event.registerAboveAll(AbilityApi.id("ability_hud"), AbilityHud::render);
        }
    }

    @EventBusSubscriber(modid = AbilityApi.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            AbilityKeys.tick(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void screenInit(ScreenEvent.Init.Post event) {
            ClientAbilityState.setScreen(true, event.getScreen() instanceof ChatScreen);
        }

        @SubscribeEvent
        public static void screenClosing(ScreenEvent.Closing event) {
            ClientAbilityState.setScreen(false, false);
        }

        @SubscribeEvent
        public static void scroll(ScreenEvent.MouseScrolled.Pre event) {
            if (event.getScreen() instanceof ChatScreen && AbilityHud.onScroll(event.getScrollDeltaY())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientAbilityState.clear();
        }
    }
}