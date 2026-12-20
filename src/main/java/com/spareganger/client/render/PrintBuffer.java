package com.spareganger.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * Effet d'impression 3D : tout ce qui dépasse la hauteur {@code maxY} n'est pas dessiné.
 * Les faces entièrement au-dessus sont supprimées, celles qui dépassent sont coupées net à la hauteur d'impression.
 * Les hauteurs sont exprimées dans l'espace de la pile de rendu (même que celui des sommets reçus).
 */
public final class PrintBuffer implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final float maxY;

    public PrintBuffer(MultiBufferSource delegate, float maxY) {
        this.delegate = delegate;
        this.maxY = maxY;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return new Clip(delegate.getBuffer(type));
    }

    private static final class Vertex {
        float x, y, z, u, v, nx, ny, nz;
        int r, g, b, a, u1, v1, u2, v2;
        boolean color, uv, uv1, uv2, normal;
    }

    private final class Clip implements VertexConsumer {
        private final VertexConsumer out;
        private final Vertex[] quad = {new Vertex(), new Vertex(), new Vertex(), new Vertex()};
        private int count;
        private Vertex current;

        private Clip(VertexConsumer out) {
            this.out = out;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            commit();
            current = quad[count];
            current.color = current.uv = current.uv1 = current.uv2 = current.normal = false;
            current.x = x;
            current.y = y;
            current.z = z;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            current.r = r;
            current.g = g;
            current.b = b;
            current.a = a;
            current.color = true;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            current.u = u;
            current.v = v;
            current.uv = true;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            current.u1 = u;
            current.v1 = v;
            current.uv1 = true;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            current.u2 = u;
            current.v2 = v;
            current.uv2 = true;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            current.nx = x;
            current.ny = y;
            current.nz = z;
            current.normal = true;
            commit(); // la normale est le dernier élément envoyé pour un sommet
            return this;
        }

        private void commit() {
            if (current == null) {
                return;
            }
            current = null;
            if (++count == 4) {
                count = 0;
                emit();
            }
        }

        private void emit() {
            float lowest = Math.min(Math.min(quad[0].y, quad[1].y), Math.min(quad[2].y, quad[3].y));
            if (lowest > maxY) {
                return;
            }
            for (Vertex v : quad) {
                out.addVertex(v.x, Math.min(v.y, maxY), v.z);
                if (v.color) {
                    out.setColor(v.r, v.g, v.b, v.a);
                }
                if (v.uv) {
                    out.setUv(v.u, v.v);
                }
                if (v.uv1) {
                    out.setUv1(v.u1, v.v1);
                }
                if (v.uv2) {
                    out.setUv2(v.u2, v.v2);
                }
                if (v.normal) {
                    out.setNormal(v.nx, v.ny, v.nz);
                }
            }
        }
    }
}
