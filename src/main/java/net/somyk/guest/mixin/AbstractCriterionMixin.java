package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Predicate;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(AbstractCriterion.class)
public abstract class AbstractCriterionMixin<T extends AbstractCriterion.Conditions> {
    @WrapMethod(method = "trigger")
    private void preventAdvancementProgress(ServerPlayerEntity player, Predicate<T> predicate, Operation<Void> original) {
        if (isGuest(player)) {
            return;
        }
        original.call(player, predicate);
    }
}