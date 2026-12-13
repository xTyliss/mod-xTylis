package com.nova.client.mixin;

import com.nova.client.Modules;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void nova$noRain(float partialTick, CallbackInfoReturnable<Float> cir) {
        // Tek oyunculuda sunucu dünyasını etkilememek için yalnızca istemci tarafı.
        if (Modules.WEATHER.enabled && ((Level) (Object) this).isClientSide()) {
            cir.setReturnValue(0f);
        }
    }
}
