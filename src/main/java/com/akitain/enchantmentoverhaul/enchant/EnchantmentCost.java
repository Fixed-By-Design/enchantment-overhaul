package com.akitain.enchantmentoverhaul.enchant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

// Prices are cumulative from an unenchanted item, one entry per level.
public record EnchantmentCost(Item reagent, List<Integer> amounts, Optional<List<Integer>> xpLevels) {

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Integer>> PRICES_STREAM_CODEC =
            ByteBufCodecs.VAR_INT.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list());

    public static final Codec<EnchantmentCost> CODEC = RecordCodecBuilder.<EnchantmentCost>create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("reagent").forGetter(EnchantmentCost::reagent),
            prices(ExtraCodecs.POSITIVE_INT).fieldOf("amounts").forGetter(EnchantmentCost::amounts),
            prices(ExtraCodecs.NON_NEGATIVE_INT).optionalFieldOf("xp_levels").forGetter(EnchantmentCost::xpLevels)
    ).apply(instance, EnchantmentCost::new)).validate(cost -> cost.reagent() == Items.AIR
            ? DataResult.error(() -> "The reagent cannot be air")
            : DataResult.success(cost));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentCost> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM),
            EnchantmentCost::reagent,
            PRICES_STREAM_CODEC,
            EnchantmentCost::amounts,
            ByteBufCodecs.optional(PRICES_STREAM_CODEC),
            EnchantmentCost::xpLevels,
            EnchantmentCost::new
    );

    private static Codec<List<Integer>> prices(Codec<Integer> price) {
        return ExtraCodecs.nonEmptyList(price.listOf()).validate(prices ->
                IntStream.range(1, prices.size()).allMatch(level -> prices.get(level) >= prices.get(level - 1))
                        ? DataResult.success(prices)
                        : DataResult.error(() -> "Cumulative prices cannot decrease: " + prices));
    }

    public int amount(int level) {
        return priceAt(this.amounts, level);
    }

    public Optional<Integer> xp(int level) {
        return this.xpLevels.map(prices -> priceAt(prices, level));
    }

    private static int priceAt(List<Integer> prices, int level) {
        if (level <= 0) return 0;
        int size = prices.size();
        if (level <= size) return prices.get(level - 1);
        // Datapacks can raise vanilla max levels. Continue the final increment
        // instead of making those extra levels free or charging less than before.
        int last = prices.get(size - 1);
        int increment = size > 1 ? last - prices.get(size - 2) : last;
        return last + (level - size) * increment;
    }
}
