package org.mythic_goose.amalgamation.api.abilities_v1.platform;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Implemented by each loader module so common code can send packets. */
public interface AbilityPlatform {
    /** Client -> server. Client only. */
    void sendActivateToServer(Identifier abilityId);

    /** Server -> client. */
    void sendCooldownToClient(ServerPlayer player, Identifier abilityId, int ticks);
}