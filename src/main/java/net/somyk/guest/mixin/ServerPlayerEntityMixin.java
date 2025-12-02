package net.somyk.guest.mixin;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.somyk.guest.util.IServerPlayerEntity;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.somyk.guest.GuestMode.*;

@Debug(export = true)
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin implements IServerPlayerEntity {

    @Unique
    boolean guest = false;

    @Override
    public boolean guestMode$getGuestStatus() {
        return guest;
    }

    @Override
    public void guestMode$setGuestStatus(boolean status) {
        guest = status;
    }

    @Inject(method = "writeCustomData", at = @At("RETURN"))
    public void writeCustomDataToNbt(WriteView view, CallbackInfo ci) {
        view.putBoolean(MOD_ID, this.guest);
    }

    @Inject(method = "readCustomData", at = @At("RETURN"))
    public void readCustomDataFromNbt(ReadView view, CallbackInfo ci) {
        this.guest = view.getBoolean(MOD_ID, false);
    }

    @Inject(method = "dropItem", at = @At("HEAD"), cancellable = true)
    private void restrictItemDrop(ItemStack stack, boolean dropAtSelf, boolean retainOwnership, CallbackInfoReturnable<ItemEntity> cir) {
        if (isGuest((ServerPlayerEntity) (Object) this)) cir.cancel();
    }

    @Inject(method = "playerTick", at = @At("HEAD"), cancellable = true)
    private void guestTick(CallbackInfo ci) {
        ServerPlayerEntity thisPlayer = (ServerPlayerEntity) (Object) this;
        if (modConfig.isTickStatus()) updateGuestStatus(thisPlayer);
        if (isGuestNow(thisPlayer)) {
            try {
                if (!thisPlayer.isSpectator() || !thisPlayer.isRegionUnloaded()) {
                    ((PlayerEntity) thisPlayer).tick();
                }

            } catch (Throwable var4) {
                CrashReport crashReport = CrashReport.create(var4, "Ticking guest player");
                CrashReportSection crashReportSection = crashReport.addElement("Player being ticked");
                thisPlayer.populateCrashReport(crashReportSection);
                throw new CrashException(crashReport);
            }
            ci.cancel();
        }
    }

}