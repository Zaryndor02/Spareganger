package com.spareganger.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/**
 * Effet d'impression 3D : ne garde que ce qui est sous (ou au-dessus de) la hauteur d'impression, les faces
 * qui la traversent étant vraiment découpées (UV interpolées) et non étirées.
 * Les hauteurs sont exprimées dans l'espace de la pile de rendu (même que celui des sommets reçus).
 */
public final class PrintBuffer implements MultiBufferSource {
    private final MultiBufferSource delegate;
    private final float limit;
    private final boolean keepBelow;
    /** Teinte d'hologramme (r, g, b, alpha) ou null pour garder les couleurs d'origine. */
    private final float[] tint;

    public PrintBuffer(MultiBufferSource delegate, float limit, boolean keepBelow, float[] tint) {
        this.delegate = delegate;
        this.limit = limit;
        this.keepBelow = keepBelow;
        this.tint = tint;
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

        /** Coupe le quadrilatère au plan y = limit (avec interpolation des UV) puis l'envoie. */
        private void emit() {
            java.util.List<Vertex> poly = new java.util.ArrayList<>(5);
            for (int i = 0; i < 4; i++) {
                Vertex a = quad[i];
                Vertex b = quad[(i + 1) % 4];
                boolean aIn = inside(a);
                boolean bIn = inside(b);
                if (aIn) {
                    poly.add(a);
                }
                if (aIn != bIn) {
                    poly.add(cut(a, b));
                }
            }
            if (poly.size() < 3) {
                return;
            }
            if (poly.size() == 3) {
                poly.add(poly.get(2));
            }
            send(poly.get(0), poly.get(1), poly.get(2), poly.get(3));
            if (poly.size() == 5) {
                send(poly.get(0), poly.get(3), poly.get(4), poly.get(4));
            }
        }

        private boolean inside(Vertex v) {
            return keepBelow ? v.y <= limit : v.y >= limit;
        }

        private Vertex cut(Vertex a, Vertex b) {
            float t = (limit - a.y) / (b.y - a.y);
            Vertex v = new Vertex();
            v.x = a.x + (b.x - a.x) * t;
            v.y = limit;
            v.z = a.z + (b.z - a.z) * t;
            v.u = a.u + (b.u - a.u) * t;
            v.v = a.v + (b.v - a.v) * t;
            v.r = a.r;
            v.g = a.g;
            v.b = a.b;
            v.a = a.a;
            v.u1 = a.u1;
            v.v1 = a.v1;
            v.u2 = a.u2;
            v.v2 = a.v2;
            v.nx = a.nx;
            v.ny = a.ny;
            v.nz = a.nz;
            v.color = a.color;
            v.uv = a.uv;
            v.uv1 = a.uv1;
            v.uv2 = a.uv2;
            v.normal = a.normal;
            return v;
        }

        private void send(Vertex... vertices) {
            for (Vertex v : vertices) {
                out.addVertex(v.x, v.y, v.z);
                if (v.color) {
                    if (tint != null) {
                        out.setColor((int) (v.r * tint[0]), (int) (v.g * tint[1]), (int) (v.b * tint[2]),
                                (int) (255 * tint[3]));
                    } else {
                        out.setColor(v.r, v.g, v.b, v.a);
                    }
                }
                if (v.uv) {
                    out.setUv(v.u, v.v);
                }
                if (v.uv1) {
                    out.setUv1(v.u1, v.v1);
                }
                if (v.uv2) {
                    if (tint != null) {
                        out.setUv2(240, 240);
                    } else {
                        out.setUv2(v.u2, v.v2);
                    }
                }
                if (v.normal) {
                    out.setNormal(v.nx, v.ny, v.nz);
                }
            }
        }
    }
}
