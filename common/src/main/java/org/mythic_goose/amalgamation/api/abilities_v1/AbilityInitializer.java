package org.mythic_goose.amalgamation.api.abilities_v1;

/**
 * Implemented by addon mods.
 * Fabric: declare under the "abilityapi" entrypoint key in fabric.mod.json.
 * NeoForge: listen for RegisterAbilitiesEvent on the mod bus (this interface is optional there).
 */
public interface AbilityInitializer {
    void registerAbilities();
}