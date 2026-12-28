package de.srendi.advancedperipherals.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects.ThreeDimensionalObject;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@EventBusSubscriber(Dist.CLIENT)
public class APRenderTypes {
    private static final List<RenderPipeline> PIPELINES = new ArrayList<>();

    public static final RenderType TRIANGLE_FAN_2D = create2D("triangle_fan", VertexFormat.Mode.TRIANGLE_FAN);
    public static final RenderType TRIANGLE_STRIP_2D = create2D("triangle_strip", VertexFormat.Mode.TRIANGLE_STRIP);
    public static final RenderType QUADS_2D = create2D("quads", VertexFormat.Mode.QUADS);

    public static final Function<ThreeDimensionalObject, RenderType> TRIANGLE_3D_MAP = create3D("3d_triangle", color(VertexFormat.Mode.TRIANGLES), setup -> setup);
    public static final Function<ThreeDimensionalObject, RenderType> QUADS_3D_MAP = create3D("3d_quads", color(VertexFormat.Mode.QUADS), setup -> setup);
    public static final Function<ThreeDimensionalObject, RenderType> BLOCK_MAP = create3D(
        "translucent_block",
        RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withShaderDefine("ALPHA_CUTOUT", 0.01F)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)),
        setup -> setup.useLightmap().withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
    );

    private static final RenderPipeline[] TEXTURE_PIPELINES = createPipelines("3d_quads_tex", RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET));

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        PIPELINES.forEach(event::registerPipeline);
    }

    public static Function<ThreeDimensionalObject, RenderType> createQuadsTex3DMap(Identifier texture) {
        return createRenderTypes("3d_quads_tex", TEXTURE_PIPELINES, setup -> setup.withTexture("Sampler0", texture));
    }

    private static RenderPipeline.Builder color(VertexFormat.Mode mode) {
        return RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET).withVertexFormat(DefaultVertexFormat.POSITION_COLOR, mode);
    }

    private static RenderPipeline register(RenderPipeline pipeline) {
        PIPELINES.add(pipeline);
        return pipeline;
    }

    private static RenderType create2D(String name, VertexFormat.Mode mode) {
        RenderPipeline pipeline = register(color(mode)
            .withLocation(AdvancedPeripherals.getRL("pipeline/overlay_2d_" + name))
            .withDepthStencilState(Optional.empty())
            .withCull(false)
            .build());
        return RenderType.create("ap_overlay_2d_" + name, RenderSetup.builder(pipeline).createRenderSetup());
    }

    private static Function<ThreeDimensionalObject, RenderType> create3D(
        String name,
        RenderPipeline.Builder builder,
        Function<RenderSetup.RenderSetupBuilder, RenderSetup.RenderSetupBuilder> setup
    ) {
        return createRenderTypes(name, createPipelines(name, builder), setup);
    }

    private static RenderPipeline[] createPipelines(String name, RenderPipeline.Builder builder) {
        RenderPipeline[] pipelines = new RenderPipeline[2 * 2 * 2];
        for (int i = 0; i < pipelines.length; i++) {
            boolean culling = RenderTypeStateFlag.CULL.has(i);
            boolean depthTest = RenderTypeStateFlag.DEPTH_TEST.has(i);
            boolean depthMask = RenderTypeStateFlag.DEPTH_MASK.has(i);
            pipelines[i] = register(builder
                .withLocation(AdvancedPeripherals.getRL(
                    "pipeline/overlay_" + name
                        + (culling ? "" : "_nocull")
                        + (depthTest ? "" : "_nodepth")
                        + (depthMask ? "" : "_nodmask")
                ))
                .withCull(culling)
                .withDepthStencilState(depthTest ? Optional.of(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, depthMask)) : Optional.empty())
                .build());
        }
        return pipelines;
    }

    private static Function<ThreeDimensionalObject, RenderType> createRenderTypes(
        String name,
        RenderPipeline[] pipelines,
        Function<RenderSetup.RenderSetupBuilder, RenderSetup.RenderSetupBuilder> setup
    ) {
        RenderType[] types = new RenderType[pipelines.length];
        for (int i = 0; i < pipelines.length; i++) {
            types[i] = RenderType.create("ap_overlay_" + name, setup.apply(RenderSetup.builder(pipelines[i]).sortOnUpload()).createRenderSetup());
        }
        return (o) -> types[RenderTypeStateFlag.combineFlags(o.culling, o.depthTest, o.depthMask)];
    }

    private enum RenderTypeStateFlag {
        CULL,
        DEPTH_TEST,
        DEPTH_MASK;

        public boolean has(int flags) {
            return (flags & (1 << this.ordinal())) != 0;
        }

        static int combineFlags(
            boolean culling,
            boolean depthTest,
            boolean depthMask
        ) {
            return
                (culling ? (1 << CULL.ordinal()) : 0) |
                (depthTest ? (1 << DEPTH_TEST.ordinal()) : 0) |
                (depthMask ? (1 << DEPTH_MASK.ordinal()) : 0);
        }
    }
}
