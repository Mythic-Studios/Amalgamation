package org.mythic_goose.amalgamation.api.abilities_v1;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Right-click to remove every injected ability. Each injection that granted them is handed back
 * (one per injection used); this empty injection is consumed. Abilities that were granted by code
 * rather than an injection are removed too, but have nothing to hand back.
 */
public class EmptyInjectionItem extends Item {
    public EmptyInjectionItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;

        List<PlayerAbilities.Unlock> removed = PlayerAbilities.clearAll(serverPlayer);
        if (removed.isEmpty()) {
            serverPlayer.sendSystemMessage(Component.translatable("ability.amalgamation.injection.nothing_to_extract"), true);
            return InteractionResult.FAIL;
        }

        // Work out which injections to hand back.
        Set<Identifier> sources = new LinkedHashSet<>();
        removed.forEach(u -> u.source().ifPresent(sources::add));
        List<ItemStack> returns = new ArrayList<>();
        for (Identifier source : sources) {
            Item injection = BuiltInRegistries.ITEM.getValue(source);
            if (injection == null || injection == Items.AIR) continue; // addon removed
            returns.add(new ItemStack(injection));
        }

        level.playSound(null, player.blockPosition(), SoundEvents.HONEY_DRINK.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
        serverPlayer.sendSystemMessage(Component.translatable("ability.amalgamation.injection.extracted"), true);

        ItemStack held = player.getItemInHand(hand);

        // Last empty injection in the stack (survival): swap the held item for the first injection.
        // We must do it by returning it: vanilla writes the held stack back after use(), so putting
        // the injection into the now-empty hand slot ourselves would be overwritten (it would vanish).
        if (held.getCount() == 1 && !player.hasInfiniteMaterials() && !returns.isEmpty()) {
            ItemStack first = returns.remove(0);
            give(player, returns);
            return InteractionResult.SUCCESS.heldItemTransformedTo(first);
        }

        held.consume(1, player);
        give(player, returns);
        return InteractionResult.SUCCESS;
    }

    private static void give(Player player, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (!player.getInventory().add(stack)) player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }
}