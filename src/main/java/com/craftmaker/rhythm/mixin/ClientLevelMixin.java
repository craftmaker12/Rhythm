package com.craftmaker.rhythm.mixin;

import com.craftmaker.rhythm.client.RhythmClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void rhythm$redSky(Vec3 pos, float delta, CallbackInfoReturnable<Vec3> cir) {
        if (RhythmClient.redSky) cir.setReturnValue(new Vec3(0x4A / 255.0, 0x04 / 255.0, 0x04 / 255.0));
    }
}
