package com.nosiphus.furniture.client;

import com.mrcrayfish.furniture.client.event.CreativeScreenEvents;
import com.mrcrayfish.furniture.client.renderer.tileentity.KitchenSinkBlockEntityRenderer;
import com.nosiphus.furniture.common.ModTags;
import com.nosiphus.furniture.core.ModBlockEntities;
import com.nosiphus.furniture.core.ModBlocks;
import com.nosiphus.furniture.core.ModCreativeTabs;
import com.nosiphus.furniture.core.ModParticles;
import com.nosiphus.furniture.particles.ShowerParticle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ClientHandler implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        BlockEntityRenderers.register(ModBlockEntities.SINK, context -> new KitchenSinkBlockEntityRenderer(new AABB(2, 12, 2, 12, 15, 14)));
        ParticleProviderRegistry.getInstance().register(ModParticles.SHOWER_PARTICLE, ShowerParticle.Factory::new);
        CreativeScreenEvents.register(ModCreativeTabs.MAIN, ModBlocks.items(), () -> List.of(
                new CreativeScreenEvents.TagFilter(ModTags.Items.GENERAL, new ItemStack(ModBlocks.CHAIR_WHITE_MODERN)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.STORAGE, new ItemStack(ModBlocks.CABINET_WHITE_MODERN)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.BEDROOM, new ItemStack(ModBlocks.DESK_WHITE_MODERN)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.KITCHEN, new ItemStack(ModBlocks.KITCHEN_COUNTER_WHITE_MODERN)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.BATHROOM, new ItemStack(ModBlocks.TOILET_LIGHT))));
    }
}
