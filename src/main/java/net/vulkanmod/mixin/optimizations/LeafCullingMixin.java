package net.vulkanmod.mixin.optimizations;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class LeafCullingMixin {

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void naminius$cullInnerLeaves(
            BlockState state, BlockState adjacentState, Direction face,
            CallbackInfoReturnable<Boolean> cir) {
        // Если текущий блок и соседний блок — оба листва, не рисуем внутреннюю грань между ними
        if (state.getBlock() instanceof LeavesBlock && adjacentState.getBlock() instanceof LeavesBlock) {
            cir.setReturnValue(false);
        }
    }
}
