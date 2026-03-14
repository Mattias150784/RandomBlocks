package net.mattias.randomblock.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.mattias.randomblock.util.BlockItemSavedData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class RandomizeBlocksCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("randomizeblocks")
                .requires(source -> source.hasPermission(2)) // OP only
                .executes(context -> {
                    CommandSourceStack source = context.getSource();
                    ServerLevel level = source.getLevel();

                    BlockItemSavedData data = BlockItemSavedData.get(level);
                    data.getMappings().clear();
                    data.setDirty();

                    source.sendSuccess(
                            () -> Component.literal("Block drops have been randomized!"),
                            true
                    );

                    return 1;
                }));
    }
}
