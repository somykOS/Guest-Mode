package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.WardenEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(WardenEntity.class)
public class WardenEntityMixin {

    @WrapOperation(
            method = "isValidTarget",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/mob/WardenEntity;isTeammate(Lnet/minecraft/entity/Entity;)Z"
            )
    )
    private boolean ignoreGuests(WardenEntity instance, Entity entity, Operation<Boolean> original){
        return original.call(instance, entity) || isGuest(entity);
    }
}
