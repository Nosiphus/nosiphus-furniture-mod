package com.nosiphus.furniture;

import com.nosiphus.furniture.core.ModBlockEntities;
import com.nosiphus.furniture.core.ModBlocks;
import com.nosiphus.furniture.core.ModCreativeTabs;
import com.nosiphus.furniture.core.ModParticles;
import com.nosiphus.furniture.core.ModSounds;
import net.fabricmc.api.ModInitializer;

public class NosiphusFurnitureMod implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        ModSounds.init();
        ModParticles.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModCreativeTabs.init();
    }
}
