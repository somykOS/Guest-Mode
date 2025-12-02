package net.somyk.guest.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.maxhenkel.admiral.annotations.Command;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static net.somyk.guest.GuestMode.*;

public class RespawnCommand {

    @Command("respawn")
    public static void command(
            CommandContext<ServerCommandSource> context
    ) throws CommandSyntaxException {
        ServerPlayerEntity serverPlayer = context.getSource().getPlayerOrThrow();
        if(isGuest(serverPlayer)) respawnGuest(serverPlayer);
        else serverPlayer.sendMessage(Text.translatable(modConfig.getRespawnCommandFailedMessage()).formatted(Formatting.RED));
    }
}
