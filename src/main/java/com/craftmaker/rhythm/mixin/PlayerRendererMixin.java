package com.craftmaker.rhythm.mixin;

import com.craftmaker.rhythm.client.RhythmClient;
import com.craftmaker.rhythm.entity.RhythmMob;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Third-person body swap only; first-person hands are left untouched. */
@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void rhythm$morph(AbstractClientPlayer player, float yaw, float delta, PoseStack pose,
                              MultiBufferSource buffers, int light, CallbackInfo ci) {
        RhythmMob d = RhythmClient.dummy(player.getUUID());
        if (d == null || player.isSpectator() || player.isInvisible()) return;
        d.yBodyRot = player.yBodyRot;
        d.yBodyRotO = player.yBodyRotO;
        d.yHeadRot = player.yHeadRot;
        d.yHeadRotO = player.yHeadRotO;
        d.setYRot(player.getYRot());
        d.setXRot(player.getXRot());
        d.xRotO = player.xRotO;
        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(d).render(d, yaw, delta, pose, buffers, light);
        ci.cancel();
    }
}
