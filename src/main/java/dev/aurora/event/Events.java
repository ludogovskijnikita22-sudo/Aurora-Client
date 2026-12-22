package dev.aurora.event;

import com.mojang.blaze3d.matrix.MatrixStack;

public final class Events {
    private Events() {}

    public static final class Tick {}

    public static final class Render2D {
        public final MatrixStack matrix;
        public final float partialTicks;
        public Render2D(MatrixStack matrix, float partialTicks) {
            this.matrix = matrix;
            this.partialTicks = partialTicks;
        }
    }
}
