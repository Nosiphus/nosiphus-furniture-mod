package com.nosiphus.furniture.tileentity;

import com.nosiphus.furniture.core.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class OfficeChairBlockEntity extends BlockEntity
{
    public OfficeChairBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.OFFICE_CHAIR, pos, state);
    }
}
