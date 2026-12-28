package de.srendi.advancedperipherals.client.smartglasses.objects;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.NotNull;

/**
 * Draws the quads it gets with a reversed vertex order, which makes their back visible with a render type that culls it
 */
class BackFaceVertexConsumer implements VertexConsumer {
    private final VertexConsumer parent;
    private final Vertex[] vertices = {new Vertex(), new Vertex(), new Vertex(), new Vertex()};
    private int count = 0;
    private Vertex current;

    BackFaceVertexConsumer(VertexConsumer parent) {
        this.parent = parent;
    }

    @Override
    @NotNull
    public VertexConsumer addVertex(float x, float y, float z) {
        this.current = this.vertices[this.count++];
        this.current.x = x;
        this.current.y = y;
        this.current.z = z;
        return this;
    }

    @Override
    @NotNull
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this.setColor(a << 24 | r << 16 | g << 8 | b);
    }

    @Override
    @NotNull
    public VertexConsumer setColor(int color) {
        this.current.color = color;
        return this;
    }

    @Override
    @NotNull
    public VertexConsumer setUv(float u, float v) {
        this.current.u = u;
        this.current.v = v;
        return this;
    }

    // The light is the last thing glyphs set
    @Override
    @NotNull
    public VertexConsumer setUv2(int u, int v) {
        if (this.count == this.vertices.length) {
            this.count = 0;
            for (int i = this.vertices.length - 1; i >= 0; i--) {
                Vertex vertex = this.vertices[i];
                this.parent.addVertex(vertex.x, vertex.y, vertex.z).setColor(vertex.color).setUv(vertex.u, vertex.v).setUv2(u, v);
            }
        }
        return this;
    }

    @Override
    @NotNull
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    @NotNull
    public VertexConsumer setNormal(float x, float y, float z) {
        return this;
    }

    @Override
    @NotNull
    public VertexConsumer setLineWidth(float width) {
        return this;
    }

    private static final class Vertex {
        private float x, y, z, u, v;
        private int color;
    }
}
