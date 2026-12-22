package com.nosiphus.furniture.core;

import com.nosiphus.furniture.Reference;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles
{
    public static final SimpleParticleType SHOWER_PARTICLE = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Reference.id("shower_particle"), FabricParticleTypes.simple(true));

    public static void init() {}
}
