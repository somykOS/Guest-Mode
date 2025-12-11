package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LecternBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.somyk.guest.GuestMode.*;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Unique
    private PlayerEntity thisPlayer;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void getLocals(World world, GameProfile profile, CallbackInfo ci){
        thisPlayer = (PlayerEntity) (Object) this;
    }

	@WrapOperation(
            method = "getName",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/text/Text;literal(Ljava/lang/String;)Lnet/minecraft/text/MutableText;"
            )
    )
	private MutableText changeDisplayName(String string, Operation<MutableText> original) {
		if(isGuest(thisPlayer)) return original.call(string).append(Text.literal(modConfig.getSuffix()));
        return original.call(string);
    }

	@WrapMethod(method = "canModifyBlocks")
	private boolean restrictBlockModification(Operation<Boolean> original) {
		if(isGuest(thisPlayer)) return false;
        return original.call();
    }

//	@WrapOperation(
//            method = "interact",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z"
//            )
//    )
//	private boolean restrictEntityInteraction(PlayerEntity instance, Operation<Boolean> original, Entity entity, Hand hand) {
//        if(isGuest(entity)) return true;
//        if(isGuest(thisPlayer)) {
//            return switch (entity) {
//                case MinecartEntity i -> false;
//                case BoatEntity i -> false;
//                case RaftEntity i -> false;
//                case AbstractHorseEntity i -> false;
//                case PigEntity i -> false;
//                case PlayerEntity i -> false;
//                default -> true;
//            };
//        }
//        return original.call(instance);
//    }

    @WrapMethod(method = "isBlockBreakingRestricted")
    private boolean restrictBlockBreaking(World world, BlockPos pos, GameMode gameMode, Operation<Boolean> original) {
        if(isGuest(thisPlayer)) return true;
        return original.call(world, pos, gameMode);
    }

    @Inject(method = "canInteractWithBlockAt", cancellable = true, at = @At("HEAD"))
    private void restrictBlockInteraction(BlockPos pos, double additionalRange, CallbackInfoReturnable<Boolean> cir) {
        if(isGuest(thisPlayer)) {
            BlockState blockState = thisPlayer.getEntityWorld().getBlockState(pos);
            boolean allow = switch (blockState.getBlock()) {
                case DoorBlock i -> true;
                case LecternBlock i -> true;
                default -> false;
            };
            cir.setReturnValue(allow);
        }
    }

    @Inject(method = "canPlaceOn", cancellable = true, at = @At("HEAD"))
    private void restrictBlockPlacing(BlockPos pos, Direction facing, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if(isGuest(thisPlayer)) cir.setReturnValue(false);
    }

	@WrapMethod(method = "isInvulnerableTo")
	private boolean makeInvulnerable(ServerWorld world, DamageSource source, Operation<Boolean> original) {
        boolean isInvulnerable = original.call(world, source);
        if(isGuest(thisPlayer)) {
            if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD))
                return isInvulnerable;
            else return true;
        }
        return isInvulnerable;
    }

	@Inject(method = "attack", cancellable = true, at = @At("HEAD"))
	private void restrictAttack(CallbackInfo info) {
		if(isGuest(thisPlayer)) info.cancel();
	}

    @WrapWithCondition(
            method = "collideWithEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;onPlayerCollision(Lnet/minecraft/entity/player/PlayerEntity;)V"
            )
    )
    private boolean preventCollision(Entity instance, PlayerEntity player) {
        return !isGuest(player);
    }

    @WrapOperation(
            method = "canBeHitByProjectile",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isSpectator()Z")
    )
    private boolean preventProjectileHits(PlayerEntity instance, Operation<Boolean> original) {
        return original.call(instance) || isGuest(instance);
    }

}