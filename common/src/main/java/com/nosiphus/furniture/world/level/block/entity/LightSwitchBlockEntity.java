package com.nosiphus.furniture.world.level.block.entity;

import com.nosiphus.furniture.world.level.block.LightSwitchBlock;
import com.nosiphus.furniture.world.level.block.LightSwitchControllableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class LightSwitchBlockEntity extends BlockEntity {

    private final Set<BlockPos> linkedDevices = new HashSet<>();

    public LightSwitchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.LIGHT_SWITCH.get(), pos, state);
    }

    public boolean toggleLinkedDevice(BlockPos pos) {
        BlockPos immutable = pos.immutable();
        boolean added;
        if (this.linkedDevices.contains(immutable)) {
            this.linkedDevices.remove(immutable);
            added = false;
        } else {
            this.linkedDevices.add(immutable);
            added = true;
        }
        this.markUpdated();
        return added;
    }

    public Set<BlockPos> getLinkedDevices() {
        return this.linkedDevices;
    }

    public void updateLinkedDevices(boolean powered) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }

        boolean changed = false;
        Iterator<BlockPos> iterator = this.linkedDevices.iterator();

        while (iterator.hasNext()) {
            BlockPos targetPos = iterator.next();

            if (!this.level.isLoaded(targetPos)) {
                continue;
            }

            BlockState targetState = this.level.getBlockState(targetPos);
            if (targetState.getBlock() instanceof LightSwitchControllableBlock controllable) {
                controllable.setPowered(this.level, targetPos, targetState, powered);
            } else {
                iterator.remove();
                changed = true;
            }
        }

        if (changed) {
            this.markUpdated();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (BlockPos pos : this.linkedDevices) {
            list.add(NbtUtils.writeBlockPos(pos));
        }
        tag.put("LinkedDevices", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.linkedDevices.clear();
        if (tag.contains("LinkedDevices", Tag.TAG_LIST)) {
            ListTag list = tag.getList("LinkedDevices", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                this.linkedDevices.add(NbtUtils.readBlockPos(list.getCompound(i)));
            }
        }
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public void playSwitchSound(BlockState state, SoundEvent event) {
        Direction direction = state.getValue(LightSwitchBlock.DIRECTION).getOpposite();
        double x = this.worldPosition.getX() + 0.5D + (direction.getStepX() * 0.4D);
        double y = this.worldPosition.getY() + 0.5D;
        double z = this.worldPosition.getZ() + 0.5D + (direction.getStepZ() * 0.4D);
        this.level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

}
