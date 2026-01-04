package com.techibuzz.blonk.item.custom;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ShellBlockItem extends Item {

    private final Block block;

    public ShellBlockItem(Block block, Item.Properties properties) {
        super(properties);
        this.block = block;
    }

    public Block getBlock() {
        return this.block;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext useOnContext) {
        return this.place(new BlockPlaceContext(useOnContext));
    }

    protected boolean canPlace(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        Player player = blockPlaceContext.getPlayer();
        CollisionContext collisionContext = player == null ? CollisionContext.empty() : CollisionContext.of(player);
        return (blockState.canSurvive(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos()))
                && blockPlaceContext.getLevel().isUnobstructed(blockState, blockPlaceContext.getClickedPos(), collisionContext);
    }

    @Nullable
    protected BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.getBlock().getStateForPlacement(blockPlaceContext);
        return blockState != null && this.canPlace(blockPlaceContext, blockState) ? blockState : null;
    }

    protected boolean placeBlock(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        return blockPlaceContext.getLevel().setBlock(blockPlaceContext.getClickedPos(), blockState, 11);
    }

    private BlockState updateBlockStateFromTag(BlockPos blockPos, Level level, ItemStack itemStack, BlockState blockState) {
        BlockItemStateProperties blockItemStateProperties = itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (blockItemStateProperties.isEmpty()) {
            return blockState;
        } else {
            BlockState blockState2 = blockItemStateProperties.apply(blockState);
            if (blockState2 != blockState) {
                level.setBlock(blockPos, blockState2, 2);
            }

            return blockState2;
        }
    }

    public InteractionResult place(BlockPlaceContext blockPlaceContext2) {
        if (!this.getBlock().isEnabled(blockPlaceContext2.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
        } else if (!blockPlaceContext2.canPlace()) {
            return InteractionResult.FAIL;
        } else {
            BlockState blockState = this.getPlacementState(blockPlaceContext2);
            if (blockState == null) {
                return InteractionResult.FAIL;
            }
            else if (blockPlaceContext2.getPlayer() != null && !blockPlaceContext2.getPlayer().isShiftKeyDown()) {
                return InteractionResult.FAIL;
            }else if (!this.placeBlock(blockPlaceContext2, blockState)) {
                return InteractionResult.FAIL;
            }
            else {
                BlockPos blockPos = blockPlaceContext2.getClickedPos();
                Level level = blockPlaceContext2.getLevel();
                Player player = blockPlaceContext2.getPlayer();
                ItemStack itemStack = blockPlaceContext2.getItemInHand();
                BlockState blockState2 = level.getBlockState(blockPos);
                if (blockState2.is(blockState.getBlock())) {
                    blockState2 = this.updateBlockStateFromTag(blockPos, level, itemStack, blockState2);
                    blockState2.getBlock().setPlacedBy(level, blockPos, blockState2, player, itemStack);
                    if (player instanceof ServerPlayer) {
                        CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)player, blockPos, itemStack);
                    }
                }

                SoundType soundType = blockState2.getSoundType();
                level.playSound(player, blockPos, blockState2.getSoundType().getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
                level.gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(player, blockState2));
                itemStack.consume(1, player);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
    }
}
