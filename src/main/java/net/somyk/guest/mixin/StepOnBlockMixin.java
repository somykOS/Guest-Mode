package net.somyk.guest.mixin;

import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.somyk.guest.GuestMode.isGuest;

@Mixin(value = {RedstoneOreBlock.class, SculkSensorBlock.class, SculkShriekerBlock.class, TurtleEggBlock.class})
public abstract class StepOnBlockMixin {

    @Inject(method = "onSteppedOn", at = @At("HEAD"), cancellable = true)
    private void cancelEntityStepOnBlock(World world, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
        if (isGuest(entity)) ci.cancel();
    }

}
