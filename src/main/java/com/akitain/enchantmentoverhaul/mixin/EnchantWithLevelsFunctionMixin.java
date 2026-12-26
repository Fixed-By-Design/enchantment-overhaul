package com.akitain.enchantmentoverhaul.mixin;

import com.akitain.enchantmentoverhaul.loot.LootEnchanter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantWithLevelsFunction.class)
public class EnchantWithLevelsFunctionMixin {

    // Only villager trades set this flag, and they discard any offer that comes out unenchanted.
    @Shadow
    @Final
    private boolean includeAdditionalCostComponent;

    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void replaceVanillaEnchanting(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (this.includeAdditionalCostComponent) LootEnchanter.enchantOnce(stack, context);
        cir.setReturnValue(stack);
    }
}
