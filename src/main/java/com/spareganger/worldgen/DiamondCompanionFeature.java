package com.spareganger.worldgen;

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
import com.mojang.serialization.Codec;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Après la génération des filons de diamant du chunk, chaque filon (groupe de blocs de diamant
 * contigus) a 5 % de chance de recevoir un bloc de minerai de doppelganger collé à lui.
 * Seul le chunk en cours est analysé et modifié, pour rester sûr pendant la génération.
 */
public class DiamondCompanionFeature extends Feature<NoneFeatureConfiguration> {
    private static final float CLUSTER_CHANCE = 0.05F;
    private static final int SCAN_MIN_Y = -64;
    private static final int SCAN_MAX_Y = 24;

    public DiamondCompanionFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int minX = origin.getX();
        int minZ = origin.getZ();
        int minY = Math.max(level.getMinBuildHeight(), SCAN_MIN_Y);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, SCAN_MAX_Y);

        Set<BlockPos> diamonds = new HashSet<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
                        diamonds.add(cursor.immutable());
                    }
                }
            }
        }
        if (diamonds.isEmpty()) {
            return false;
        }

        Set<BlockPos> visited = new HashSet<>();
        boolean placedAny = false;
        for (BlockPos start : diamonds) {
            if (!visited.add(start)) {
                continue;
            }
            List<BlockPos> cluster = new ArrayList<>();
            Deque<BlockPos> queue = new ArrayDeque<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                BlockPos current = queue.poll();
                cluster.add(current);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            if (dx == 0 && dy == 0 && dz == 0) {
                                continue;
                            }
                            BlockPos neighbor = current.offset(dx, dy, dz);
                            if (diamonds.contains(neighbor) && visited.add(neighbor)) {
                                queue.add(neighbor);
                            }
                        }
                    }
                }
            }

            if (random.nextFloat() >= CLUSTER_CHANCE) {
                continue;
            }

            List<BlockPos> candidates = new ArrayList<>();
            for (BlockPos member : cluster) {
                for (Direction direction : Direction.values()) {
                    BlockPos next = member.relative(direction);
                    boolean inside = next.getX() >= minX && next.getX() < minX + 16
                            && next.getZ() >= minZ && next.getZ() < minZ + 16
                            && next.getY() >= minY && next.getY() <= maxY;
                    if (inside && canReplace(level.getBlockState(next))) {
                        candidates.add(next);
                    }
                }
            }
            if (candidates.isEmpty()) {
                continue;
            }

            BlockPos target = candidates.get(random.nextInt(candidates.size()));
            level.setBlock(target, ModBlocks.DEEPSLATE_DOPPELGANGER_ORE.get().defaultBlockState(), 2);
            placedAny = true;
        }
        return placedAny;
    }

    private static boolean canReplace(BlockState state) {
        return state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || state.is(BlockTags.STONE_ORE_REPLACEABLES);
    }
}
