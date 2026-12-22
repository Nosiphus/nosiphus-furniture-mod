package com.nosiphus.furniture.block;

import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.entity.SeatEntity;
import com.mrcrayfish.furniture.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ModernSofaBlock extends FurnitureHorizontalWaterloggedBlock
{
    public static final EnumProperty<Type> TYPE = EnumProperty.create("type", Type.class);

    public final ImmutableMap<BlockState, VoxelShape> SHAPES;

    public ModernSofaBlock(Properties properties)
    {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(DIRECTION, Direction.NORTH).setValue(TYPE, Type.SINGLE));
        SHAPES = this.generateShapes(this.getStateDefinition().getPossibleStates());
    }

    private ImmutableMap<BlockState, VoxelShape> generateShapes(List<BlockState> states)
    {
        final VoxelShape[] BACKBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(2.0, 5.0, 1.0, 14.0, 19.0, 2.0), Direction.SOUTH));
        final VoxelShape[] LEFT_BACKBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 5.0, 1.0, 16.0, 19.0, 2.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_BACKBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 5.0, 1.0, 2.0, 19.0, 2.0), Direction.SOUTH));
        final VoxelShape[] BASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(2.0, 5.0, 2.0, 14.0, 9.0, 15.0), Direction.SOUTH));
        final VoxelShape[] LEFT_BASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 5.0, 2.0, 16.0, 9.0, 15.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_BASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 5.0, 2.0, 2.0, 9.0, 15.0), Direction.SOUTH));
        final VoxelShape[] UNDERBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(2.0, 3.0, 1.0, 14.0, 5.0, 15.0), Direction.SOUTH));
        final VoxelShape[] LEFT_UNDERBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 3.0, 1.0, 16.0, 5.0, 15.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_UNDERBASE = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 3.0, 1.0, 2.0, 5.0, 15.0), Direction.SOUTH));
        final VoxelShape[] BACKREST = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(2.0, 9.0, 2.0, 14.0, 19.0, 5.0), Direction.SOUTH));
        final VoxelShape[] LEFT_BACKREST = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 9.0, 2.0, 16.0, 19.0, 5.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_BACKREST = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 9.0, 2.0, 2.0, 19.0, 5.0), Direction.SOUTH));
        final VoxelShape[] LEFT_ARM_TOP = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 11.0, 1.0, 2.0, 13.0, 15.0), Direction.SOUTH));
        final VoxelShape[] LEFT_ARM_FRONT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 2.0, 13.0, 2.0, 11.0, 15.0), Direction.SOUTH));
        final VoxelShape[] LEFT_ARM_BACK = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 2.0, 1.0, 2.0, 11.0, 3.0), Direction.SOUTH));
        final VoxelShape[] LEFT_ARM_BOTTOM = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(0.0, 0.0, 1.0, 2.0, 2.0, 15.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_ARM_TOP = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 11.0, 1.0, 16.0, 13.0, 15.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_ARM_FRONT = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 2.0, 13.0, 16.0, 11.0, 15.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_ARM_BACK = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 2.0, 1.0, 16.0, 11.0, 3.0), Direction.SOUTH));
        final VoxelShape[] RIGHT_ARM_BOTTOM = VoxelShapeHelper.getRotatedShapes(VoxelShapeHelper.rotate(Block.box(14.0, 0.0, 1.0, 16.0, 2.0, 15.0), Direction.SOUTH));

        ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();
        for(BlockState state: states)
        {
            Direction direction = state.getValue(DIRECTION);
            Type type = state.getValue(TYPE);
            List<VoxelShape> shapes = new ArrayList<>();
            shapes.add(BASE[direction.get2DDataValue()]);
            shapes.add(BACKREST[direction.get2DDataValue()]);
            shapes.add(BACKBASE[direction.get2DDataValue()]);
            shapes.add(UNDERBASE[direction.get2DDataValue()]);
            switch(type)
            {
                case SINGLE:
                    shapes.add(LEFT_ARM_TOP[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_FRONT[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_BACK[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_BOTTOM[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_TOP[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_FRONT[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_BACK[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_BOTTOM[direction.get2DDataValue()]);
                    break;
                case LEFT:
                    shapes.add(LEFT_ARM_TOP[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_FRONT[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_BACK[direction.get2DDataValue()]);
                    shapes.add(LEFT_ARM_BOTTOM[direction.get2DDataValue()]);
                    shapes.add(LEFT_BACKREST[direction.get2DDataValue()]);
                    shapes.add(LEFT_BASE[direction.get2DDataValue()]);
                    shapes.add(LEFT_BACKBASE[direction.get2DDataValue()]);
                    shapes.add(LEFT_UNDERBASE[direction.get2DDataValue()]);
                    break;
                case RIGHT:
                    shapes.add(RIGHT_ARM_TOP[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_FRONT[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_BACK[direction.get2DDataValue()]);
                    shapes.add(RIGHT_ARM_BOTTOM[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BACKREST[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BASE[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BACKBASE[direction.get2DDataValue()]);
                    shapes.add(RIGHT_UNDERBASE[direction.get2DDataValue()]);
                    break;
                case MIDDLE:
                    shapes.add(LEFT_BACKREST[direction.get2DDataValue()]);
                    shapes.add(LEFT_BASE[direction.get2DDataValue()]);
                    shapes.add(LEFT_BACKBASE[direction.get2DDataValue()]);
                    shapes.add(LEFT_UNDERBASE[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BACKREST[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BASE[direction.get2DDataValue()]);
                    shapes.add(RIGHT_BACKBASE[direction.get2DDataValue()]);
                    shapes.add(RIGHT_UNDERBASE[direction.get2DDataValue()]);
                    break;

            }
            builder.put(state, VoxelShapeHelper.combineAll(shapes));
        }
        return builder.build();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context)
    {
        return SHAPES.get(state);
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state)
    {
        return SHAPES.get(state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState state = super.getStateForPlacement(context);
        return this.getSofaState(state, context.getLevel(), context.getClickedPos(), state.getValue(DIRECTION));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player playerEntity, BlockHitResult result)
    {
        if(!world.isClientSide())
        {
            return SeatEntity.create(world, pos, 0.4, playerEntity, state.getValue(DIRECTION));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos newPos, BlockState newState, RandomSource random)
    {
        return this.getSofaState(state, world, pos, state.getValue(DIRECTION));
    }

    private BlockState getSofaState(BlockState state, LevelReader world, BlockPos pos, Direction dir)
    {
        boolean left = isSofa(world, pos, dir.getCounterClockWise(), dir) || isSofa(world, pos, dir.getCounterClockWise(), dir.getCounterClockWise());
        boolean right = isSofa(world, pos, dir.getClockWise(), dir) || isSofa(world, pos, dir.getClockWise(), dir.getClockWise());

        if(left && right)
        {
            return state.setValue(TYPE, ModernSofaBlock.Type.MIDDLE);
        }
        else if(left)
        {
            return state.setValue(TYPE, ModernSofaBlock.Type.RIGHT);
        }
        else if(right)
        {
            return state.setValue(TYPE, ModernSofaBlock.Type.LEFT);
        }
        return state.setValue(TYPE, ModernSofaBlock.Type.SINGLE);
    }

    private boolean isSofa(LevelReader world, BlockPos source, Direction direction, Direction targetDirection)
    {
        BlockState state = world.getBlockState(source.relative(direction));
        if(state.getBlock() == this)
        {
            Direction sofaDirection = state.getValue(DIRECTION);
            return sofaDirection.equals(targetDirection);
        }
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(TYPE);
    }

    public enum Type implements StringRepresentable
    {
        SINGLE("single"),
        LEFT("left"),
        RIGHT("right"),
        MIDDLE("middle");

        private final String id;

        Type(String id)
        {
            this.id = id;
        }

        @Override
        public String getSerializedName()
        {
            return id;
        }

        @Override
        public String toString()
        {
            return id;
        }
    }

}