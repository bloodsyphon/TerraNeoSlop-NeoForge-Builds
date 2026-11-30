package com.dfsek.terra.mod.util;

import net.minecraft.world.dimension.DimensionType;

import com.dfsek.terra.mod.ModPlatform;
import com.dfsek.terra.mod.config.VanillaWorldProperties;


public class DimensionUtil {
    public static DimensionType createDimension(VanillaWorldProperties vanillaWorldProperties, DimensionType defaultDimension,
                                                ModPlatform platform) {
        // In Minecraft 1.21.11, DimensionType properties moved to Environment Attributes; preserve defaultDimension until migrated.
        return defaultDimension;
    }
}
