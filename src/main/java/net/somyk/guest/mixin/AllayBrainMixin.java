package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AllayBrain;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(AllayBrain.class)
public abstract class AllayBrainMixin {
    @WrapOperation(
            method = "getLikedPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;isInRange(Lnet/minecraft/entity/Entity;D)Z"
            )
    )
    private static boolean excludeGuests(ServerPlayerEntity instance, Entity entity, double distance, Operation<Boolean> original) {
        return original.call(instance, entity, distance) && !isGuest(instance);
    }
}