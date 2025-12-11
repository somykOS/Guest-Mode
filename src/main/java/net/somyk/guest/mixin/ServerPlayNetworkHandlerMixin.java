package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LecternBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.RaftEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;
import static net.somyk.guest.GuestMode.modConfig;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerPlayNetworkHandlerMixin {

    @Shadow
    public ServerPlayerEntity player;

    @WrapOperation(
            method = "onPlayerInteractEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;canInteractWithEntityIn(Lnet/minecraft/util/math/Box;D)Z"
            )
    )
    private boolean preventEntityInteraction(ServerPlayerEntity instance, Box box, double v, Operation<Boolean> original, @Local(ordinal = 0) Entity entity) {
        boolean canInteractWithEntityIn = original.call(instance, box, v);
        if (isGuest(entity)) {
            return false;
        }
        if(isGuest(instance)) {
            return canInteractWithEntityIn && switch (entity) {
                case PlayerEntity i -> modConfig.isCanInteractWithPlayer();
                case MinecartEntity i -> modConfig.isCanUseMinecart();
                case BoatEntity i -> modConfig.isCanUseBoats();
                case RaftEntity i -> modConfig.isCanUseBoats();
                case AbstractHorseEntity i -> modConfig.isCanUseHorsesDonkeysMules();
                case PigEntity i -> modConfig.isCanUsePigs();
                default -> false;
            };
        }
        return canInteractWithEntityIn;
    }

    @WrapOperation(
            method = "onPlayerInteractBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;canInteractWithBlockAt(Lnet/minecraft/util/math/BlockPos;D)Z"
            )
    )
    private boolean preventBlockInteraction(ServerPlayerEntity instance, BlockPos blockPos, double v, Operation<Boolean> original) {
        boolean canInteractWithBlockAt = original.call(instance, blockPos, v);
        if (isGuest(instance)) {
            BlockState blockState = instance.getEntityWorld().getBlockState(blockPos);
            return canInteractWithBlockAt && switch (blockState.getBlock()) {
                case DoorBlock i -> true;
                case LecternBlock i -> true;
                default -> false;
            };
        }
        return canInteractWithBlockAt;
    }

    @WrapOperation(
            method = "canPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;isEmpty()Z"
            )
    )
    private static boolean preventBlockPlacing(ItemStack instance, Operation<Boolean> original) {
        return original.call(instance) || isGuest(instance.getHolder());
    }

    @WrapOperation(
            method = "onClientCommand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;getVehicle()Lnet/minecraft/entity/Entity;"
            )
    )
    private static Entity preventInventoryOpening(ServerPlayerEntity instance, Operation<Entity> original) {
        if(isGuest(instance)) return null;
        else return original.call(instance);
    }
}
