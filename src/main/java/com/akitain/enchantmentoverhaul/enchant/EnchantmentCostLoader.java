package com.akitain.enchantmentoverhaul.enchant;

import com.akitain.enchantmentoverhaul.EnchantmentOverhaul;
import com.mojang.serialization.JsonOps;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.resource.v1.DataResourceLoader;
import net.fabricmc.fabric.api.resource.v1.DataResourceStore;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

public final class EnchantmentCostLoader extends SimpleReloadListener<EnchantmentCosts> {

    public static final DataResourceStore.Key<EnchantmentCosts> COSTS = new DataResourceStore.Key<>();
    private static final Identifier ID = Identifier.fromNamespaceAndPath(EnchantmentOverhaul.MOD_ID, "enchantment_cost");
    private static final FileToIdConverter FILES = FileToIdConverter.json(EnchantmentOverhaul.MOD_ID + "/enchantment_cost");

    private EnchantmentCostLoader() {}

    public static void register() {
        DataResourceLoader.get().registerReloadListener(ID, new EnchantmentCostLoader());
    }

    @Override
    protected EnchantmentCosts prepare(SharedState state) {
        Map<Identifier, EnchantmentCost> files = new HashMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(state.resourceManager(), FILES, JsonOps.INSTANCE, EnchantmentCost.CODEC, files);
        return new EnchantmentCosts(files.entrySet().stream().collect(Collectors.toMap(
                file -> ResourceKey.create(Registries.ENCHANTMENT, file.getKey()), Map.Entry::getValue)));
    }

    @Override
    protected void apply(EnchantmentCosts costs, SharedState state) {
        state.get(DataResourceLoader.DATA_RESOURCE_STORE_KEY).put(COSTS, costs);
    }
}
