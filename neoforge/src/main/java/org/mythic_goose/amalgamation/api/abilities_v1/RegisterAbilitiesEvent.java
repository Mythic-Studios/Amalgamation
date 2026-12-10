package org.mythic_goose.amalgamation.api.abilities_v1;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.mythic_goose.amalgamation.api.abilities_v1.Ability;
import org.mythic_goose.amalgamation.api.abilities_v1.AbilityRegistry;
import net.minecraft.resources.Identifier;

/** Fired on the mod bus. Addon mods listen to this and call register(). */
public class RegisterAbilitiesEvent extends Event implements IModBusEvent {
    public <T extends Ability> T register(Identifier id, T ability) {
        return AbilityRegistry.register(id, ability);
    }
}