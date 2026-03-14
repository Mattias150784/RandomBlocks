package net.mattias.randomblock.event;

import net.mattias.randomblock.util.BlockItemMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "randomblock", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RandomBlockEventHandler {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Player player = event.getPlayer();
        if (player == null) return;

        BlockPos clickedPos = event.getPos();
        BlockState clickedState = event.getState();

        BlockPos primaryPos = clickedPos;
        BlockState primaryState = clickedState;

        if (clickedState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                && clickedState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {

            primaryPos = clickedPos.below();
            primaryState = level.getBlockState(primaryPos);
        }

        if (clickedState.hasProperty(BlockStateProperties.BED_PART)
                && clickedState.getValue(BlockStateProperties.BED_PART) == BedPart.HEAD) {

            Direction facing = clickedState.getValue(BlockStateProperties.HORIZONTAL_FACING);
            primaryPos = clickedPos.relative(facing.getOpposite());
            primaryState = level.getBlockState(primaryPos);
        }

        if (primaryState.isAir()) return;

        Block primaryBlock = primaryState.getBlock();
        ItemStack drop = BlockItemMapper.getMappedItem(level, primaryBlock);

        if (drop.isEmpty()) return;

        event.setCanceled(true);
        removePairedBlock(level, primaryPos, primaryState);

        Block.popResource(level, clickedPos, drop.copy());
    }

    private static void removePairedBlock(ServerLevel level, BlockPos primaryPos, BlockState primaryState) {

        if (primaryState.getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
            Direction facing = primaryState.getValue(BlockStateProperties.HORIZONTAL_FACING);
            BlockPos headPos = primaryPos.relative(facing);

            int silentRemovalFlags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

            level.setBlock(primaryPos, Blocks.AIR.defaultBlockState(), silentRemovalFlags);
            if (level.getBlockState(headPos).is(primaryState.getBlock())) {
                level.setBlock(headPos, Blocks.AIR.defaultBlockState(), silentRemovalFlags);
            }

            level.updateNeighborsAt(primaryPos, Blocks.AIR);
            level.updateNeighborsAt(headPos, Blocks.AIR);
            return;
        }
        int updateNeighborsAndSuppressDrops = Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS;

        level.setBlock(primaryPos, Blocks.AIR.defaultBlockState(), updateNeighborsAndSuppressDrops);

        if (primaryState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            BlockPos upperPos = primaryPos.above();
            if (level.getBlockState(upperPos).is(primaryState.getBlock())) {
                level.setBlock(upperPos, Blocks.AIR.defaultBlockState(), updateNeighborsAndSuppressDrops);
            }
        }
    }
}