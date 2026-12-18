package net.vulkanmod.mixin.optimizations;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityCullingMixin {

    // 64 * 64 = 4096 (дистанция 64 блока)
    @Unique
    private static final double MAX_ENTITY_DIST_SQR = 4096.0;

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void naminius$cullDistantEntities(
            E entity, Frustum frustum, double camX, double camY, double camZ,
            CallbackInfoReturnable<Boolean> cir) {

        // Не скрываем игроков и крупных боссов
        if (entity instanceof Player || entity instanceof EnderDragon 
            || entity instanceof WitherBoss || entity instanceof Ghast) {
            return;
        }

        if (entity.distanceToSqr(camX, camY, camZ) > MAX_ENTITY_DIST_SQR) {
            cir.setReturnValue(false);
        }
    }
}
