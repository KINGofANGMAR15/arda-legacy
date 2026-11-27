package com.fizik.ardalegacy.city;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Puts a few ordinary dungeon chests inside each generated capital keep. */
public final class CityLoot {
    private static final int[][] OFFSETS = {{-4, 4}, {4, 4}, {0, -4}};

    private CityLoot() {
    }

    public static void ensureChests(ServerLevel level, Capital capital, int baseY) {
        BlockPos center = new BlockPos(capital.x(), baseY, capital.z());
        for (int[] offset : OFFSETS) {
            BlockPos pos = center.offset(offset[0], 1, offset[1]);
            if (!level.getBlockState(pos).isAir()) {
                continue;
            }
            level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chest.setLootTable(new ResourceLocation("minecraft", "chests/simple_dungeon"),
                        level.random.nextLong());
            }
        }
    }
}
