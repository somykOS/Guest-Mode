package net.somyk.guest.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerChunkLoadingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(ServerChunkLoadingManager.class)
public class ServerChunkLoadingManagerMixin {

    @WrapOperation(method = "canTickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerPlayerEntity;isSpectator()Z"))
    private boolean restrictedTick(ServerPlayerEntity instance, Operation<Boolean> original){
        return original.call(instance) || isGuest(instance);
    }

//    @ModifyReturnValue(method = "doesNotGenerateChunks", at = @At("RETURN"))
//    public boolean preventChunkGeneration(boolean original, ServerPlayerEntity player) {
//        return original || isRestricted(player);
//    }

//    @WrapOperation(
//            method = "tickEntityMovement",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/server/network/EntityTrackerEntry;tick()V"
//            )
//    )
//    private void onBeforeEntityTick(EntityTrackerEntry instance, Operation<Void> original,
//                                    @Local(ordinal = 0) ServerChunkLoadingManager.EntityTracker entityTracker) {
//        Entity entity = entityTracker.entity;
//        ServerChunkLoadingManager self = (ServerChunkLoadingManager)(Object)this;
//        List<ServerPlayerEntity> playersTickingChunk = self.getPlayersWatchingChunk(entity.getChunkPos());
//        if (playersTickingChunk.isEmpty()) {
//            return;
//        }
//
////        boolean canTick = switch (entity) {
////            case PlayerEntity i -> true;
////            case BoatEntity i -> true;
////            case RaftEntity i -> true;
////            default -> false;
////        };
//
//        for (ServerPlayerEntity player : playersTickingChunk) {
//            if (!isRestricted(player)) {
//                original.call(instance);
//                break;
//            }
//        }
//
//    }

}
