package net.mattias.randomblock.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class BlockItemSavedData extends SavedData {

    private static final String DATA_NAME = "randomblock_mappings";
    private final Map<Block, Item> blockItemMap = new HashMap<>();

    public static BlockItemSavedData create() {
        return new BlockItemSavedData();
    }

    public static BlockItemSavedData load(CompoundTag tag) {
        BlockItemSavedData data = new BlockItemSavedData();
        ListTag list = tag.getList("Mappings", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);

            String blockId = entry.getString("Block");
            String itemId = entry.getString("Item");

            Block block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(blockId)).orElse(null);
            Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(itemId)).orElse(null);

            if (block != null && item != null) {
                data.blockItemMap.put(block, item);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Block, Item> entry : blockItemMap.entrySet()) {
            CompoundTag mapping = new CompoundTag();
            mapping.putString("Block", BuiltInRegistries.BLOCK.getKey(entry.getKey()).toString());
            mapping.putString("Item", BuiltInRegistries.ITEM.getKey(entry.getValue()).toString());
            list.add(mapping);
        }
        tag.put("Mappings", list);
        return tag;
    }

    public Map<Block, Item> getMappings() {
        return blockItemMap;
    }

    public void setMapping(Block block, Item item) {
        blockItemMap.put(block, item);
        this.setDirty();
    }

    public static BlockItemSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                BlockItemSavedData::load,
                BlockItemSavedData::create,
                DATA_NAME
        );
    }
}
