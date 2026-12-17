package com.techmonkey.flowercrops;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Flower Crops: craft a flower with wheat seeds into 2 of its seeds, plant them on farmland, and they grow
 * through 8 stages like wheat. A grown crop drops 1-3 flowers and 1-2 seeds; breaking it early gives the seed back.
 */
public class FlowerCrops implements ModInitializer {
    public static final String MOD_ID = "flowercrops";

    /** flower id (as in minecraft:<id>) to its crop block, and to its seed item. */
    public static final Map<String, FlowerCropBlock> CROPS = new LinkedHashMap<>();
    public static final Map<String, BlockItem> SEEDS = new LinkedHashMap<>();

    @Override
    public void onInitialize() {
        List<Item> seedItems = new ArrayList<>();
        for (String flower : FlowerList.FLOWERS) {
            ResourceKey<Block> cropKey = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, flower + "_crop"));
            ResourceKey<Item> seedKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, flower + "_seeds"));
            FlowerCropBlock crop = Registry.register(BuiltInRegistries.BLOCK, cropKey, new FlowerCropBlock(
                    BlockBehaviour.Properties.of()
                            .setId(cropKey)
                            .mapColor(MapColor.PLANT)
                            .noCollision()
                            .randomTicks()
                            .instabreak()
                            .sound(BlockSoundSets.CROP)
                            .pushReaction(PushReaction.POPPED),
                    () -> SEEDS.get(flower)));
            BlockItem seeds = Registry.register(BuiltInRegistries.ITEM, seedKey,
                    new BlockItem(crop, new Item.Properties().setId(seedKey).useItemDescriptionPrefix()));
            CROPS.put(flower, crop);
            SEEDS.put(flower, seeds);
            seedItems.add(seeds);
        }
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> seedItems.forEach(output::accept));
        FlowerCropsSelfTest.register();
    }
}
