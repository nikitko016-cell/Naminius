package net.vulkanmod.mixin.optimizations;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class FastTickMixin extends LivingEntity {

    protected FastTickMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void naminius$throttleDistantMobAi(CallbackInfo ci) {
        // Не трогаем боссов и мобов, которые в воде/лаве или горят
        if ((Object) this instanceof EnderDragon || (Object) this instanceof WitherBoss
            || this.isInWater() || this.isOnFire()) {
            return;
        }

        // Пропускаем 3 из 4 тиков ИИ для мобов, если рядом (в 48 блоках) нет игроков
        if ((this.tickCount + this.getId()) % 4 != 0) {
            Player nearest = this.level().getNearestPlayer(this, 48.0);
            if (nearest == null) {
                ci.cancel();
            }
        }
    }
}
