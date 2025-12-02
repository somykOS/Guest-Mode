package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.entity.SculkShriekerWarningManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(SculkShriekerWarningManager.class)
public class SculkShriekerWarningManagerMixin {

    @WrapOperation(
            method = "method_42255",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerEntity;isSpectator()Z")
    )
    private static boolean ignoreGuests(ServerPlayerEntity instance, Operation<Boolean> original){
        return original.call(instance) || isGuest(instance);
    }
}
