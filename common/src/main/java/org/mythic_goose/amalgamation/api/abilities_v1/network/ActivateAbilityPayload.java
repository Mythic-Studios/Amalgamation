package org.mythic_goose.amalgamation.api.abilities_v1.network;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** C2S: player pressed an ability keybind. */
public record ActivateAbilityPayload(Identifier abilityId) implements CustomPacketPayload {
    public static final Type<ActivateAbilityPayload> TYPE = new Type<>(AbilityApi.id("activate_ability"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ActivateAbilityPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ActivateAbilityPayload::abilityId,
            ActivateAbilityPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}