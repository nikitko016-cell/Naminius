package net.vulkanmod.mixin.optimizations;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class ParticleCullingMixin {

    @Unique
    private Frustum naminius$currentFrustum;

    @Inject(method = "extract", at = @At("HEAD"))
    private void naminius$captureFrustum(
            net.minecraft.client.renderer.state.ParticlesRenderState renderState,
            Frustum frustum, Camera camera, float partialTick, CallbackInfo ci) {
        this.naminius$currentFrustum = frustum;
    }

    @Redirect(
        method = "extract",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/particle/Particle;getRenderBoundingBox(F)Lnet/minecraft/world/phys/AABB;"
        )
    )
    private AABB naminius$checkParticleVisibility(Particle particle, float partialTick) {
        AABB box = particle.getRenderBoundingBox(partialTick);
        if (this.naminius$currentFrustum != null && !this.naminius$currentFrustum.isVisible(box)) {
            // Возвращаем пустой AABB за пределами мира, чтобы игра пропустила частицу
            return new AABB(0, -10000, 0, 0, -10000, 0);
        }
        return box;
    }
}
