package org.mythic_goose.amalgamation.api.abilities_v1;

/** Where an item must be for the abilities it provides to be active. */
public enum AbilityActivation {
    /** Main hand or off hand. */
    HAND,
    /** Worn in an armor slot. */
    ARMOR,
    /** Anywhere in the player's inventory. */
    INVENTORY
}