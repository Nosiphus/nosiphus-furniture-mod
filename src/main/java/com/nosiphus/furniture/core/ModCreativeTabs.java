package com.nosiphus.furniture.core;

import com.nosiphus.furniture.Reference;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabs
{
    public static final CreativeModeTab MAIN = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Reference.id("creative_tab"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModBlocks.CHAIR_WHITE_MODERN))
                    .title(Component.translatable("itemGroup.nfm"))
                    .displayItems((parameters, output) -> ModBlocks.items().forEach(output::accept))
                    .build());

    public static void init() {}
}
