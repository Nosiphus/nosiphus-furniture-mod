package com.nosiphus.furniture.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.world.level.block.FurnitureHorizontalBlock;
import com.mrcrayfish.furniture.world.phys.shapes.VoxelShapeHelper;
import com.nosiphus.furniture.sounds.ModSoundEvents;
import com.nosiphus.furniture.world.level.block.entity.LightSwitchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class LightSwitchBlock extends FurnitureHorizontalBlock implements EntityBlock {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public final ImmutableMap<BlockState, VoxelShape> SHAPES;

    public LightSwitchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(DIRECTION, Direction.NORTH).setValue(POWERED, Boolean.FALSE));
        SHAPES = this.generateShapes(this.getStateDefinition().getPossibleStates());
    }

    private ImmutableMap<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
        final VoxelShape[] TOP_SIDE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(6.7, 10.3, 0.0, 9.3, 12.0, 0.9), Direction.EAST));
        final VoxelShape[] LEFT_SIDE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(5.0, 4.0, 0.0, 6.7, 12.0, 0.9), Direction.EAST));
        final VoxelShape[] RIGHT_SIDE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(9.3, 4.0, 0.0, 11.0, 12.0, 0.9), Direction.EAST));
        final VoxelShape[] BOTTOM_SIDE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(6.7, 4.0, 0.0, 9.3, 5.7, 0.9), Direction.EAST));
        final VoxelShape[] TOP_BORDER = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(6.7, 10.0, 0.0, 9.3, 10.3, 1.0), Direction.EAST));
        final VoxelShape[] LEFT_BORDER = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(6.7, 6.0, 0.0, 7.0, 10.0, 1.0), Direction.EAST));
        final VoxelShape[] RIGHT_BORDER = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(9.0, 6.0, 0.0, 9.3, 10.0, 1.0), Direction.EAST));
        final VoxelShape[] BOTTOM_BORDER = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(6.7, 5.7, 0.0, 9.3, 6.0, 1.0), Direction.EAST));
        final VoxelShape[] BACK = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(5.0, 4.0, 0.0, 11.0, 12.0, 0.9), Direction.EAST));

        ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();
        for (BlockState state : states) {
            Direction direction = state.getValue(DIRECTION);
            List<VoxelShape> shapes = new ArrayList<>();
            shapes.add(TOP_SIDE[direction.get2DDataValue()]);
            shapes.add(LEFT_SIDE[direction.get2DDataValue()]);
            shapes.add(RIGHT_SIDE[direction.get2DDataValue()]);
            shapes.add(BOTTOM_SIDE[direction.get2DDataValue()]);
            shapes.add(TOP_BORDER[direction.get2DDataValue()]);
            shapes.add(LEFT_BORDER[direction.get2DDataValue()]);
            shapes.add(RIGHT_BORDER[direction.get2DDataValue()]);
            shapes.add(BOTTOM_BORDER[direction.get2DDataValue()]);
            shapes.add(BACK[direction.get2DDataValue()]);

            builder.put(state, VoxelShapeHelper.combineAll(shapes));
        }
        return builder.build();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter reader, BlockPos pos) {
        return SHAPES.get(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(DIRECTION, context.getHorizontalDirection().getClockWise());
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof LightSwitchBlockEntity switchEntity && !switchEntity.getLinkedDevices().isEmpty()) {
            ItemStack stack = new ItemStack(this);
            switchEntity.saveToItem(stack);
            return List.of(stack);
        }
        return super.getDrops(state, builder);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            boolean powered;
            if (level.getBlockState(pos.above()).getBlock() instanceof LightSwitchBlock) {
                powered = false;
            } else {
                powered = !state.getValue(POWERED);
            }

            BlockState newState = state.setValue(POWERED, powered);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);

            if (level.getBlockEntity(pos) instanceof LightSwitchBlockEntity blockEntity) {
                blockEntity.playSwitchSound(newState, ModSoundEvents.BLOCK_LIGHT_SWITCH_FLIP.get());
                blockEntity.updateLinkedDevices(powered);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightSwitchBlockEntity(pos, state);
    }

}
