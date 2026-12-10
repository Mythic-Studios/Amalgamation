package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.resources.Identifier;

public final class AbilityApi {
    public static final String MOD_ID = "amalgamation";

    private AbilityApi() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}