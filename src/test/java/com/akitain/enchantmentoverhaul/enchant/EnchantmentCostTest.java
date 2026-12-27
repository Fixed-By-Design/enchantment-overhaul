package com.akitain.enchantmentoverhaul.enchant;

import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnchantmentCostTest {

    private static final ResourceKey<Enchantment> MODDED = ResourceKey.create(Registries.ENCHANTMENT, Identifier.parse("test:modded"));

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void overrideReplacesReagentAmountsAndXp() {
        var costs = override(Enchantments.FORTUNE, """
                {"reagent": "minecraft:diamond", "amounts": [2, 6], "xp_levels": [3, 5]}""");
        assertSame(Items.DIAMOND, costs.reagent(Enchantments.FORTUNE));
        assertEquals(6, costs.reagentCost(Enchantments.FORTUNE, 2, 0));
        assertEquals(3, costs.reagentCost(Enchantments.FORTUNE, 2, 15));
        assertEquals(2, costs.reagentCost(Enchantments.FORTUNE, 2, 1, 15));
        assertEquals(5, costs.xpCost(Enchantments.FORTUNE, 2));
        assertEquals(2, costs.xpCost(Enchantments.FORTUNE, 2, 1));
    }

    @Test
    void levelsBeyondTheListContinueTheLastIncrement() {
        var costs = override(Enchantments.FORTUNE, """
                {"reagent": "minecraft:diamond", "amounts": [2, 6], "xp_levels": [3]}""");
        assertEquals(14, costs.baseReagentCost(Enchantments.FORTUNE, 4));
        assertEquals(12, costs.xpCost(Enchantments.FORTUNE, 4));
    }

    @Test
    void xpIsOptionalAndOtherEnchantmentsKeepTheirPrice() {
        var costs = override(MODDED, """
                {"reagent": "minecraft:echo_shard", "amounts": [1]}""");
        assertSame(Items.ECHO_SHARD, costs.reagent(MODDED));
        assertEquals(EnchantmentCosts.DEFAULTS.xpCost(MODDED, 3), costs.xpCost(MODDED, 3));
        assertSame(Items.EMERALD, costs.reagent(Enchantments.FORTUNE));
        assertEquals(36, costs.reagentCost(Enchantments.FORTUNE, 3, 0));
    }

    @Test
    void reagentSlotFollowsTheOverrides() {
        var costs = override(Enchantments.FORTUNE, """
                {"reagent": "minecraft:echo_shard", "amounts": [1]}""");
        assertTrue(costs.isReagent(Items.ECHO_SHARD));
        assertFalse(costs.isReagent(Items.EMERALD));
        assertTrue(costs.isReagent(Items.LAPIS_LAZULI));
        assertTrue(costs.isReagent(Items.GHAST_TEAR));
    }

    @Test
    void invalidFilesAreRejected() {
        for (String json : new String[] {
                """
                {"amounts": [1]}""",
                """
                {"reagent": "missing_mod:gem", "amounts": [1]}""",
                """
                {"reagent": "minecraft:air", "amounts": [1]}""",
                """
                {"reagent": "minecraft:diamond", "amounts": []}""",
                """
                {"reagent": "minecraft:diamond", "amounts": [0]}""",
                """
                {"reagent": "minecraft:diamond", "amounts": [4, 2]}""",
                """
                {"reagent": "minecraft:diamond", "amounts": [1], "xp_levels": [-1]}"""}) {
            assertTrue(parse(json).isError(), json);
        }
    }

    private static EnchantmentCosts override(ResourceKey<Enchantment> key, String json) {
        return new EnchantmentCosts(Map.of(key, parse(json).getOrThrow()));
    }

    private static DataResult<EnchantmentCost> parse(String json) {
        return EnchantmentCost.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json));
    }
}
