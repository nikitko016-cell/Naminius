package net.vulkanmod.mixin.optimizations;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(BlockEntityRenderer.class)
public interface BlockEntityCullingMixin {

    /**
     * @author Naminius
     * @reason Ограничение дальности отрисовки сундуков, табличек и шалкеров до 48 блоков
     */
    @Overwrite
    default int getViewDistance() {
        return 48;
    }

    /**
     * @author Naminius
     * @reason Быстрая проверка дистанции без лишних вычислений (кроме маяков)
     */
    @Overwrite
    default boolean shouldRender(BlockEntity blockEntity, Vec3 cameraPos) {
        if (blockEntity instanceof BeaconBlockEntity) {
            return Vec3.atCenterOf(blockEntity.getBlockPos()).closerThan(cameraPos, 256.0);
        }
        return Vec3.atCenterOf(blockEntity.getBlockPos()).closerThan(cameraPos, 48.0);
    }
}
