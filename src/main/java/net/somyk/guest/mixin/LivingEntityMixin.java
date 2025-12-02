package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.somyk.guest.GuestMode.isGuest;
import static net.somyk.guest.GuestMode.modConfig;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @WrapOperation(
            method = "canEquipFromDispenser",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;isSpectator()Z"
            )
    )
    private boolean preventArmorItemEquip(LivingEntity entity, Operation<Boolean> original) {
        return original.call(entity) || isGuest(entity);
    }

    @WrapOperation(
            method = "isPartOfGame",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;isSpectator()Z"
            )
    )
    private boolean isNotPartOfGame(LivingEntity entity, Operation<Boolean> original) {
        return original.call(entity) || isGuest(entity);
    }

    @WrapOperation(
            method = "isGlowing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;isGlowing()Z")
    )
    private boolean makeGlowing(LivingEntity instance, Operation<Boolean> original){
        return original.call(instance) || (isGuest(instance) && modConfig.isGlowing());
    }

    @Inject(
            method = "canHaveStatusEffect",
            at = @At(value = "HEAD"),
            cancellable = true
    )
    private void cancelAnyEffect(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir){
        if(isGuest((LivingEntity)(Object)this)) cir.setReturnValue(false);
    }

}
