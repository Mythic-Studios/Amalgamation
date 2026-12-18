package org.mythic_goose.amalgamation.api.abilities_v1.client;

import org.mythic_goose.amalgamation.api.abilities_v1.AbilityApi;
import org.mythic_goose.amalgamation.api.abilities_v1.network.ActivateAbilityPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.mythic_goose.amalgamation.api.networking_v1.ClientPlayNetworking;

import java.util.function.Consumer;

/**
 * Five predefined ability slot keybinds. Slot N activates whichever ability is currently
 * shown in row N of the HUD list (so scrolling the list changes what each key does).
 * Players can rebind them in Controls.
 */
public final class AbilityKeys {
    public static final int SLOT_COUNT = 5;
    private static final int[] DEFAULT_KEYS = {
            InputConstants.KEY_Z,
            InputConstants.KEY_X,
            InputConstants.KEY_C,
            InputConstants.KEY_V,
            InputConstants.KEY_B
    };


    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(AbilityApi.id("abilities"));
    private static final KeyMapping[] SLOTS = new KeyMapping[SLOT_COUNT];

    private AbilityKeys() {}

    /** Creates the five slot keybinds. Independent of the ability registry. */
    public static void createAll(Consumer<KeyMapping> registrar) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (SLOTS[i] != null) continue;
            SLOTS[i] = new KeyMapping(
                    "key." + AbilityApi.MOD_ID + ".ability_slot_" + (i + 1),
                    InputConstants.Type.KEYBOARD,
                    DEFAULT_KEYS[i],
                    CATEGORY);
            registrar.accept(SLOTS[i]);
        }
    }

    /** Call every client tick. */
    public static void tick(Minecraft mc) {
        if (mc.player == null || ClientAbilityState.isScreenOpen()) return;
        for (int i = 0; i < SLOT_COUNT; i++) {
            KeyMapping key = SLOTS[i];
            if (key == null) continue;
            while (key.consumeClick()) {
                Identifier id = AbilityHud.abilityIdAtSlot(i);
                if (id != null) {
                    ClientPlayNetworking.send(new ActivateAbilityPayload(id));
                }
            }
        }
    }

    /** @param slot 0-based slot index (0..4) */
    public static KeyMapping get(int slot) {
        return slot >= 0 && slot < SLOT_COUNT ? SLOTS[slot] : null;
    }
}