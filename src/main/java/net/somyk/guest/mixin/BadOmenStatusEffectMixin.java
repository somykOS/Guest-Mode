package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(targets = "net/minecraft/entity/effect/BadOmenStatusEffect")
abstract class BadOmenStatusEffectMixin {

    @WrapOperation(
            method = "applyUpdateEffect",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;isSpectator()Z"
            )
    )
    private boolean preventRaid(ServerPlayerEntity instance, Operation<Boolean> original) {
        return original.call(instance) || isGuest(instance);
    }

}
