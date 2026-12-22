package com.nosiphus.furniture.tileentity;

import com.mrcrayfish.furniture.tileentity.KitchenSinkBlockEntity;
import com.nosiphus.furniture.core.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Author: MrCrayfish
 */
public class SinkBlockEntity extends KitchenSinkBlockEntity
{
    public SinkBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.SINK, pos, state);
    }
}
