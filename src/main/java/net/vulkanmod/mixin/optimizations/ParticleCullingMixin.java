package net.vulkanmod.mixin.optimizations;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleCullingMixin {

    // 48 * 48 = 2304 (квадрат дистанции в 48 блоков)
    @Unique
    private static final double MAX_PARTICLE_DIST_SQR = 2304.0;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void naminius$cullDistantParticles(Particle particle, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null && particle != null) {
            AABB box = particle.getBoundingBox();
            if (player.distanceToSqr(box.minX, box.minY, box.minZ) > MAX_PARTICLE_DIST_SQR) {
                ci.cancel();
            }
        }
    }
}
