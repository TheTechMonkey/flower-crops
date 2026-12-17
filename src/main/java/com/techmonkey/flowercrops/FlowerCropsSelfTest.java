package com.techmonkey.flowercrops;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dev-only check, run only when flowercrops-selftest.txt exists in the game folder: every flower has its seed
 * recipe, its crop survives on farmland, grows to stage 7, and drops flowers and seeds like wheat.
 */
final class FlowerCropsSelfTest {
    private FlowerCropsSelfTest() {
    }

    static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(FlowerCropsSelfTest::run);
    }

    private static void run(MinecraftServer server) {
        Path gameDir = FabricLoader.getInstance().getGameDir();
        if (!Files.exists(gameDir.resolve("flowercrops-selftest.txt"))) {
            return;
        }
        List<String> out = new ArrayList<>();
        try {
            ServerLevel level = server.overworld();
            int x = 400;
            level.getChunk(x >> 4, 400 >> 4);
            for (String flower : FlowerList.FLOWERS) {
                BlockPos pos = new BlockPos(x, 200, 400);
                x += 2;
                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
                FlowerCropBlock crop = FlowerCrops.CROPS.get(flower);
                Item flowerItem = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(flower));
                Item seedItem = FlowerCrops.SEEDS.get(flower);
                boolean recipe = server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE,
                        Identifier.fromNamespaceAndPath(FlowerCrops.MOD_ID, flower + "_seeds"))).isPresent();
                level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 3);
                level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
                BlockState young = crop.getStateForAge(0);
                boolean survives = young.canSurvive(level, pos);
                level.setBlock(pos, young, 3);
                for (int i = 0; i < 7; i++) {
                    crop.growCrops(level, pos, level.getBlockState(pos));
                }
                boolean grown = level.getBlockState(pos).is(crop) && crop.isMaxAge(level.getBlockState(pos));
                List<ItemStack> mature = Block.getDrops(crop.getStateForAge(7), level, pos, null, null, ItemStack.EMPTY);
                List<ItemStack> early = Block.getDrops(crop.getStateForAge(3), level, pos, null, null, ItemStack.EMPTY);
                int flowers = count(mature, flowerItem);
                int seeds = count(mature, seedItem);
                boolean earlySeed = count(early, seedItem) == 1 && count(early, flowerItem) == 0;
                boolean ok = flowerItem != net.minecraft.world.item.Items.AIR && recipe && survives && grown
                        && flowers >= 1 && flowers <= 3 && seeds >= 1 && seeds <= 2 && earlySeed;
                out.add((ok ? "PASS " : "FAIL ") + flower + ": recipe " + recipe + ", survives on farmland " + survives
                        + ", grows to stage 7 " + grown + ", grown drops " + flowers + " flowers + " + seeds + " seeds, early drop seed only " + earlySeed);
            }
        } catch (Throwable t) {
            out.add("FAIL exception " + t);
        }
        try {
            Files.write(gameDir.resolve("flowercrops-selftest-result.txt"), out);
        } catch (Exception ignored) {
        }
    }

    private static int count(List<ItemStack> stacks, Item item) {
        int total = 0;
        for (ItemStack stack : stacks) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
