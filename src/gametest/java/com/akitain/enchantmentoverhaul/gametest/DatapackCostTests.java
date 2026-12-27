package com.akitain.enchantmentoverhaul.gametest;

import com.akitain.enchantmentoverhaul.enchant.CatalogueData;
import com.akitain.enchantmentoverhaul.enchant.CatalogueMenu;
import com.akitain.enchantmentoverhaul.enchant.EnchantmentCostLoader;
import com.akitain.enchantmentoverhaul.enchant.EnchantmentCosts;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;

public final class DatapackCostTests {

    private static final BlockPos TABLE = new BlockPos(4, 2, 4);

    @GameTest
    public void datapackChoosesReagentAmountAndXp(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.experienceLevel = 10;
        CatalogueMenu menu = openCatalogue(h, player);

        menu.getSlot(CatalogueMenu.ITEM_SLOT).set(new ItemStack(Items.FISHING_ROD));
        h.assertFalse(menu.getSlot(CatalogueMenu.REAGENT_SLOT).mayPlace(new ItemStack(Items.TROPICAL_FISH)), "the old reagent does not fit the slot");
        h.assertFalse(selectLure(menu, player, Items.TROPICAL_FISH), "the old reagent cannot pay");
        h.assertTrue(menu.getSlot(CatalogueMenu.REAGENT_SLOT).mayPlace(new ItemStack(Items.AMETHYST_SHARD)), "the new reagent fits the slot");
        h.assertTrue(selectLure(menu, player, Items.AMETHYST_SHARD), "the new reagent pays");

        ItemStack rod = menu.getSlot(CatalogueMenu.RESULT_SLOT).getItem().copy();
        menu.getSlot(CatalogueMenu.RESULT_SLOT).onTake(player, rod);
        h.assertValueEqual(rod.getEnchantments().getLevel(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LURE)), 2, "Lure level");
        h.assertValueEqual(menu.getSlot(CatalogueMenu.REAGENT_SLOT).getItem().getCount(), 5, "amethyst left out of 10");
        h.assertValueEqual(player.experienceLevel, 6, "levels left out of 10");
        h.succeed();
    }

    @GameTest
    public void invalidCostFileKeepsTheDefault(GameTestHelper h) {
        EnchantmentCosts costs = h.getLevel().getServer().getOrThrow(EnchantmentCostLoader.COSTS);
        h.assertTrue(costs.overrides().containsKey(Enchantments.LURE), "valid files next to it are loaded");
        h.assertFalse(costs.overrides().containsKey(Enchantments.PUNCH), "decreasing prices are skipped");
        h.assertTrue(costs.reagent(Enchantments.PUNCH) == Items.SNOWBALL, "Punch keeps snowballs");
        h.succeed();
    }

    @GameTest
    public void costsReachTheClientUnchanged(GameTestHelper h) {
        CatalogueData sent = CatalogueMenu.provider(h.getLevel(), h.absolutePos(TABLE), Component.empty()).getScreenOpeningData(null);
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess());
        CatalogueData.STREAM_CODEC.encode(buffer, sent);
        h.assertValueEqual(CatalogueData.STREAM_CODEC.decode(buffer), sent, "catalogue data after a round trip");
        h.succeed();
    }

    private static CatalogueMenu openCatalogue(GameTestHelper h, Player player) {
        h.setBlock(TABLE, Blocks.ENCHANTING_TABLE);
        BlockPos shelf = TABLE.offset(-2, 0, 0);
        h.setBlock(shelf, Blocks.CHISELED_BOOKSHELF);
        ItemStack book = EnchantmentHelper.createBook(new EnchantmentInstance(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LURE), 1));
        h.getBlockEntity(shelf, ChiseledBookShelfBlockEntity.class).setItem(0, book);
        return (CatalogueMenu) CatalogueMenu.provider(h.getLevel(), h.absolutePos(TABLE), Component.empty()).createMenu(1, player.getInventory(), player);
    }

    private static boolean selectLure(CatalogueMenu menu, Player player, Item reagent) {
        menu.getSlot(CatalogueMenu.REAGENT_SLOT).set(new ItemStack(reagent, 10));
        return menu.clickMenuButton(player, CatalogueMenu.buttonId(0, 2));
    }
}
