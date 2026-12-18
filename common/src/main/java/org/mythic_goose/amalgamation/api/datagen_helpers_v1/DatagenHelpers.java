package org.mythic_goose.amalgamation.api.datagen_helpers_v1;

import net.minecraft.client.color.item.Dye;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;
import org.mythic_goose.amalgamation.api.component_v1.ComponentIntProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.minecraft.client.data.models.ItemModelGenerators.TRIM_MATERIAL_MODELS;

/**
 * Adds new Methods to Datagen
 */
public class DatagenHelpers {

    public static class ItemModels {
        /**
         * @param itemModelGenerators Input the datagen provider to use it (Will not work without it)
         * @param item The item you wish to use
         * <p>
         *             ‎
         * <p>
         * This generates the model for gui, chests, and shelfs whereas if you provide a model with the suffix "_in_hand.json"
         *             it shows the item in 3d in your hand and for other players.
         * <p>
         *             ‎
         * <p>
         * This is a custom method and there is no vanilla alternative
         */
        public static void generate3DItem(@NonNull ItemModelGenerators itemModelGenerators, final Item item) {
            net.minecraft.client.renderer.item.ItemModel.Unbaked flatModel = ItemModelUtils.plainModel(itemModelGenerators.createFlatItemModel(item, ModelTemplates.FLAT_ITEM));

            Identifier inHandLocation = ModelLocationUtils.getModelLocation(item, "_in_hand");
            net.minecraft.client.renderer.item.ItemModel.Unbaked inHandRef = ItemModelUtils.plainModel(inHandLocation);

            itemModelGenerators.itemModelOutput.accept(item, ItemModelGenerators.createFlatModelDispatch(flatModel, inHandRef), new ClientItem.Properties(true, false, 1.95F));
        }

        /**
         * @param item The Item you want to use
         * @param itemModelOutput Input the datagen output provider to use it
         * @param itemModels Input the datagen provider to use it
         */
        public static void generateBow(Item item, ItemModelOutput itemModelOutput, ItemModelGenerators itemModels) {
            net.minecraft.client.renderer.item.ItemModel.Unbaked bowModel = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
            net.minecraft.client.renderer.item.ItemModel.Unbaked pulling0 = ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, "_pulling_0", ModelTemplates.BOW));
            net.minecraft.client.renderer.item.ItemModel.Unbaked pulling1 = ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, "_pulling_1", ModelTemplates.BOW));
            net.minecraft.client.renderer.item.ItemModel.Unbaked pulling2 = ItemModelUtils.plainModel(itemModels.createFlatItemModel(item, "_pulling_2", ModelTemplates.BOW));
            itemModels.createFlatItemModel(item, ModelTemplates.BOW);
            itemModelOutput.accept(item, ItemModelUtils.conditional(
                    ItemModelUtils.isUsingItem(),
                    ItemModelUtils.rangeSelect(new UseDuration(false), 0.05F, pulling0, new RangeSelectItemModel.Entry[]{
                            ItemModelUtils.override(pulling1, 0.65F),
                            ItemModelUtils.override(pulling2, 0.9F)
                    }),
                    bowModel
            ));
        }

        /**
         * @param itemModelGenerators Input the datagen provider to use it
         * @param item The Item you wish to use
         * @param suffix The Difference in texture name
         * @param component The Data Component the item uses to operate (Must be a numbers one)
         * @param defaultStartingNumber The number the item starts at normally
         * @param threshold The number for it to reach (at or above, unless mustEqual == true) for it to change model
         * @param mustEqual Set to make it so it has to equal the threshold to work
         */
        public static void generateIntThresholdItem(ItemModelGenerators itemModelGenerators, Item item, String suffix,
                                             DataComponentType<Integer> component, int defaultStartingNumber, int threshold,
                                             boolean mustEqual) {
            net.minecraft.client.renderer.item.ItemModel.Unbaked unbakedDefault = ItemModelUtils.plainModel(
                    itemModelGenerators.createFlatItemModel(item, ModelTemplates.FLAT_ITEM));
            net.minecraft.client.renderer.item.ItemModel.Unbaked unbakedMatched = ItemModelUtils.plainModel(
                    itemModelGenerators.createFlatItemModel(item, suffix, ModelTemplates.FLAT_ITEM));

            List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
            entries.add(new RangeSelectItemModel.Entry(threshold, unbakedMatched));

            if (mustEqual) {
                // Immediately revert to default the moment the value passes the threshold,
                // so only an exact match at `threshold` shows unbakedMatched.
                entries.add(new RangeSelectItemModel.Entry(threshold + 1, unbakedDefault));
            }
            // if !mustEqual, entries only has the lower bound -> "at or above threshold" behavior

            itemModelGenerators.itemModelOutput.accept(item,
                    new ClientItem(new RangeSelectItemModel.Unbaked(
                            Optional.empty(),
                            new ComponentIntProperty(component, defaultStartingNumber),
                            1.0f,
                            entries,
                            Optional.of(unbakedDefault)), // fallback covers "below threshold"
                            new ClientItem.Properties(false, false, 1f)).model());
        }
        
    }
}
