package com.example.totemshift.mixin;

import com.example.totemshift.client.FreecamState;
import com.example.totemshift.client.RawKeyState;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements RawKeyState {

    @Shadow
    private boolean isDown;

    @Override
    public boolean smallshield$rawDown() {
        return this.isDown;
    }

    // En freecam el jugador real no recibe movimiento ni ataque/uso
    @Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
    private void smallshield$blockDown(CallbackInfoReturnable<Boolean> cir) {
        if (FreecamState.active && FreecamState.blocks((KeyMapping) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "consumeClick", at = @At("RETURN"), cancellable = true)
    private void smallshield$blockClick(CallbackInfoReturnable<Boolean> cir) {
        if (FreecamState.active && FreecamState.isAttackOrUse((KeyMapping) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
