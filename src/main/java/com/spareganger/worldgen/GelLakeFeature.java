package com.spareganger.worldgen;

import com.mojang.serialization.Codec;
import com.spareganger.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Petit lac de gel biologique : 3 de profondeur, 5 à 6 de large, 9 à 15 de long.
 * Trouve un sol en dessous du point d'origine, creuse une cuvette ellipsoïdale puis retire toute case
 * qui laisserait fuir le liquide (voisin non solide) avant de la remplir.
 */
public class GelLakeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MAX_SEARCH_DOWN = 48;
    private static final int DEPTH = 3;
    private static final int MIN_CELLS = 15;
    private static final Direction[] SEAL_DIRECTIONS =
            {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

    public GelLakeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // 1. Trouver un sol : une case d'air posée sur un bloc de sol.
        int minY = level.getMinBuildHeight() + 5;
        BlockPos.MutableBlockPos cursor = origin.mutable();
        BlockPos surface = null;
        for (int i = 0; i < MAX_SEARCH_DOWN && cursor.getY() > minY; i++) {
            if (level.getBlockState(cursor).isAir() && isGround(level.getBlockState(cursor.below()))) {
                surface = cursor.immutable();
                break;
            }
            cursor.move(Direction.DOWN);
        }
        if (surface == null) {
            return false;
        }

        // 2. Cuvette ellipsoïdale.
        boolean alongX = random.nextBoolean();
        int length = 9 + random.nextInt(7);
        int width = 5 + random.nextInt(2);
        double halfL = length / 2.0;
        double halfW = width / 2.0;
        int reachL = (int) Math.ceil(halfL);
        int reachW = (int) Math.ceil(halfW);
        BlockPos top = surface.below();

        Set<BlockPos> cells = new HashSet<>();
        for (int a = -reachL; a <= reachL; a++) {
            for (int b = -reachW; b <= reachW; b++) {
                for (int layer = 0; layer < DEPTH; layer++) {
                    double na = a / halfL;
                    double nb = b / halfW;
                    double nd = layer / (double) DEPTH;
                    double noise = 0.9 + random.nextDouble() * 0.2;
                    if ((na * na + nb * nb + nd * nd) * noise > 1.0) {
                        continue;
                    }
                    BlockPos pos = top.offset(alongX ? a : b, -layer, alongX ? b : a);
                    if (canReplace(level, pos)) {
                        cells.add(pos);
                    }
                }
            }
        }

        // 3. Retirer les cases qui laisseraient fuir ou qui seraient enterrées.
        for (int pass = 0; pass < 12; pass++) {
            List<BlockPos> leaking = findLeaking(level, cells, top.getY());
            if (leaking.isEmpty()) {
                break;
            }
            leaking.forEach(cells::remove);
            if (cells.size() < MIN_CELLS) {
                return false;
            }
        }
        if (cells.size() < MIN_CELLS || !findLeaking(level, cells, top.getY()).isEmpty()) {
            return false;
        }

        // 4. Remplir : la source est le bloc liquide par défaut (niveau 0).
        BlockState gel = ModBlocks.BIOLOGICAL_GEL.get().defaultBlockState();
        for (BlockPos pos : cells) {
            level.setBlock(pos, gel, 2);
        }
        return true;
    }

    private static List<BlockPos> findLeaking(WorldGenLevel level, Set<BlockPos> cells, int topY) {
        List<BlockPos> leaking = new ArrayList<>();
        for (BlockPos pos : cells) {
            if (pos.getY() == topY && !level.getBlockState(pos.above()).isAir()) {
                leaking.add(pos);
                continue;
            }
            for (Direction direction : SEAL_DIRECTIONS) {
                BlockPos neighbor = pos.relative(direction);
                if (!cells.contains(neighbor) && !level.getBlockState(neighbor).blocksMotion()) {
                    leaking.add(pos);
                    break;
                }
            }
        }
        return leaking;
    }

    private static boolean isGround(BlockState state) {
        return state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.NYLIUM)
                || state.is(BlockTags.SOUL_FIRE_BASE_BLOCKS)
                || state.is(Blocks.END_STONE)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.MAGMA_BLOCK);
    }

    private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
        return isGround(level.getBlockState(pos)) && level.getBlockEntity(pos) == null;
    }
}
