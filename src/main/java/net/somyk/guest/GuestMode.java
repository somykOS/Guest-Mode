package net.somyk.guest;

import de.maxhenkel.admiral.MinecraftAdmiral;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.Whitelist;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.world.TeleportTarget;
import net.somyk.guest.command.ConfigCommand;
import net.somyk.guest.command.GuestStatusCommand;
import net.somyk.guest.command.RespawnCommand;
import net.somyk.guest.util.ConfigManager;
import net.somyk.guest.util.IServerPlayerEntity;
import net.somyk.guest.util.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class GuestMode implements ModInitializer {
	public static final String MOD_ID = "guest_mode";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ModConfig modConfig;
    public static MinecraftServer server;
    public static PlayerManager playerManager;
    public static Whitelist whitelist;

    public static final Predicate<Entity> EXCEPT_GUEST = entity -> !isGuest(entity);
    public static final Predicate<Entity> EXCEPT_SPECTATORS_OR_GUESTS = EntityPredicates.EXCEPT_SPECTATOR.or(EXCEPT_GUEST);

	@Override
	public void onInitialize() {
        modConfig = ConfigManager.load();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                MinecraftAdmiral.builder(dispatcher, registryAccess)
                        .addCommandClasses(ConfigCommand.class, GuestStatusCommand.class, RespawnCommand.class)
                        .setPermissionManager((source, permission) -> Permissions.check(source, permission, 4))
                        .build());

        ServerLifecycleEvents.SERVER_STARTED.register(minecraftServer -> {
            server = minecraftServer;
            playerManager = server.getPlayerManager();
            whitelist = playerManager.getWhitelist();
        });

        ServerPlayerEvents.JOIN.register((GuestMode::updateGuestStatus));
	}

    public static boolean isGuest(Entity entity) {
        if(!(entity instanceof ServerPlayerEntity serverPlayer)) return false;
        return ((IServerPlayerEntity) serverPlayer).guestMode$getGuestStatus();
    }

    public static boolean isGuestNow(Entity entity) {
        boolean isGuest = false;
        if(!(entity instanceof ServerPlayerEntity playerEntity)) return isGuest;
        if(modConfig.isNonWhitelistedAreGuests()) isGuest = !whitelist.isAllowed(playerEntity.getGameProfile());
        else if(Permissions.check(playerEntity, modConfig.getGuestPermission())) isGuest = true;
        return isGuest;
    }

    public static void updateGuestStatus(ServerPlayerEntity serverPlayer){
        if(server.getForcedGameMode() == GameMode.ADVENTURE) return;
        boolean guestStatus = ((IServerPlayerEntity) serverPlayer).guestMode$getGuestStatus();

        if (isGuestNow(serverPlayer)) {
            if(!guestStatus) ((IServerPlayerEntity) serverPlayer).guestMode$setGuestStatus(true);
            serverPlayer.changeGameMode(GameMode.ADVENTURE);
        }
        else if (guestStatus) {
            ((IServerPlayerEntity) serverPlayer).guestMode$setGuestStatus(false);
            serverPlayer.changeGameMode(server.getDefaultGameMode());

            if(modConfig.isRespawnAfterStatusChange() && serverPlayer.getInventory().isEmpty()) {
                respawnGuest(serverPlayer);
            }
        }
    }

    public static void respawnGuest(ServerPlayerEntity serverPlayer){
        TeleportTarget teleportTarget = serverPlayer.getRespawnTarget(true, TeleportTarget.NO_OP);
        serverPlayer.teleportTo(teleportTarget);
    }

    public static List<ServerPlayerEntity> getGuestsOnline() {
        if(playerManager == null) return List.of();
        return playerManager.getPlayerList().stream()
                .filter(GuestMode::isGuest)
                .collect(Collectors.toList());
    }
}