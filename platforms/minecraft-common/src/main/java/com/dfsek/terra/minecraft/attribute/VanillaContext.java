package com.dfsek.terra.minecraft.attribute;

import com.mojang.serialization.JavaOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;


public record VanillaContext(RegistryOps<Object> ops, HolderGetter<DimensionType> dimensionTypes,
                             HolderGetter<NoiseGeneratorSettings> noiseSettings, HolderGetter<Biome> biomes,
                             Function<ResourceKey<Biome>, @Nullable ResourceKey<VillagerType>> villagerTypes,
                             Function<Biome, Biome.ClimateSettings> climateSettings) {
    public static VanillaContext of(HolderLookup.Provider registries,
                                    Function<ResourceKey<Biome>, @Nullable ResourceKey<VillagerType>> villagerTypes) {
        return of(registries, villagerTypes, biome -> biome.climateSettings);
    }

    public static VanillaContext of(HolderLookup.Provider registries,
                                    Function<ResourceKey<Biome>, @Nullable ResourceKey<VillagerType>> villagerTypes,
                                    Function<Biome, Biome.ClimateSettings> climateSettings) {
        return new VanillaContext(registries.createSerializationContext(JavaOps.INSTANCE),
                                  registries.lookupOrThrow(Registries.DIMENSION_TYPE),
                                  registries.lookupOrThrow(Registries.NOISE_SETTINGS),
                                  registries.lookupOrThrow(Registries.BIOME),
                                  villagerTypes,
                                  climateSettings);
    }

    /**
     * {@code context} must be the list vanilla's loader received: until the load finishes, only it has the static registries'
     * new tags.
     */
    public static VanillaContext ofLoad(List<? extends WritableRegistry<?>> loaded, List<? extends HolderLookup.RegistryLookup<?>> context,
                                        Function<ResourceKey<Biome>, @Nullable ResourceKey<VillagerType>> villagerTypes) {
        return ofLoad(loaded, context, villagerTypes, biome -> biome.climateSettings);
    }

    public static VanillaContext ofLoad(List<? extends WritableRegistry<?>> loaded, List<? extends HolderLookup.RegistryLookup<?>> context,
                                        Function<ResourceKey<Biome>, @Nullable ResourceKey<VillagerType>> villagerTypes,
                                        Function<Biome, Biome.ClimateSettings> climateSettings) {
        Map<ResourceKey<?>, RegistryOps.RegistryInfo<?>> infos = new HashMap<>();
        // Vanilla's order: the context first, then the registries being loaded over it.
        for(HolderLookup.RegistryLookup<?> lookup : context) infos.put(lookup.key(), contextInfo(lookup));
        for(WritableRegistry<?> registry : loaded) infos.put(registry.key(), loadInfo(registry));
        RegistryOps.RegistryInfoLookup lookup = new RegistryOps.RegistryInfoLookup() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> Optional<RegistryOps.RegistryInfo<T>> lookup(ResourceKey<? extends Registry<? extends T>> key) {
                return Optional.ofNullable((RegistryOps.RegistryInfo<T>) infos.get(key));
            }
        };
        return new VanillaContext(RegistryOps.create(JavaOps.INSTANCE, lookup),
                                  loadedGetter(lookup, Registries.DIMENSION_TYPE),
                                  loadedGetter(lookup, Registries.NOISE_SETTINGS),
                                  loadedGetter(lookup, Registries.BIOME),
                                  villagerTypes,
                                  climateSettings);
    }

    @SuppressWarnings("unchecked")
    private static <T> RegistryOps.RegistryInfo<T> contextInfo(HolderLookup.RegistryLookup<T> lookup) {
        Registry<?> builtIn = BuiltInRegistries.REGISTRY.getValue(lookup.key().identifier());
        HolderOwner<T> owner = builtIn != null ? (HolderOwner<T>) builtIn : lookup;
        return new RegistryOps.RegistryInfo<>(owner, lookup, lookup.registryLifecycle());
    }

    // The registration lookup makes a holder for any key, and an unbound one fails Registry.freeze() for the whole load.
    private static <T> RegistryOps.RegistryInfo<T> loadInfo(WritableRegistry<T> registry) {
        HolderGetter<T> registration = registry.createRegistrationLookup();
        HolderGetter<T> getter = new HolderGetter<>() {
            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> key) {
                return registry.get(key.identifier());
            }

            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> key) {
                return registration.get(key);
            }
        };
        return new RegistryOps.RegistryInfo<>(registry, getter, registry.registryLifecycle());
    }

    private static <T> HolderGetter<T> loadedGetter(RegistryOps.RegistryInfoLookup lookup, ResourceKey<? extends Registry<T>> key) {
        return lookup.<T>lookup(key)
            .orElseThrow(() -> new IllegalArgumentException("registry " + key.identifier() + " is not loaded"))
            .getter();
    }
}
