package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import org.mythic_goose.amalgamation.api.registry_v1.RegistryEntry;
import org.mythic_goose.amalgamation.platform.Services;

/** Items shipped with the API. Call {@link #init()} from AmalgamationCore.init(). */
public final class AbilityItems {
    private static final Identifier EMPTY_INJECTION_ID = AbilityApi.id("empty_injection");

    /** Removes all injected abilities and returns the injections that granted them. */
    public static final RegistryEntry<Item> EMPTY_INJECTION = Services.PLATFORM.register(
            BuiltInRegistries.ITEM, EMPTY_INJECTION_ID,
            () -> new EmptyInjectionItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, EMPTY_INJECTION_ID))
                    .stacksTo(16)));

    private AbilityItems() {}

    public static void init() { /* forces the static registration above */ }
}