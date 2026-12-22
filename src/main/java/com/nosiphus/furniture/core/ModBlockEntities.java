package com.nosiphus.furniture.core;

import com.nosiphus.furniture.Reference;
import com.nosiphus.furniture.block.OfficeChairBlock;
import com.nosiphus.furniture.tileentity.OfficeChairBlockEntity;
import com.nosiphus.furniture.block.SinkBlock;
import com.nosiphus.furniture.tileentity.SinkBlockEntity;
import com.nosiphus.furniture.block.ShowerHeadBlock;
import com.nosiphus.furniture.tileentity.ShowerHeadBlockEntity;
import com.mrcrayfish.furniture.block.BedsideCabinetBlock;
import com.mrcrayfish.furniture.block.CabinetBlock;
import com.mrcrayfish.furniture.block.KitchenDrawerBlock;
import com.mrcrayfish.furniture.block.KitchenSinkBlock;
import com.nosiphus.furniture.block.ModernDeskCabinetBlock;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Arrays;

/**
 * Author: MrCrayfish
 */
public class ModBlockEntities
{
    public static final BlockEntityType<OfficeChairBlockEntity> OFFICE_CHAIR = register("office_chair", OfficeChairBlockEntity::new, OfficeChairBlock.class);
    public static final BlockEntityType<SinkBlockEntity> SINK = register("sink", SinkBlockEntity::new, SinkBlock.class);
    public static final BlockEntityType<ShowerHeadBlockEntity> SHOWER_HEAD = register("shower_head", ShowerHeadBlockEntity::new, ShowerHeadBlock.class);

    public static void init()
    {
        // These blocks use the block entities of MrCrayfish's Furniture Mod
        extend(com.mrcrayfish.furniture.core.ModBlockEntities.CABINET, CabinetBlock.class);
        extend(com.mrcrayfish.furniture.core.ModBlockEntities.BEDSIDE_CABINET, BedsideCabinetBlock.class);
        extend(com.mrcrayfish.furniture.core.ModBlockEntities.DESK_CABINET, ModernDeskCabinetBlock.class);
        extend(com.mrcrayfish.furniture.core.ModBlockEntities.KITCHEN_DRAWER, KitchenDrawerBlock.class);
        extend(com.mrcrayfish.furniture.core.ModBlockEntities.KITCHEN_SINK, KitchenSinkBlock.class);
        FluidStorage.SIDED.registerForBlockEntity((sink, direction) -> sink.getTank(), SINK);
    }

    private static void extend(BlockEntityType<?> type, Class<? extends Block> blockType)
    {
        Arrays.stream(blocks(blockType)).forEach(type::addValidBlock);
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Class<? extends Block> blockType)
    {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reference.id(name), FabricBlockEntityTypeBuilder.<T>create(factory, blocks(blockType)).build());
    }

    private static Block[] blocks(Class<? extends Block> type)
    {
        return ModBlocks.items().stream().map(Block::byItem).filter(type::isInstance).toArray(Block[]::new);
    }
}
