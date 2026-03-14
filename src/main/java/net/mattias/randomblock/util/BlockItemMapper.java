package net.mattias.randomblock.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

public class BlockItemMapper {

    public static ItemStack getMappedItem(ServerLevel level, Block block) {
        BlockItemSavedData data = BlockItemSavedData.get(level);

        if (!data.getMappings().containsKey(block)) {
            assignRandomItem(level, block);
        }
        Item item = data.getMappings().get(block);
        return item != null ? new ItemStack(item, 1) : ItemStack.EMPTY;
    }

    private static void assignRandomItem(ServerLevel level, Block block) {
        List<Item> items = BuiltInRegistries.ITEM.stream().toList();
        if (items.isEmpty()) return;

        RandomSource random = RandomSource.create();
        int randomIndex = random.nextInt(items.size());
        Item randomItem = items.get(randomIndex);

        BlockItemSavedData data = BlockItemSavedData.get(level);
        data.setMapping(block, randomItem);
    }
}
