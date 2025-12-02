package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.world.EntityView;
import net.somyk.guest.GuestMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

public class EntitySelectorMixins {

    @Mixin(EntityPredicates.class)
    public static class EntityPredicatesMixin{

        @WrapOperation(
                method = "canBePushedBy",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;")
        )
        private static Predicate<Entity> preventPush(Operation<Predicate<Entity>> original){
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }
    }

    @Mixin(EntityView.class)
    public interface EntityViewMixin {

        @WrapOperation(
                method = "getOtherEntities(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Box;)Ljava/util/List;",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;"
                )
        )
        private Predicate<Entity> ignoreGuests(Operation<Predicate<Entity>> original){
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }

        @WrapOperation(
                method = "getNonSpectatingEntities",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;"
                )
        )
        private Predicate<Entity> ignoreGuests1(Operation<Predicate<Entity>> original){
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }

        @WrapOperation(
                method = "isPlayerInRange",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;"
                )
        )
        private Predicate<Entity> preventMobSpawning(Operation<Predicate<Entity>> original) {
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }

        @WrapOperation(
                method = "getClosestPlayer(DDDDZ)Lnet/minecraft/entity/player/PlayerEntity;",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;"
                )
        )
        private Predicate<Entity> preventMobSpawning1(Operation<Predicate<Entity>> original) {
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }
    }

    @Mixin(AbstractPressurePlateBlock.class)
    public abstract static class AbstractPressurePlateBlockMixin {
        @WrapOperation(
                method = "getEntityCount",
                at = @At(
                        value = "FIELD",
                        target = "Lnet/minecraft/predicate/entity/EntityPredicates;EXCEPT_SPECTATOR:Ljava/util/function/Predicate;"
                )
        )
        private static Predicate<Entity> preventPressurePlatePress(Operation<Predicate<Entity>> original) {
            return original.call().or(GuestMode.EXCEPT_GUEST);
        }
    }

}