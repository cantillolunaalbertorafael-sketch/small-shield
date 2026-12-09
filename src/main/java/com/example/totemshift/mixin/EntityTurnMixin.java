package com.example.totemshift.mixin;

import com.example.totemshift.client.FreecamState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityTurnMixin {

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void smallshield$turn(double yRot, double xRot, CallbackInfo ci) {
        if (FreecamState.active && (Object) this == (Object) Minecraft.getInstance().player) {
            FreecamState.rotate(yRot, xRot);
            ci.cancel();
        }
    }
}
