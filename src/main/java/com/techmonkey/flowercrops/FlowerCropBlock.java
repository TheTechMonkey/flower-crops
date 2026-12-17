package com.techmonkey.flowercrops;

import java.util.function.Supplier;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** A flower that grows on farmland through 8 stages like wheat, then drops flowers and seeds. */
public class FlowerCropBlock extends CropBlock {
    private final Supplier<ItemLike> seeds;

    public FlowerCropBlock(Properties properties, Supplier<ItemLike> seeds) {
        super(properties);
        this.seeds = seeds;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seeds.get();
    }
}
