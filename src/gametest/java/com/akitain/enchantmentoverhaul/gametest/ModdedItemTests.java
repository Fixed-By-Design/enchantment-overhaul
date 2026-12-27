package com.akitain.enchantmentoverhaul.gametest;

import com.akitain.enchantmentoverhaul.smithing.SmithingTemplates;
import com.akitain.enchantmentoverhaul.smithing.UpgradeType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public final class ModdedItemTests {

    private static final BlockPos TABLE = new BlockPos(4, 2, 4);

    @GameTest
    public void upgradeTagIsEnoughForTheSmithingTable(GameTestHelper h) {
        SmithingMenu menu = openTable(h);
        h.assertTrue(menu.getSlot(SmithingMenu.BASE_SLOT).mayPlace(new ItemStack(Items.STICK)), "a tagged item fits the base slot");
        ItemStack result = upgrade(menu, SmithingTemplates.HONING_TEMPLATE, Items.STICK, Items.DIAMOND);
        h.assertTrue(result.is(Items.STICK), "smithing gives " + result);
        h.assertValueEqual(UpgradeType.HONING.currentLevel(result), 4, "honing level");
        h.succeed();
    }

    @GameTest
    public void otherItemsAndUpgradesAreRefused(GameTestHelper h) {
        SmithingMenu menu = openTable(h);
        h.assertFalse(menu.getSlot(SmithingMenu.BASE_SLOT).mayPlace(new ItemStack(Items.BLAZE_ROD)), "an untagged item is refused");
        h.assertTrue(upgrade(menu, SmithingTemplates.HONING_TEMPLATE, Items.BLAZE_ROD, Items.DIAMOND).isEmpty(), "an untagged item is not upgraded");
        h.assertTrue(upgrade(menu, SmithingTemplates.WARDING_TEMPLATE, Items.STICK, Items.DIAMOND).isEmpty(), "a honable item cannot be warded");
        h.succeed();
    }

    @GameTest
    public void materialWithoutLevelGivesNothing(GameTestHelper h) {
        ItemStack result = upgrade(openTable(h), SmithingTemplates.GRINDING_TEMPLATE, Items.DIAMOND_PICKAXE, Items.EMERALD);
        h.assertTrue(result.isEmpty(), "an emerald gives " + result);
        h.succeed();
    }

    private static SmithingMenu openTable(GameTestHelper h) {
        h.setBlock(TABLE, Blocks.SMITHING_TABLE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        return new SmithingMenu(1, player.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(TABLE)));
    }

    private static ItemStack upgrade(SmithingMenu menu, Item template, Item base, Item material) {
        menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(new ItemStack(template));
        menu.getSlot(SmithingMenu.BASE_SLOT).set(new ItemStack(base));
        menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(new ItemStack(material));
        return menu.getSlot(SmithingMenu.RESULT_SLOT).getItem();
    }
}
