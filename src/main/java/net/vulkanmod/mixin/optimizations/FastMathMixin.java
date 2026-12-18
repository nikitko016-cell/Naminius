package net.vulkanmod.mixin.optimizations;

import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mth.class)
public abstract class FastMathMixin {

    @Unique
    private static final int TABLE_BITS = 12;
    @Unique
    private static final int TABLE_SIZE = 1 << TABLE_BITS;
    @Unique
    private static final int TABLE_MASK = TABLE_SIZE - 1;
    @Unique
    private static final float RAD_TO_INDEX = TABLE_SIZE / 6.2831855f;
    @Unique
    private static final float[] SIN_TABLE = new float[TABLE_SIZE];

    static {
        for (int i = 0; i < TABLE_SIZE; i++) {
            SIN_TABLE[i] = (float) Math.sin((i + 0.5f) / TABLE_SIZE * 6.2831855f);
        }
        SIN_TABLE[0] = 0.0f;
        SIN_TABLE[TABLE_SIZE / 4] = 1.0f;
        SIN_TABLE[TABLE_SIZE / 2] = 0.0f;
        SIN_TABLE[(TABLE_SIZE * 3) / 4] = -1.0f;
    }

    /**
     * @author Naminius
     * @reason L1-cache friendly trigonometry lookup table
     */
    @Overwrite
    public static float sin(float value) {
        return SIN_TABLE[(int) (value * RAD_TO_INDEX) & TABLE_MASK];
    }

    /**
     * @author Naminius
     * @reason L1-cache friendly trigonometry lookup table
     */
    @Overwrite
    public static float cos(float value) {
        return SIN_TABLE[(int) (value * RAD_TO_INDEX + (TABLE_SIZE / 4)) & TABLE_MASK];
    }
}
