package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

/**
 * Implement on an Item. While the stack is where {@link #activation()} says,
 * the player has the returned abilities. Nothing is stored; they vanish when the item leaves.
 */
public interface AbilityProvider {
    AbilityActivation activation();

    Collection<Identifier> abilities(ItemStack stack);
}