package com.nosiphus.furniture.world.level.block.entity;

import com.nosiphus.furniture.world.level.block.LightSwitchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LightSwitchBlockEntity extends BlockEntity {

    public LightSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.LIGHT_SWITCH.get(), pos, state);
    }

    public void playSwitchSound(BlockState state, SoundEvent event) {
        Direction direction = state.getValue(LightSwitchBlock.DIRECTION);
        double x = this.worldPosition.getX() + 0.5D + (direction.getStepX() * 0.4D);
        double y = this.worldPosition.getY() + 0.5D;
        double z = this.worldPosition.getZ() + 0.5D + (direction.getStepZ() * 0.4D);
        this.level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

}
