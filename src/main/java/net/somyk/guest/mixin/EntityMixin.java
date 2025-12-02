package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(Entity.class)
public class EntityMixin {

    @WrapOperation(
            method = "pushAwayFrom",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;isConnectedThroughVehicle(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean cantPush(Entity instance, Entity other, Operation<Boolean> original){
        return original.call(instance, other) || isGuest(instance) || isGuest(other);
    }

    @WrapOperation(
            method = "collidesWith",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;isConnectedThroughVehicle(Lnet/minecraft/entity/Entity;)Z")
    )
    private boolean notCollidable(Entity instance, Entity other, Operation<Boolean> original){
        return original.call(instance, other) || isGuest(instance) || isGuest(other);
    }
}
