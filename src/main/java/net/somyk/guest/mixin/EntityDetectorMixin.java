package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.spawner.EntityDetector;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(EntityDetector.class)
public interface EntityDetectorMixin {

    @WrapOperation(method = "method_56721", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"))
    private static boolean method(PlayerEntity instance, Operation<Boolean> original){
        return original.call(instance) || isGuest(instance);
    }
    @WrapOperation(method = "method_56723", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"))
    private static boolean method1(PlayerEntity instance, Operation<Boolean> original){
        return original.call(instance) || isGuest(instance);
    }
}
