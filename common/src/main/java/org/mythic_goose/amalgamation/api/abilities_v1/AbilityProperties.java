package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * @param slot          pre-coloured HUD slot from the ability bar texture
 * @param icon          item rendered inside the slot
 * @param cooldownTicks cooldown applied after a successful activation (0 = no cooldown)
 * @param costs         resources spent on activation (empty = free). Can be combined with a cooldown.
 */
public record AbilityProperties(AbilitySlotStyle slot, Supplier<ItemStack> icon, int cooldownTicks,
                                List<AbilityCost> costs) {

    public AbilityProperties {
        costs = List.copyOf(costs);
    }

    /** Backwards-compatible: no resource costs. */
    public AbilityProperties(AbilitySlotStyle slot, Supplier<ItemStack> icon, int cooldownTicks) {
        this(slot, icon, cooldownTicks, List.of());
    }

    public boolean hasCooldown() { return cooldownTicks > 0; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private AbilitySlotStyle slot = AbilitySlotStyle.WHITE;
        private Supplier<ItemStack> icon = () -> ItemStack.EMPTY;
        private int cooldown = 0;
        private final List<AbilityCost> costs = new ArrayList<>();

        public Builder slot(AbilitySlotStyle slot) { this.slot = slot == null ? AbilitySlotStyle.WHITE : slot; return this; }
        public Builder icon(Supplier<ItemStack> icon) { this.icon = icon; return this; }
        public Builder icon(ItemLike item) { return icon(() -> new ItemStack(item)); }
        public Builder cooldown(int ticks) { this.cooldown = Math.max(0, ticks); return this; }

        /** Spend {@code amount} of {@code resource} per activation. Call more than once for multiple resources. */
        public Builder cost(AbilityResource resource, float amount) { costs.add(new AbilityCost(resource, amount)); return this; }

        /** Shortcut for {@code cost(AbilityResource.MANA, amount)}. */
        public Builder mana(float amount) { return cost(AbilityResource.MANA, amount); }

        public AbilityProperties build() {
            return new AbilityProperties(slot, icon, cooldown, costs);
        }
    }
}