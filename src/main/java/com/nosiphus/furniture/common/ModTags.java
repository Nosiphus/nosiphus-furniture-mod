package com.nosiphus.furniture.common;

import com.nosiphus.furniture.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Author: MrCrayfish
 */
public class ModTags
{
    public static class Items
    {
        public static final TagKey<Item> BEDROOM = tag("bedroom");
        public static final TagKey<Item> BATHROOM = tag("bathroom");
        public static final TagKey<Item> GENERAL = tag("general");
        public static final TagKey<Item> KITCHEN = tag("kitchen");
        public static final TagKey<Item> STORAGE = tag("storage");

        private static TagKey<Item> tag(String name)
        {
            return TagKey.create(Registries.ITEM, Reference.id(name));
        }
    }
}
