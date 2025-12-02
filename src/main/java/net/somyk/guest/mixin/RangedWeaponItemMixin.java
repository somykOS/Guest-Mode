package net.somyk.guest.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(RangedWeaponItem.class)
public class RangedWeaponItemMixin {

//    @Inject(
//            method = "shootAll",
//            at = @At("HEAD"),
//            cancellable = true
//    )
//    private void restrictShooting(ServerWorld world, LivingEntity shooter, Hand hand, ItemStack stack, List<ItemStack> projectiles, float speed, float divergence, boolean critical, @Nullable LivingEntity target, CallbackInfo ci){
//        if (isGuest(shooter)) ci.cancel();
//    }
}
