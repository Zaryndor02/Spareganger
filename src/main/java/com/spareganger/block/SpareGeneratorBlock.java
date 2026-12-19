package com.spareganger.block;

import com.mojang.serialization.MapCodec;
import com.spareganger.block.entity.SpareGeneratorBlockEntity;
import com.spareganger.registry.ModBlockEntities;
import com.spareganger.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Générateur de secours : clic droit avec un cristal d'énergie pour l'alimenter, à mains nues pour lire sa charge. */
public class SpareGeneratorBlock extends BaseEntityBlock {
    public static final MapCodec<SpareGeneratorBlock> CODEC = simpleCodec(SpareGeneratorBlock::new);

    public SpareGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpareGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.GENERATOR.get(), SpareGeneratorBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.ENERGY_CRYSTAL.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SpareGeneratorBlockEntity gen) {
            if (gen.addCrystal()) {
                stack.consume(1, player);
            }
            report(player, gen);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SpareGeneratorBlockEntity gen) {
            report(player, gen);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void report(Player player, SpareGeneratorBlockEntity gen) {
        player.displayClientMessage(Component.translatable("message.spareganger.generator_status",
                gen.getEnergy().getEnergyStored(), SpareGeneratorBlockEntity.CAPACITY, gen.getCrystals()), true);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof SpareGeneratorBlockEntity gen) {
            gen.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
