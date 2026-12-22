package com.nosiphus.furniture;

import net.minecraft.resources.Identifier;

public class Reference
{
    public static final String MOD_ID = "nfm";

    public static Identifier id(String name)
    {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }
}
