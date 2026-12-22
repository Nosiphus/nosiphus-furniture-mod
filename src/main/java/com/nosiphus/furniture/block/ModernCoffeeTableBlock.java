package com.nosiphus.furniture.block;

import com.google.common.collect.ImmutableMap;
import com.mrcrayfish.furniture.block.FurnitureWaterloggedBlock;
import com.mrcrayfish.furniture.util.VoxelShapeHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ModernCoffeeTableBlock extends FurnitureWaterloggedBlock {

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty TALL = BooleanProperty.create("tall");

    public final ImmutableMap<BlockState, VoxelShape> SHAPES;

    public ModernCoffeeTableBlock(Properties properties)
    {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(TALL, false));
        SHAPES = this.generateShapes(this.getStateDefinition().getPossibleStates());
    }

    private ImmutableMap<BlockState, VoxelShape> generateShapes(List<BlockState> states)
    {
        final VoxelShape TABLE_TOP_SHORT = Block.box(0.0, 6.0, 0.0, 16.0, 8.0, 16.0);
        final VoxelShape TABLE_TOP_TALL = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
        final VoxelShape LEG_SOUTH_EAST_TALL = Block.box(13.5, 0.0, 13.5, 15.0, 14.0, 15.0);
        final VoxelShape LEG_SOUTH_WEST_TALL = Block.box(1.0, 0.0, 13.5, 2.5, 14.0, 15.0);
        final VoxelShape LEG_NORTH_WEST_TALL = Block.box(1.0, 0.0, 1.0, 2.5, 14.0, 2.5);
        final VoxelShape LEG_NORTH_EAST_TALL = Block.box(13.5, 0.0, 1.0, 15.0, 14.0, 2.5);
        final VoxelShape LEG_SOUTH_EAST_SHORT = Block.box(13.5, 0.0, 13.5, 15.0, 6.0, 15.0);
        final VoxelShape LEG_SOUTH_WEST_SHORT = Block.box(1.0, 0.0, 13.5, 2.5, 6.0, 15.0);
        final VoxelShape LEG_NORTH_WEST_SHORT = Block.box(1.0, 0.0, 1.0, 2.5, 6.0, 2.5);
        final VoxelShape LEG_NORTH_EAST_SHORT = Block.box(13.5, 0.0, 1.0, 15.0, 6.0, 2.5);

        ImmutableMap.Builder<BlockState, VoxelShape> builder = new ImmutableMap.Builder<>();
        for(BlockState state : states)
        {
            boolean tall = state.getValue(TALL);
            boolean north = state.getValue(NORTH);
            boolean east = state.getValue(EAST);
            boolean south = state.getValue(SOUTH);
            boolean west = state.getValue(WEST);

            List<VoxelShape> shapes = new ArrayList<>();
            shapes.add(tall ? TABLE_TOP_TALL : TABLE_TOP_SHORT);
            if(!north && !west)
            {
                shapes.add(tall ? LEG_NORTH_WEST_TALL : LEG_NORTH_WEST_SHORT);
            }
            if(!north && !east)
            {
                shapes.add(tall ? LEG_NORTH_EAST_TALL : LEG_NORTH_EAST_SHORT);
            }
            if(!south && !west)
            {
                shapes.add(tall ? LEG_SOUTH_WEST_TALL : LEG_SOUTH_WEST_SHORT);
            }
            if(!south && !east)
            {
                shapes.add(tall ? LEG_SOUTH_EAST_TALL : LEG_SOUTH_EAST_SHORT);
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
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context)
    {
        return SHAPES.get(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos newPos, BlockState newState, RandomSource random)
    {
        boolean tall = state.getValue(TALL);
        boolean north = isCoffeeTable(world, pos, Direction.NORTH, tall);
        boolean east = isCoffeeTable(world, pos, Direction.EAST, tall);
        boolean south = isCoffeeTable(world, pos, Direction.SOUTH, tall);
        boolean west = isCoffeeTable(world, pos, Direction.WEST, tall);
        return state.setValue(NORTH, north).setValue(EAST, east).setValue(SOUTH, south).setValue(WEST, west);
    }

    private boolean isCoffeeTable(LevelReader world, BlockPos source, Direction direction, boolean tall)
    {
        BlockState state = world.getBlockState(source.relative(direction));
        return state.getBlock() == this && state.getValue(TALL) == tall;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockPos pos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(pos);
        if(state.getBlock() == this)
        {
            return state.setValue(TALL, true);
        }
        return super.getStateForPlacement(context);
    }

    //May be able to switch back in a future forge update
    /*@Override
    public BlockState getExtendedState(BlockState state, IBlockReader world, BlockPos pos)
    {
        boolean north = world.getBlockState(pos.north()).getBlock() == this;
        boolean east = world.getBlockState(pos.east()).getBlock() == this;
        boolean south = world.getBlockState(pos.south()).getBlock() == this;
        boolean west = world.getBlockState(pos.west()).getBlock() == this;
        return state.with(NORTH, north).with(EAST, east).with(SOUTH, south).with(WEST, west);
    }*/

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context)
    {
        ItemStack stack = context.getItemInHand();
        return !state.getValue(TALL) && stack.getItem() == this.asItem();
    }

    //May be able to switch back in a future forge update
    /*@Override
    public BlockState getExtendedState(BlockState state, IBlockReader world, BlockPos pos)
    {
        boolean north = world.getBlockState(pos.north()).getBlock() == this;
        boolean east = world.getBlockState(pos.east()).getBlock() == this;
        boolean south = world.getBlockState(pos.south()).getBlock() == this;
        boolean west = world.getBlockState(pos.west()).getBlock() == this;
        return state.with(NORTH, north).with(EAST, east).with(SOUTH, south).with(WEST, west);
    }*/

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(NORTH);
        builder.add(EAST);
        builder.add(SOUTH);
        builder.add(WEST);
        builder.add(TALL);
    }
}