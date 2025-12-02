package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.passive.ArmadilloEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(ArmadilloEntity.class)
public abstract class ArmadilloMixin {
    @WrapOperation(
            method = "isEntityThreatening",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"
            )
    )
    private boolean ignoreGuests(PlayerEntity instance, Operation<Boolean> original) {
        return original.call(instance) || isGuest(instance);
    }
}
