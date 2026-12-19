package com.spareganger.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Impose une teinte, une transparence et une luminosité maximale à tout ce qui est dessiné. */
public final class HologramBuffer implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final float red;
    private final float green;
    private final float blue;
    private final float alpha;

    public HologramBuffer(MultiBufferSource delegate, float red, float green, float blue, float alpha) {
        this.delegate = delegate;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return new Tint(delegate.getBuffer(type));
    }

    private final class Tint implements VertexConsumer {
        private final VertexConsumer out;

        private Tint(VertexConsumer out) {
            this.out = out;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            out.setColor((int) (r * red), (int) (g * green), (int) (b * blue), (int) (255 * alpha));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            out.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            out.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            out.setUv2(240, 240);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            out.setNormal(x, y, z);
            return this;
        }
    }
}
