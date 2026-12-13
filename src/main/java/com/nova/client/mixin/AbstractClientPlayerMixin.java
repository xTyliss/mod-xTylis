package com.nova.client.mixin;

import com.nova.client.Modules;
import com.nova.client.NovaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void nova$cape(CallbackInfoReturnable<PlayerSkin> cir) {
        if (!Modules.CAPE.enabled || (Object) this != Minecraft.getInstance().player) return;
        PlayerSkin skin = cir.getReturnValue();
        ClientAsset.Texture cape = new ClientAsset.ResourceTexture(NovaClient.id("cape"));
        cir.setReturnValue(new PlayerSkin(skin.body(), cape, skin.elytra(), skin.model(), skin.secure()));
    }
}
