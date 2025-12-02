package net.somyk.guest.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.maxhenkel.admiral.annotations.Command;
import de.maxhenkel.admiral.annotations.Name;
import de.maxhenkel.admiral.annotations.RequiresPermission;
import de.maxhenkel.admiral.annotations.RequiresPermissionLevel;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.somyk.guest.util.ConfigManager;

import static net.somyk.guest.GuestMode.*;

public class GuestStatusCommand {

    @Command("updateGuestStatus")
    public static void command(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {
        ServerPlayerEntity serverPlayer = context.getSource().getPlayerOrThrow();
        updateGuestStatus(serverPlayer);
    }

    @RequiresPermissionLevel(4)
    @RequiresPermission(MOD_ID + ".update_other")
    @Command("updateGuestStatus")
    public static void command1(
            CommandContext<ServerCommandSource> context,
            @Name("player") ServerPlayerEntity player
    ) {
        updateGuestStatus(player);
    }
}
