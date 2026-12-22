package com.nosiphus.furniture.tileentity;

import com.nosiphus.furniture.core.ModBlockEntities;
import com.nosiphus.furniture.core.ModParticles;
import com.nosiphus.furniture.core.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ShowerHeadBlockEntity extends BlockEntity
{
    private int timer = 20;

    public ShowerHeadBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.SHOWER_HEAD, pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ShowerHeadBlockEntity shower)
    {
        double posX = pos.getX() + 0.35D + (level.getRandom().nextDouble() / 3);
        double posZ = pos.getZ() + 0.35D + (level.getRandom().nextDouble() / 3);
        level.addParticle(ModParticles.SHOWER_PARTICLE, posX, pos.getY(), posZ, 0.0D, 0.0D, 0.0D);
    }

    /** Washes away the effects and the fire of the players below. */
    public static void serverTick(Level level, BlockPos pos, BlockState state, ShowerHeadBlockEntity shower)
    {
        if(shower.timer % 5 == 0)
        {
            for(Player player : level.getEntitiesOfClass(Player.class, new AABB(pos.below())))
            {
                player.removeAllEffects();
                player.clearFire();
            }
        }
        if(shower.timer >= 20)
        {
            level.playSound(null, pos, ModSounds.BLOCK_SHOWER_RUNNING, SoundSource.BLOCKS, 0.75F, 1.0F);
            shower.timer = 0;
        }
        shower.timer++;
    }
}
