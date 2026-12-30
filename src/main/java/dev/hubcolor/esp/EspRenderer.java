package dev.hubcolor.esp;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.hubcolor.config.Settings;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class EspRenderer {
    private static final RenderStateDataKey<Frame> FRAME = RenderStateDataKey.create(() -> "hubcolor:boxes");
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath("hubcolor", "core/overlay");
    private static final RenderPipeline PIPELINE = RenderPipelines.register(RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("hubcolor", "pipeline/overlay"))
            .withVertexShader(SHADER).withFragmentShader(SHADER)
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.Mode.LINES)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false).withCull(false).build());
    private static final RenderType OVERLAY = RenderType.create("hubcolor_overlay",
            RenderSetup.builder(PIPELINE).createRenderSetup());

    private record Frame(List<AABB> mobs, List<AABB> players, int mobColor, int playerColor,
                         int width, boolean tracers, int tracerColor) {}

    private final Settings settings;
    private final BooleanSupplier active;

    public EspRenderer(Settings settings, BooleanSupplier active) {
        this.settings = settings;
        this.active = active;
        WorldRenderEvents.END_EXTRACTION.register(this::extract);
        WorldRenderEvents.END_MAIN.register(this::draw);
    }

    private void extract(WorldExtractionContext context) {
        if (!active.getAsBoolean()) return;
        var level = context.world();
        var camera = context.camera().position();
        var ticks = level.tickRateManager();
        var mobs = new ArrayList<AABB>();
        var players = new ArrayList<AABB>();
        for (var entity : level.entitiesForRendering()) {
            boolean otherPlayer = entity instanceof Player player && !player.isLocalPlayer();
            if (!(entity instanceof Mob) && !otherPlayer) continue;
            if (!entity.isAlive() || entity.isRemoved()) continue;
            float t = entity.tickCount == 0 ? 1f
                    : context.tickCounter().getGameTimeDeltaPartialTick(!ticks.isEntityFrozen(entity));
            var boxes = otherPlayer ? players : mobs;
            boxes.add(BoxGeometry.relative(entity.getBoundingBox(), camera, entity.position(),
                    entity.xOld, entity.yOld, entity.zOld, t));
        }
        // Only value data crosses into the draw phase. No entities or worlds are retained.
        context.worldState().setData(FRAME, new Frame(mobs, players,
                0xFF000000 | settings.boxColor(), 0xFF000000 | settings.playerColor(),
                settings.lineWidth(), settings.tracers(), 0xFF000000 | settings.tracerColor()));
    }

    private void draw(WorldRenderContext context) {
        if (!active.getAsBoolean()) return;
        Frame frame = context.worldState().getData(FRAME);
        if (frame == null || (frame.mobs.isEmpty() && frame.players.isEmpty())) return;
        // END_MAIN precedes the renderer's endBatch(). The game owns the buffers.
        VertexConsumer vertices = context.consumers().getBuffer(OVERLAY);
        drawBoxes(vertices, frame, frame.mobs, frame.mobColor);
        drawBoxes(vertices, frame, frame.players, frame.playerColor);
    }

    private static void drawBoxes(VertexConsumer vertices, Frame frame, List<AABB> boxes, int color) {
        BoxGeometry.Segment edge = (x, y, z, x2, y2, z2) -> {
            float dx = x2 > x ? 1 : 0, dy = y2 > y ? 1 : 0, dz = z2 > z ? 1 : 0;
            vertices.addVertex(x, y, z).setColor(color).setNormal(dx, dy, dz).setLineWidth(frame.width);
            vertices.addVertex(x2, y2, z2).setColor(color).setNormal(dx, dy, dz).setLineWidth(frame.width);
        };
        for (var box : boxes) {
            if (frame.tracers) tracer(vertices, box.getCenter(), frame);
            BoxGeometry.edges(box, edge);
        }
    }

    private static void tracer(VertexConsumer out, Vec3 center, Frame frame) {
        // Zero normal tells the shader to anchor the first endpoint in screen space.
        for (int i = 0; i < 2; i++) {
            out.addVertex((float) center.x, (float) center.y, (float) center.z)
                    .setColor(frame.tracerColor).setNormal(0, 0, 0).setLineWidth(frame.width);
        }
    }
}
