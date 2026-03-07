package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.item.map.MapDecorationType;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import static net.somyk.guest.GuestMode.isGuest;
import static net.somyk.guest.GuestMode.playerManager;

@Mixin(MapState.class)
public abstract class MapStateMixin {

    @WrapMethod(
            method = "addDecoration"
    )
    private void hideFromMap(RegistryEntry<MapDecorationType> type, @Nullable WorldAccess world, String key, double x, double z, double rotation, @Nullable Text text, Operation<Void> original) {
        if (type == MapDecorationTypes.PLAYER) {
            ServerPlayerEntity target = playerManager.getPlayer(key);
            if(isGuest(target)) return;
        }
        original.call(type, world, key, x, z, rotation, text);
    }
}
