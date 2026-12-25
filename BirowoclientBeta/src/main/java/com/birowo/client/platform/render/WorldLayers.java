package com.birowo.client.platform.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/**
 * The render layers the client draws its shapes with.
 *
 * <p>The vanilla line layer is depth tested, so an outline that is behind a wall is hidden by it.
 * There is no vanilla layer without a depth test, and a render layer can only be built with
 * {@code RenderLayer.of}, which is why the client widens the access to that method.
 *
 * <p>These layers use Minecraft's position-colour and wide-line formats with explicit translucent
 * blending and depth settings. The line fragment shader leaves overlay colours unaffected by
 * environmental fog. Their pipelines are registered before use.
 */
public final class WorldLayers {
	private static final Identifier LINE_FRAGMENT_SHADER = Identifier.of("birowo", "core/line_no_fog");
	private static final RenderLayer LINES_NO_DEPTH = lines(true);
	private static final RenderLayer LINES = lines(false);
	private static final RenderLayer FILLED_BOX = filledBox(false);
	private static final RenderLayer FILLED_BOX_NO_DEPTH = filledBox(true);

	private WorldLayers() {
	}

	/**
	 * Loads and registers the custom pipelines during client initialization.
	 */
	public static void initialize() {
	}

	/**
	 * @return the render layer for lines that are drawn through walls
	 */
	public static RenderLayer linesNoDepth() {
		return LINES_NO_DEPTH;
	}

	/**
	 * @return the render layer for lines that are hidden by the world
	 */
	public static RenderLayer linesWithDepth() {
		return LINES;
	}

	/**
	 * @return the render layer for a filled box that is hidden by the world
	 */
	public static RenderLayer filledBox() {
		return FILLED_BOX;
	}

	/**
	 * @return the render layer for a filled box that is drawn through walls
	 */
	public static RenderLayer filledBoxNoDepth() {
		return FILLED_BOX_NO_DEPTH;
	}

	/**
	 * Starts a buffer that can be drawn immediately after translucent terrain has rendered.
	 *
	 * @param layer the layer to draw the buffer with
	 * @return the buffer
	 */
	public static BufferBuilder beginImmediate(RenderLayer layer) {
		return Tessellator.getInstance().begin(layer.getDrawMode(), layer.getVertexFormat());
	}

	/**
	 * Draws a completed buffer immediately.
	 *
	 * @param layer  the layer to draw the buffer with
	 * @param buffer the buffer to draw
	 */
	public static void drawImmediate(RenderLayer layer, BufferBuilder buffer) {
		var built = buffer.endNullable();
		if (built != null) {
			layer.draw(built);
		}
	}

	/**
	 * Builds a copy of the vanilla line layer.
	 *
	 * @param noDepth whether the copy ignores the depth of the world
	 * @return the render layer
	 */
	private static RenderLayer lines(boolean noDepth) {
		RenderPipeline built = RenderPipeline.builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
				.withLocation(Identifier.of("birowo", noDepth ? "lines_no_depth" : "lines"))
				.withFragmentShader(LINE_FRAGMENT_SHADER)
				.withBlend(BlendFunction.TRANSLUCENT)
				.withCull(false)
				.withDepthTestFunction(noDepth ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
				.withDepthWrite(false)
				.build();
		RenderPipelines.register(built);

		RenderSetup setup = RenderSetup.builder(built).build();

		return RenderLayer.of(noDepth ? "birowo_lines_no_depth" : "birowo_lines", setup);
	}

	/**
	 * Builds a copy of the vanilla filled box layer.
	 *
	 * <p>The faces of the box are not culled, so that the box is filled whichever way it is seen
	 * from.
	 *
	 * @param noDepth whether the copy ignores the depth of the world
	 * @return the render layer
	 */
	private static RenderLayer filledBox(boolean noDepth) {
		RenderPipeline built = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
				.withLocation(Identifier.of("birowo", noDepth ? "filled_box_no_depth" : "filled_box"))
				.withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
				.withBlend(BlendFunction.TRANSLUCENT)
				.withDepthTestFunction(noDepth ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
				.withCull(false)
				.withDepthWrite(false)
				.build();
		RenderPipelines.register(built);

		RenderSetup setup = RenderSetup.builder(built).build();

		return RenderLayer.of(noDepth ? "birowo_filled_box_no_depth" : "birowo_filled_box", setup);
	}
}
