package org.mythic_goose.amalgamation.api.abilities_v1;

/**
 * An amount of a resource spent each time an ability is activated.
 */
public record AbilityCost(AbilityResource resource, float amount) {
    public AbilityCost {
        if (resource == null) throw new IllegalArgumentException("resource");
        amount = Math.max(0f, amount);
    }
}