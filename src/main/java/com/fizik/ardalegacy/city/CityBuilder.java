package com.fizik.ardalegacy.city;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Builds a compact, walled capital with a keep, houses, market and roads.
 * The result is ordinary world blocks, so it is saved with the world and can
 * be edited by players or admins afterwards.
 */
public final class CityBuilder {
    private CityBuilder() {
    }

    private record Palette(BlockState ground, BlockState road, BlockState wall,
                           BlockState accent, BlockState keep, BlockState roof,
                           BlockState light, BlockState glass) {
    }

    public static int build(ServerLevel level, Capital capital) {
        int radius = capital.radius();
        int base = baseY(level, capital, radius);
        Palette palette = palette(capital.style());

        flatten(level, capital.x(), capital.z(), radius + 6, base, palette);
        buildWall(level, capital.x(), capital.z(), radius, base, palette);
        buildKeep(level, capital.x(), capital.z(), base, palette);
        buildRoads(level, capital.x(), capital.z(), radius, base, palette);
        buildHouses(level, capital.x(), capital.z(), radius, base, palette);
        buildMarket(level, capital.x(), capital.z(), base, palette);
        return base;
    }

    public static int surfaceY(ServerLevel level, int x, int z) {
        // Level#getHeight returns the minimum height for unloaded chunks, so make
        // sure the chunk exists before sampling the real terrain.
        level.getChunk(x >> 4, z >> 4);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static int baseY(ServerLevel level, Capital capital, int radius) {
        int max = 63;
        int samples = Math.max(4, radius / 3);
        for (int i = 0; i <= samples; i++) {
            for (int j = 0; j <= samples; j++) {
                int x = capital.x() - radius + (radius * 2 * i / samples);
                int z = capital.z() - radius + (radius * 2 * j / samples);
                max = Math.max(max, surfaceY(level, x, z) - 1);
            }
        }
        return Math.min(max, 140);
    }

    private static void flatten(ServerLevel level, int cx, int cz, int radius, int base, Palette p) {
        int clearTop = base + 30;
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int z = cz - radius; z <= cz + radius; z++) {
                for (int y = base + 1; y <= clearTop; y++) {
                    set(level, x, y, z, Blocks.AIR.defaultBlockState());
                }
                set(level, x, base, z, p.ground());
                for (int y = base - 1; y >= base - 5; y--) {
                    set(level, x, y, z, y < base - 4
                            ? Blocks.STONE.defaultBlockState()
                            : Blocks.DIRT.defaultBlockState());
                }
            }
        }
    }

    private static void buildWall(ServerLevel level, int cx, int cz, int radius, int base, Palette p) {
        int d = Math.max(8, radius - 2);
        for (int i = -d; i <= d; i++) {
            boolean gate = i >= -3 && i <= 3;
            if (!gate) {
                wallColumn(level, cx + i, cz + d, base, p);
                wallColumn(level, cx + i, cz - d, base, p);
            }
            wallColumn(level, cx + d, cz + i, base, p);
            wallColumn(level, cx - d, cz + i, base, p);
        }

        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                tower(level, cx + sx * d, cz + sz * d, base, 11, p);
            }
        }
        tower(level, cx - 6, cz + d, base, 9, p);
        tower(level, cx + 6, cz + d, base, 9, p);

        // Gate arch and a short bridge into the city.
        for (int x = cx - 3; x <= cx + 3; x++) {
            for (int y = base + 1; y <= base + 4; y++) {
                set(level, x, y, cz + d, Blocks.AIR.defaultBlockState());
            }
            set(level, x, base + 5, cz + d, p.wall());
        }
    }

    private static void wallColumn(ServerLevel level, int x, int z, int base, Palette p) {
        for (int y = base + 1; y <= base + 4; y++) {
            set(level, x, y, z, p.wall());
        }
        if (((x + z) & 1) == 0) {
            set(level, x, base + 5, z, p.wall());
        }
    }

    private static void tower(ServerLevel level, int cx, int cz, int base, int height, Palette p) {
        int r = 2;
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                boolean edge = Math.abs(x - cx) == r || Math.abs(z - cz) == r;
                for (int y = base + 1; y <= base + height; y++) {
                    if (edge || y == base + height) {
                        set(level, x, y, z, y == base + height ? p.accent() : p.wall());
                    }
                }
                if (edge && ((x + z) & 1) == 0) {
                    set(level, x, base + height, z, p.accent());
                }
            }
        }
        set(level, cx, base + height + 1, cz, p.accent());
        set(level, cx, base + height + 2, cz, p.accent());
    }

    private static void buildKeep(ServerLevel level, int cx, int cz, int base, Palette p) {
        for (int x = cx - 7; x <= cx + 7; x++) {
            for (int z = cz - 7; z <= cz + 7; z++) {
                set(level, x, base, z, p.road());
                boolean edge = Math.abs(x - cx) == 7 || Math.abs(z - cz) == 7;
                for (int y = base + 1; y <= base + 9; y++) {
                    if (edge) {
                        set(level, x, y, z, y == base + 9 ? p.accent() : p.keep());
                    }
                }
            }
        }
        // Door on the south side.
        for (int x = cx - 2; x <= cx + 2; x++) {
            for (int y = base + 1; y <= base + 4; y++) {
                set(level, x, y, cz + 7, Blocks.AIR.defaultBlockState());
            }
        }
        // Windows.
        for (int i = -4; i <= 4; i += 4) {
            for (int y = base + 5; y <= base + 7; y += 2) {
                set(level, cx + i, y, cz + 7, p.glass());
                set(level, cx + 7, y, cz + i, p.glass());
                set(level, cx - 7, y, cz + i, p.glass());
            }
        }
        for (int layer = 0; layer <= 6; layer++) {
            int r = 8 - layer;
            for (int x = cx - r; x <= cx + r; x++) {
                for (int z = cz - r; z <= cz + r; z++) {
                    set(level, x, base + 10 + layer, z, p.roof());
                }
            }
        }
        set(level, cx, base + 17, cz, p.accent());
        set(level, cx, base + 18, cz, p.accent());
    }

    private static void buildRoads(ServerLevel level, int cx, int cz, int radius, int base, Palette p) {
        int d = radius - 2;
        for (int z = 6; z <= d; z++) {
            for (int x = -2; x <= 2; x++) {
                set(level, cx + x, base, cz + z, p.road());
            }
        }
        for (int x = -d; x <= d; x++) {
            for (int z = -2; z <= 2; z++) {
                set(level, cx + x, base, cz + z, p.road());
            }
        }
        for (int z = -d; z <= -6; z++) {
            for (int x = -2; x <= 2; x++) {
                set(level, cx + x, base, cz + z, p.road());
            }
        }
        for (int x = -2; x <= 2; x++) {
            lamp(level, cx + x, base, cz + 8, p);
            lamp(level, cx + x, base, cz - 8, p);
        }
        for (int i = 10; i < d - 2; i += 8) {
            lamp(level, cx + 4, base, cz + i, p);
            lamp(level, cx - 4, base, cz - i, p);
        }
    }

    private static void buildHouses(ServerLevel level, int cx, int cz, int radius, int base, Palette p) {
        int count = 8;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2.0D * i / count + Math.PI / 8.0D;
            int ox = (int) Math.round(Math.cos(angle) * (radius - 11));
            int oz = (int) Math.round(Math.sin(angle) * (radius - 11));
            if (Math.abs(ox) < 11 && Math.abs(oz) < 11) {
                continue;
            }
            if (Math.abs(ox) > radius - 7 || Math.abs(oz) > radius - 7) {
                continue;
            }
            house(level, cx + ox, cz + oz, base, p);
        }
    }

    private static void house(ServerLevel level, int cx, int cz, int base, Palette p) {
        int r = 3;
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                set(level, x, base, z, p.road());
                boolean edge = Math.abs(x - cx) == r || Math.abs(z - cz) == r;
                for (int y = base + 1; y <= base + 4; y++) {
                    if (edge) {
                        set(level, x, y, z, p.keep());
                    }
                }
            }
        }
        // Door on the north side.
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int y = base + 1; y <= base + 3; y++) {
                set(level, x, y, cz - r, Blocks.AIR.defaultBlockState());
            }
        }
        set(level, cx, base + 3, cz - r, p.glass());
        set(level, cx + r, base + 3, cz, p.glass());
        set(level, cx - r, base + 3, cz, p.glass());
        for (int layer = 0; layer < 2; layer++) {
            int rr = r + 1 - layer;
            for (int x = cx - rr; x <= cx + rr; x++) {
                for (int z = cz - rr; z <= cz + rr; z++) {
                    set(level, x, base + 5 + layer, z, p.roof());
                }
            }
        }
        lamp(level, cx + r + 1, base, cz, p);
    }

    private static void buildMarket(ServerLevel level, int cx, int cz, int base, Palette p) {
        int[][] spots = {{-12, -12}, {12, -12}, {-12, 12}, {12, 12}};
        for (int[] spot : spots) {
            int x = cx + spot[0];
            int z = cz + spot[1];
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    if (edge) {
                        set(level, x + dx, base + 3, z + dz, p.accent());
                    }
                }
            }
            set(level, x - 2, base + 1, z - 2, Blocks.OAK_FENCE.defaultBlockState());
            set(level, x + 2, base + 1, z - 2, Blocks.OAK_FENCE.defaultBlockState());
            set(level, x - 2, base + 2, z - 2, Blocks.OAK_FENCE.defaultBlockState());
            set(level, x + 2, base + 2, z - 2, Blocks.OAK_FENCE.defaultBlockState());
            set(level, x, base + 1, z, p.light());
        }
    }

    private static void lamp(ServerLevel level, int x, int base, int z, Palette p) {
        set(level, x, base + 1, z, Blocks.OAK_FENCE.defaultBlockState());
        set(level, x, base + 2, z, p.light());
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
            return;
        }
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }

    private static Palette palette(String style) {
        return switch (style) {
            case "gondor" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "lothlorien" -> new Palette(
                    Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                    Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState(),
                    Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.GLOWSTONE.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "rohan" -> new Palette(
                    Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.COBBLESTONE.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "isengard" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(),
                    Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(),
                    Blocks.SOUL_LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "mordor" -> new Palette(
                    Blocks.BLACKSTONE.defaultBlockState(), Blocks.BASALT.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState(),
                    Blocks.BLACKSTONE.defaultBlockState(), Blocks.BASALT.defaultBlockState(),
                    Blocks.SOUL_LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "erebor" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "shire" -> new Palette(
                    Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.DIRT.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState(), Blocks.HAY_BLOCK.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "lindon" -> new Palette(
                    Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(),
                    Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.PRISMARINE.defaultBlockState(),
                    Blocks.QUARTZ_BLOCK.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.SEA_LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "angmar" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(),
                    Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.PURPLE_WOOL.defaultBlockState(),
                    Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(),
                    Blocks.SOUL_LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "mirkwood" -> new Palette(
                    Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.DARK_OAK_LOG.defaultBlockState(), Blocks.GREEN_WOOL.defaultBlockState(),
                    Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "moria" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            case "blue_mountains" -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
            default -> new Palette(
                    Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.WHITE_WOOL.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.LANTERN.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState());
        };
    }
}
