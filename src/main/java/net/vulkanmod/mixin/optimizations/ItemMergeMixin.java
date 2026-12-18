package net.vulkanmod.mixin.optimizations;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemMergeMixin {

    @Shadow
    protected abstract void mergeWithNeighbours();

    @Inject(method = "tick", at = @At("TAIL"))
    private void naminius$fastMergeItems(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (!self.level().isClientSide() && self.tickCount % 5 == 0 && self.getItem().getCount() < self.getItem().getMaxStackSize()) {
            // Дополнительное объединение соседних предметов для разгрузки тиков и рендера
            this.mergeWithNeighbours();
        }
    }
}
