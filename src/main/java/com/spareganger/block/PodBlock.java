package com.spareganger.block;

import com.mojang.serialization.MapCodec;
import com.spareganger.block.entity.PodBlockEntity;
import com.spareganger.registry.ModBlocks;
import com.spareganger.registry.ModDataComponents;
import com.spareganger.registry.ModItems;
import com.spareganger.shell.DnaOwner;
import com.spareganger.shell.ShellData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Cabine de 2 blocs de haut (comme les cabines de Sync) : la moitié basse porte le block entity
 * qui contient le clone. Utilisée pour l'Incubateur, le Stockage de clones et la Chambre.
 */
public class PodBlock extends BaseEntityBlock {
    public static final MapCodec<PodBlock> CODEC = simpleCodec(PodBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Niveau du réservoir de gel : 0 (vide) à 14 (plein). */
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty GEL_LEVEL =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("gel_level", 0, 14);
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    public PodBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(GEL_LEVEL, 0)
                .setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, GEL_LEVEL, HALF);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(pos.above()).canBeReplaced(context)) {
            return defaultBlockState()
                    .setValue(FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(HALF, DoubleBlockHalf.LOWER);
        }
        return null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    protected boolean canSurvive(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) != DoubleBlockHalf.UPPER) {
            return super.canSurvive(state, level, pos);
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        boolean verticalLink = direction.getAxis() == Direction.Axis.Y
                && (half == DoubleBlockHalf.LOWER) == (direction == Direction.UP);
        if (verticalLink) {
            boolean otherHalfPresent = neighborState.is(this) && neighborState.getValue(HALF) != half;
            return otherHalfPresent ? state : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /** En créatif, casser la moitié haute retire aussi la moitié basse sans faire tomber d'objet. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState belowState = level.getBlockState(below);
            if (belowState.is(this) && belowState.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, 2001, below, Block.getId(belowState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** Casser la cabine fait tomber ce que porte le clone. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof PodBlockEntity pod && !level.isClientSide) {
                pod.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new PodBlockEntity(pos, state) : null;
    }

    // --- Interactions ---

    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return createTickerHelper(type, com.spareganger.registry.ModBlockEntities.POD.get(),
                level.isClientSide ? PodBlockEntity::clientTick : PodBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        PodBlockEntity pod = getPod(level, pos, state);
        if (pod == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean incubator = state.is(ModBlocks.INCUBATOR.get());

        if (stack.is(ModItems.DNA_SAMPLE.get())) {
            DnaOwner owner = stack.get(ModDataComponents.DNA_OWNER.get());
            if (owner == null) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (incubator) {
                if (pod.getShell() != null || pod.getDna() != null) {
                    return busy(level, player);
                }
                if (!level.isClientSide) {
                    pod.setDna(owner.profile());
                    stack.consume(1, player);
                    describe(player, pod);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            // Test temporaire (créatif) : place un clone vierge dans une cabine de stockage ou la chambre.
            if (player.isCreative() && pod.getShell() == null) {
                if (!level.isClientSide) {
                    pod.setShell(ShellData.blank(owner.profile()));
                    describe(player, pod);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (incubator && stack.is(ModItems.BIOLOGICAL_GEL_BUCKET.get())) {
            if (pod.getShell() != null || pod.hasGel()) {
                return busy(level, player);
            }
            if (!level.isClientSide) {
                pod.setGel(true);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                describe(player, pod);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static ItemInteractionResult busy(Level level, Player player) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.spareganger.incubator_busy"), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        PodBlockEntity pod = getPod(level, pos, state);
        if (pod == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            boolean hasContent = pod.getShell() != null || pod.getDna() != null || pod.hasGel();
            if (player.isCreative() && player.isShiftKeyDown() && hasContent) {
                pod.clearShell();
                player.displayClientMessage(Component.translatable("message.spareganger.pod_emptied"), true);
            } else {
                describe(player, pod);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    private PodBlockEntity getPod(Level level, BlockPos pos, BlockState state) {
        BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        return level.getBlockEntity(lower) instanceof PodBlockEntity pod ? pod : null;
    }

    private static void describe(Player player, PodBlockEntity pod) {
        ShellData shell = pod.getShell();
        Component yes = Component.translatable("message.spareganger.yes");
        Component no = Component.translatable("message.spareganger.no");
        Component message = shell == null && (pod.getDna() != null || pod.hasGel())
                ? Component.translatable("message.spareganger.incubator_status",
                pod.getDna() != null ? pod.getDna().gameProfile().getName() : "-",
                pod.hasGel() ? yes : no,
                pod.getProgress() * 100 / PodBlockEntity.INCUBATION_TICKS)
                : shell == null
                ? Component.translatable("message.spareganger.pod_empty")
                : Component.translatable("message.spareganger.pod_occupied",
                shell.owner().gameProfile().getName(), shell.itemCount());
        player.displayClientMessage(message, true);
        player.displayClientMessage(Component.translatable("message.spareganger.pod_energy",
                pod.getEnergy().getEnergyStored()), false);
    }
}
