package net.somyk.guest.command;

import com.mojang.brigadier.context.CommandContext;
import de.maxhenkel.admiral.annotations.Command;
import de.maxhenkel.admiral.annotations.RequiresPermission;
import de.maxhenkel.admiral.annotations.RequiresPermissionLevel;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.somyk.guest.GuestMode;
import net.somyk.guest.util.ConfigManager;

import java.util.List;

import static net.somyk.guest.GuestMode.MOD_ID;
import static net.somyk.guest.GuestMode.modConfig;

public class ConfigCommand {

    @RequiresPermissionLevel(4)
    @RequiresPermission(MOD_ID + ".reload")
    @Command({MOD_ID, "reload"})
    public static void command(
            CommandContext<ServerCommandSource> context
    ) {
        modConfig = ConfigManager.load();
//        List<ServerPlayerEntity> guests = GuestMode.getGuestsOnline();
//        for(ServerPlayerEntity guest : guests){
//            guest.sendAbilitiesUpdate();
//        }
    }
}
