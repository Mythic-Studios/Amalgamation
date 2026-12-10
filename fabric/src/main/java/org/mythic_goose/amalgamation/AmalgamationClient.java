package org.mythic_goose.amalgamation;

import net.fabricmc.api.ClientModInitializer;
import org.mythic_goose.amalgamation.api.abilties_v1.FabricAbilitiesClient;

public class AmalgamationClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricAbilitiesClient.init();
    }
}
