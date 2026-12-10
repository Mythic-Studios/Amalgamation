package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.world.item.ItemStack;

/**
 * Implement on an Item that holds other items in DataComponents.CONTAINER.
 * While the container is where {@link #activation()} says, every contained stack whose item is an
 * {@link AbilityProvider} grants its abilities (the contained item's own activation is ignored).
 * How items get put in (a menu, a bundle-style UI, crafting) is up to your item.
 */
public interface AbilityContainer {
    AbilityActivation activation();

    default boolean accepts(ItemStack contained) {
        return contained.getItem() instanceof AbilityProvider;
    }
}