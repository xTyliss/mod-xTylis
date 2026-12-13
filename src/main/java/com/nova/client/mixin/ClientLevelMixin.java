package com.nova.client.mixin;

import com.nova.client.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Sunucudan gelen saati sadece bu istemcide değiştirir. */
@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    private static final long[] NOVA_TIMES = {6000L, 12500L, 18000L};

    @ModifyVariable(method = "setTimeFromServer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private long nova$dayTime(long dayTime) {
        return Modules.TIME.enabled ? NOVA_TIMES[Math.floorMod(Modules.TIME.choice, 3)] : dayTime;
    }

    @ModifyVariable(method = "setTimeFromServer", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean nova$freeze(boolean tickDayTime) {
        return !Modules.TIME.enabled && tickDayTime;
    }
}
