package com.nosiphus.furniture.core;

import com.nosiphus.furniture.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Author: MrCrayfish
 */
public class ModSounds
{
    public static final SoundEvent BLOCK_MICROWAVE_FINISH = register("block.microwave.finish");
    public static final SoundEvent BLOCK_MICROWAVE_RUNNING = register("block.microwave.running");
    public static final SoundEvent BLOCK_SHOWER_RUNNING = register("block.shower.running");
    public static final SoundEvent BLOCK_TOILET_FART = register("block.toilet.fart");
    public static final SoundEvent BLOCK_TOILET_FLUSH = register("block.toilet.flush");

    public static void init() {}

    private static SoundEvent register(String name)
    {
        Identifier id = Reference.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
}
