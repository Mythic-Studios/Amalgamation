package org.mythic_goose.amalgamation.api.abilities_v1.network;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

/** S2C: the full set of abilities the player currently has. */
public record SyncAbilitiesPayload(List<Identifier> abilities) implements CustomPacketPayload {
    public static final Type<SyncAbilitiesPayload> TYPE = new Type<>(AbilityApi.id("sync_abilities"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncAbilitiesPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()), SyncAbilitiesPayload::abilities,
            SyncAbilitiesPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}