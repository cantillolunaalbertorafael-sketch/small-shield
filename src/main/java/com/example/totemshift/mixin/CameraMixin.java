package com.example.totemshift.mixin;

import com.example.totemshift.client.FreecamState;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void smallshield$freecam(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!FreecamState.active) return;
        FreecamState.frame(Minecraft.getInstance());
        this.setRotation(FreecamState.yaw, FreecamState.pitch);
        this.setPosition(FreecamState.x, FreecamState.y, FreecamState.z);
    }
}
