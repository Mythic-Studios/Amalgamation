package org.mythic_goose.amalgamation;

import net.fabricmc.api.ModInitializer;
import org.mythic_goose.amalgamation.api.abilties_v1.FabricAbilities;

public class Amalgamation implements ModInitializer {

    @Override
    public void onInitialize() {

        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        // Use Fabric to bootstrap the Common mod.
        AmalgamationConstants.LOG.info("Hello Fabric world!");
        AmalgamationCore.init();
        FabricAbilities.init();
    }
}
