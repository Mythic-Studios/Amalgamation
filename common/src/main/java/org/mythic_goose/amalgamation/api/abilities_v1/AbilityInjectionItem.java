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

import java.util.List;

/**
 * Right-click to permanently unlock ALL of the given abilities at once (one or many, from any mods).
 * The injection is used up and an {@link EmptyInjectionItem} is left in its place.
 * Use an empty injection to undo it and get the injection back.
 */
public class AbilityInjectionItem extends Item {
    private final List<Identifier> abilities;

    public AbilityInjectionItem(Properties properties, Identifier... abilities) {
        this(properties, List.of(abilities));
    }

    public AbilityInjectionItem(Properties properties, List<Identifier> abilities) {
        super(properties);
        this.abilities = List.copyOf(abilities);
    }

    public List<Identifier> abilities() { return abilities; }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;

        Identifier source = BuiltInRegistries.ITEM.getKey(this);
        boolean any = false;
        for (Identifier id : abilities) any |= PlayerAbilities.unlock(serverPlayer, id, source);

        if (!any) {
            serverPlayer.sendSystemMessage(Component.translatable("ability.amalgamation.injection.nothing_new"), true);
            return InteractionResult.FAIL;
        }

        level.playSound(null, player.blockPosition(), SoundEvents.HONEY_DRINK.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        serverPlayer.sendSystemMessage(Component.translatable("ability.amalgamation.injection.applied"), true);

        // Creative: nothing is used up, so nothing is handed back.
        if (player.hasInfiniteMaterials()) return InteractionResult.SUCCESS;

        Item emptyItem = BuiltInRegistries.ITEM.getValue(AbilityApi.id("empty_injection"));
        if (emptyItem == null || emptyItem == Items.AIR) {
            player.getItemInHand(hand).consume(1, player);
            return InteractionResult.SUCCESS;
        }
        ItemStack empty = new ItemStack(emptyItem);

        ItemStack held = player.getItemInHand(hand);
        // Last injection in the stack: swap it for the empty one by returning it (vanilla writes the held
        // stack back after use(), so adding to the emptied hand slot ourselves would be overwritten).
        if (held.getCount() == 1) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(empty);
        }

        held.consume(1, player);
        if (!player.getInventory().add(empty)) player.drop(empty, false, Prediction.SERVER_ONLY);
        return InteractionResult.SUCCESS;
    }
}