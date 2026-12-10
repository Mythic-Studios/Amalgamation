package org.mythic_goose.amalgamation.api.abilities_v1.network;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** S2C: tells the client an ability went on cooldown, for the HUD overlay. */
public record SyncCooldownPayload(Identifier abilityId, int ticks) implements CustomPacketPayload {
    public static final Type<SyncCooldownPayload> TYPE = new Type<>(AbilityApi.id("sync_cooldown"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncCooldownPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, SyncCooldownPayload::abilityId,
            ByteBufCodecs.VAR_INT, SyncCooldownPayload::ticks,
            SyncCooldownPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}