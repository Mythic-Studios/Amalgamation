package org.mythic_goose.amalgamation.api.abilities_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.client.ClientAbilityState;
import org.mythic_goose.amalgamation.api.abilities_v1.network.ActivateAbilityPayload;
import org.mythic_goose.amalgamation.api.abilities_v1.network.SyncAbilitiesPayload;
import org.mythic_goose.amalgamation.api.abilities_v1.network.SyncCooldownPayload;
import org.jetbrains.annotations.ApiStatus;
import org.mythic_goose.amalgamation.api.networking_v1.ClientPlayNetworking;
import org.mythic_goose.amalgamation.api.networking_v1.PayloadTypeRegistry;
import org.mythic_goose.amalgamation.api.networking_v1.ServerPlayNetworking;

public final class AbilityNetworking {
    private AbilityNetworking() {}

    /** Called once by Amalgamation's own init, from the mod constructor. */
    @ApiStatus.Internal
    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(ActivateAbilityPayload.TYPE, ActivateAbilityPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncCooldownPayload.TYPE, SyncCooldownPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncAbilitiesPayload.TYPE, SyncAbilitiesPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ActivateAbilityPayload.TYPE, (payload, ctx) ->
                ctx.execute(() -> AbilityHandler.handle(ctx.player(), payload.abilityId())));

        ClientPlayNetworking.registerGlobalReceiver(SyncCooldownPayload.TYPE, (payload, ctx) ->
                ctx.execute(() -> ClientAbilityState.setCooldown(payload.abilityId(), payload.ticks())));

        ClientPlayNetworking.registerGlobalReceiver(SyncAbilitiesPayload.TYPE, (payload, ctx) ->
                ctx.execute(() -> ClientAbilityState.setAvailable(payload.abilities())));
    }
}