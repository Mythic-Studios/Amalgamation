package org.mythic_goose.amalgamation.api.abilities_v1;

import org.mythic_goose.amalgamation.api.abilities_v1.network.SyncAbilitiesPayload;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;
import org.mythic_goose.amalgamation.api.networking_v1.ServerPlayNetworking;

import java.util.*;

/**
 * Works out which abilities a player currently has:
 *   permanent unlocks (injections)  +  AbilityProvider items  +  AbilityContainer contents.
 * Re-checked every 10 ticks; the client is only sent an update when the set changes.
 */
public final class AbilityManager {
    private static final int CHECK_INTERVAL = 10;
    private static final EquipmentSlot[] HAND_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private static final EquipmentSlot[] ARMOR_SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static final Map<UUID, Set<Identifier>> LAST_SENT = new HashMap<>();

    private AbilityManager() {}

    public static Set<Identifier> resolve(ServerPlayer player) {
        Set<Identifier> out = new LinkedHashSet<>(PlayerAbilities.unlocked(player));

        for (EquipmentSlot slot : HAND_SLOTS) scan(player.getItemBySlot(slot), AbilityActivation.HAND, out);
        for (EquipmentSlot slot : ARMOR_SLOTS) scan(player.getItemBySlot(slot), AbilityActivation.ARMOR, out);

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) scan(inv.getItem(i), AbilityActivation.INVENTORY, out);

        out.removeIf(id -> AbilityRegistry.get(id) == null);
        return out;
    }

    private static void scan(ItemStack stack, AbilityActivation where, Set<Identifier> out) {
        if (stack.isEmpty()) return;
        Item item = stack.getItem();

        if (item instanceof AbilityProvider provider && provider.activation() == where) {
            out.addAll(provider.abilities(stack));
        }
        if (item instanceof AbilityContainer container && container.activation() == where) {
            ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            for (ItemStackTemplate template : contents.nonEmptyItems()) {
                ItemStack inner = template.create();
                if (inner.getItem() instanceof AbilityProvider provider && container.accepts(inner)) {
                    out.addAll(provider.abilities(inner));
                }
            }
        }
    }

    public static boolean has(ServerPlayer player, Identifier id) {
        return resolve(player).contains(id);
    }

    /** Loaders call this every player tick. */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % CHECK_INTERVAL != 0) return;
        Set<Identifier> now = resolve(player);
        if (!now.equals(LAST_SENT.get(player.getUUID()))) sync(player, now);
    }

    /** Immediately re-resolve and push to the client (used after unlock/lock). */
    public static void refresh(ServerPlayer player) {
        sync(player, resolve(player));
    }

    private static void sync(ServerPlayer player, Set<Identifier> abilities) {
        LAST_SENT.put(player.getUUID(), abilities);
        ServerPlayNetworking.send(player, new SyncAbilitiesPayload(List.copyOf(abilities)));
    }

    public static void clear(UUID player) { LAST_SENT.remove(player); }
}