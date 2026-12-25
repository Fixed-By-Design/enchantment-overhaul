package com.akitain.enchantmentoverhaul.gametest;

import com.akitain.enchantmentoverhaul.smithing.UpgradeType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public final class NetheriteUpgradeTests {

    private static final BlockPos TABLE = new BlockPos(4, 2, 4);

    @GameTest
    public void upgradedToolsMatchToolsUpgradedAfterNetherite(GameTestHelper h) {
        assertOrderDoesNotMatter(h, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD, UpgradeType.HONING);
        assertOrderDoesNotMatter(h, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE, UpgradeType.GRINDING);
        assertOrderDoesNotMatter(h, Items.DIAMOND_AXE, Items.NETHERITE_AXE, UpgradeType.HONING, UpgradeType.GRINDING);
        assertOrderDoesNotMatter(h, Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE, UpgradeType.WARDING);
        assertOrderDoesNotMatter(h, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD);
        h.succeed();
    }

    private static void assertOrderDoesNotMatter(GameTestHelper h, Item diamond, Item netherite, UpgradeType... upgrades) {
        ItemStack before = upgraded(diamond, upgrades);
        ItemStack transformed = toNetherite(h, before);
        ItemStack expected = upgraded(netherite, upgrades);
        h.assertTrue(transformed.is(netherite), "smithing gives " + transformed);
        h.assertValueEqual(attributes(transformed), attributes(expected), "attributes of " + netherite);
        for (UpgradeType upgrade : UpgradeType.values()) {
            h.assertValueEqual(upgrade.currentLevel(transformed), upgrade.currentLevel(expected), upgrade + " level of " + netherite);
        }
    }

    private static ItemStack upgraded(Item item, UpgradeType... upgrades) {
        ItemStack stack = new ItemStack(item);
        for (UpgradeType upgrade : upgrades) upgrade.applyTo(stack, UpgradeType.MAX_LEVEL);
        return stack;
    }

    private static ItemStack toNetherite(GameTestHelper h, ItemStack base) {
        h.setBlock(TABLE, Blocks.SMITHING_TABLE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        SmithingMenu menu = new SmithingMenu(1, player.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(TABLE)));
        menu.getSlot(SmithingMenu.TEMPLATE_SLOT).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
        menu.getSlot(SmithingMenu.BASE_SLOT).set(base);
        menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.NETHERITE_INGOT));
        return menu.getSlot(SmithingMenu.RESULT_SLOT).getItem();
    }

    private static ItemAttributeModifiers attributes(ItemStack stack) {
        return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
    }
}
