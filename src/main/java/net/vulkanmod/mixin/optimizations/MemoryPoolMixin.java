package net.vulkanmod.mixin.optimizations;

import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Direction.class, priority = 1500)
public abstract class MemoryPoolMixin {

    @Unique
    private static final Direction[] NAMINIUS_VALUES = Direction.values();

    /**
     * @author Naminius
     * @reason Единый кэш направлений для снижения нагрузки на сборщик мусора (GC)
     */
    @Overwrite
    public static Direction[] values() {
        return NAMINIUS_VALUES;
    }
}
