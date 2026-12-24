package com.nosiphus.furniture.integration.everycomp;

import com.nosiphus.furniture.NosiphusFurnitureMod;
import com.nosiphus.furniture.tags.ModBlockTags;
import com.nosiphus.furniture.tags.ModItemTags;
import com.nosiphus.furniture.world.level.block.*;
import com.nosiphus.furniture.world.level.block.entity.ModBlockEntityTypes;
import net.mehvahdjukaar.every_compat.api.RenderLayer;
import net.mehvahdjukaar.every_compat.api.SimpleEntrySet;
import net.mehvahdjukaar.every_compat.api.SimpleModule;
import net.mehvahdjukaar.every_compat.dynamicpack.ClientDynamicResourcesHandler;
import net.mehvahdjukaar.moonlight.api.events.AfterLanguageLoadEvent;
import net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodTypes;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Objects;

public class EveryCompatModule extends SimpleModule {

    public final SimpleEntrySet<WoodType, Block> choppingBoards;
    public final SimpleEntrySet<WoodType, Block> doorBells;
    public final SimpleEntrySet<WoodType, Block> strippedDoorBells;
    public final SimpleEntrySet<WoodType, Block> outdoorTables;
    public final SimpleEntrySet<WoodType, Block> strippedOutdoorTables;
    public final SimpleEntrySet<WoodType, Block> waterTanks;

    public EveryCompatModule(String modId) {
        super(modId, NosiphusFurnitureMod.MOD_ID);
        ResourceLocation tab = modRes(NosiphusFurnitureMod.MOD_ID);

        choppingBoards = SimpleEntrySet.builder(WoodType.class, "chopping_board",
                        ModBlocks.OAK_CHOPPING_BOARD, () -> VanillaWoodTypes.OAK,
                        w -> new ChoppingBoardBlock(Utils.copyPropertySafe(w.planks))
                )
                .requiresChildren("slab")
                .addTile(ModBlockEntityTypes.CHOPPING_BOARD)
                .addTag(ModBlockTags.CHOPPING_BOARDS, Registries.BLOCK)
                .addTag(ModItemTags.CHOPPING_BOARDS, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .build();
        this.addEntry(choppingBoards);

        doorBells = SimpleEntrySet.builder(WoodType.class, "door_bell",
                        ModBlocks.OAK_DOOR_BELL, () -> VanillaWoodTypes.OAK,
                        w -> new DoorBellBlock(Utils.copyPropertySafe(w.log).noOcclusion())
                )
                .addTag(ModBlockTags.DOOR_BELLS, Registries.BLOCK)
                .addTag(ModItemTags.DOOR_BELLS, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .build();
        this.addEntry(doorBells);

        strippedDoorBells = SimpleEntrySet.builder(WoodType.class, "door_bell", "stripped",
                        ModBlocks.STRIPPED_OAK_DOOR_BELL, () -> VanillaWoodTypes.OAK,
                        w -> new DoorBellBlock(Utils.copyPropertySafe(Objects.requireNonNull(w.getBlockOfThis("stripped_log"))).noOcclusion())
                )
                .requiresChildren("stripped_log")
                .addTag(ModBlockTags.DOOR_BELLS, Registries.BLOCK)
                .addTag(ModItemTags.DOOR_BELLS, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .build();
        this.addEntry(strippedDoorBells);

        outdoorTables = SimpleEntrySet.builder(WoodType.class, "outdoor_table",
                        ModBlocks.OAK_OUTDOOR_TABLE, () -> VanillaWoodTypes.OAK,
                        w -> new OutdoorTableBlock(Utils.copyPropertySafe(w.log)))
                .addTag(ModBlockTags.OUTDOOR_TABLES, Registries.BLOCK)
                .addTag(ModItemTags.OUTDOOR_TABLES, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .setRenderType(RenderLayer.TRANSLUCENT)
                .build();
        this.addEntry(outdoorTables);

        strippedOutdoorTables = SimpleEntrySet.builder(WoodType.class, "outdoor_table", "stripped",
                        ModBlocks.STRIPPED_OAK_OUTDOOR_TABLE, () -> VanillaWoodTypes.OAK,
                        w -> new OutdoorTableBlock(Utils.copyPropertySafe(w.log)))
                .requiresChildren("stripped_log")
                .addTag(ModBlockTags.OUTDOOR_TABLES, Registries.BLOCK)
                .addTag(ModItemTags.OUTDOOR_TABLES, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .setRenderType(RenderLayer.TRANSLUCENT)
                .build();
        this.addEntry(strippedOutdoorTables);

        waterTanks = SimpleEntrySet.builder(WoodType.class, "water_tank",
                        ModBlocks.OAK_WATER_TANK, () -> VanillaWoodTypes.OAK,
                        w -> new WaterTankBlock(Utils.copyPropertySafe(Blocks.CAULDRON).noOcclusion())
                )
                .addTile(getModTile("water_tank"))
                .addTag(ModBlockTags.WATER_TANKS, Registries.BLOCK)
                .addTag(ModItemTags.WATER_TANKS, Registries.ITEM)
                .setTabKey(tab)
                .defaultRecipe()
                .build();
        this.addEntry(waterTanks);

    }

    @Override
    public void addTranslations(ClientDynamicResourcesHandler handler, AfterLanguageLoadEvent lang) {
        super.addTranslations(handler, lang);

        outdoorTables.blocks.forEach((wood, block) -> {
            String desc = block.getDescriptionId();
            if (lang.getEntry(desc) == null) {
                String woodName = lang.getEntry(wood.getTranslationKey());
                if (woodName == null) {
                    woodName = wood.getReadableName();
                }
                lang.addEntry(desc, woodName + " Outdoor Table");
            }
        });

        strippedOutdoorTables.blocks.forEach((wood, block) -> {
            String desc = block.getDescriptionId();
            if (lang.getEntry(desc) == null) {
                String woodName = lang.getEntry(wood.getTranslationKey());
                if (woodName == null) {
                    woodName = wood.getReadableName();
                }
                lang.addEntry(desc, "Stripped " + woodName + " Outdoor Table");
            }
        });
    }

}