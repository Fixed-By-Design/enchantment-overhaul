package com.akitain.enchantmentoverhaul.gametest;

import com.akitain.enchantmentoverhaul.enchant.DisabledEnchantments;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public final class VillagerTradeTests {

    private static final List<String> EQUIPMENT_TRADES = List.of(
            "armorer/4/emerald_enchanted_diamond_leggings", "armorer/4/emerald_enchanted_diamond_boots",
            "armorer/5/emerald_enchanted_diamond_helmet", "armorer/5/emerald_enchanted_diamond_chestplate",
            "toolsmith/3/emerald_enchanted_iron_axe", "toolsmith/3/emerald_enchanted_iron_shovel", "toolsmith/3/emerald_enchanted_iron_pickaxe",
            "toolsmith/4/emerald_enchanted_diamond_axe", "toolsmith/4/emerald_enchanted_diamond_shovel", "toolsmith/5/emerald_enchanted_diamond_pickaxe",
            "weaponsmith/1/emerald_enchanted_iron_sword", "weaponsmith/4/emerald_enchanted_diamond_axe", "weaponsmith/5/emerald_enchanted_diamond_sword",
            "fletcher/4/emerald_enchanted_bow", "fletcher/5/emerald_enchanted_crossbow", "fisherman/3/emerald_enchanted_fishing_rod",
            "wandering_trader/emerald_enchanted_iron_pickaxe");

    @GameTest
    public void equipmentTradesSellOneAllowedLevelOneEnchantment(GameTestHelper h) {
        for (String trade : EQUIPMENT_TRADES) {
            for (int i = 0; i < 20; i++) {
                MerchantOffer offer = offer(h, trade);
                h.assertTrue(offer != null, trade + " makes an offer");
                assertAllowed(h, trade, offer.getResult());
            }
        }
        h.succeed();
    }

    private static void assertAllowed(GameTestHelper h, String trade, ItemStack sold) {
        ItemEnchantments enchantments = sold.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        h.assertValueEqual(enchantments.size(), 1, trade + " enchantment count");
        enchantments.entrySet().forEach(entry -> {
            h.assertValueEqual(entry.getIntValue(), 1, trade + " enchantment level");
            h.assertFalse(DisabledEnchantments.isDisabled(entry.getKey()) || entry.getKey().is(EnchantmentTags.CURSE), trade + " sells " + entry.getKey().getRegisteredName());
        });
    }

    private static MerchantOffer offer(GameTestHelper h, String trade) {
        LootParams params = new LootParams.Builder(h.getLevel())
                .withParameter(LootContextParams.ORIGIN, h.absoluteVec(Vec3.ZERO))
                .withParameter(LootContextParams.THIS_ENTITY, EntityType.VILLAGER.create(h.getLevel(), EntitySpawnReason.NATURAL))
                .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                .create(LootContextParamSets.VILLAGER_TRADE);
        return h.getLevel().registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE)
                .getOrThrow(ResourceKey.create(Registries.VILLAGER_TRADE, Identifier.withDefaultNamespace(trade))).value()
                .getOffer(new LootContext.Builder(params).create(Optional.empty()));
    }
}
