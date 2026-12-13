package com.nova.client.mixin;

import com.nova.client.Modules;
import com.nova.client.NovaClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    private static final float[] NOVA_ZOOM = {3f, 4f, 6f};

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nova$zoom(Camera camera, float partialTick, boolean useFovSetting,
                           CallbackInfoReturnable<Float> cir) {
        // useFovSetting false ise eldeki eşya çiziliyor; ona dokunma.
        if (useFovSetting && Modules.ZOOM.enabled && NovaClient.zoomKey.isDown()) {
            cir.setReturnValue(cir.getReturnValueF() / NOVA_ZOOM[Math.floorMod(Modules.ZOOM.choice, 3)]);
        }
    }
}
