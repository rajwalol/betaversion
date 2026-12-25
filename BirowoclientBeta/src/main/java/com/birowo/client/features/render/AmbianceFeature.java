package com.birowo.client.features.render;

import java.util.Random;

import org.joml.Vector4f;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import com.birowo.client.core.config.ConfigValue;
import com.birowo.client.core.config.ConfigValues;
import com.birowo.client.core.feature.Feature;
import com.birowo.client.core.feature.FeatureCategory;
import com.birowo.client.core.util.NeighbourFaces;
import com.birowo.client.platform.render.ShapeRenderer;
import com.birowo.client.platform.render.WorldLayers;
import com.birowo.client.platform.render.WorldRenderable;

/**
 * Corz-style ambience: custom sky, atmospheric particles and custom world controls.
 */
public final class AmbianceFeature extends Feature implements WorldRenderable {
	private static AmbianceFeature instance;
	private static final double MAX_FRAME_DELTA_SECONDS = 0.1D;

	private final ConfigValue<Integer> colour = setting(ConfigValues.ofColor("colour", 0x6E9BC8));
	private final ConfigValue<Integer> intensity = setting(ConfigValues.ofInt("intensity", 35, 0, 100));

	private final ConfigValue<Boolean> customSkyEnabled = setting(
			ConfigValues.ofBoolean("custom_sky", false));
	private final ConfigValue<CustomSkyMode> customSkyMode = setting(
			ConfigValues.ofEnum("custom_sky_mode", CustomSkyMode.DRAIN));
	private final ConfigValue<Double> customSkySpeed = setting(
			ConfigValues.ofDouble("custom_sky_speed", 1.0D, 0.1D, 5.0D, 0.1D));
	private final ConfigValue<Double> customSkyScale = setting(
			ConfigValues.ofDouble("custom_sky_scale", 5.0D, 1.0D, 20.0D, 0.5D));
	private final ConfigValue<Double> customSkyIntensity = setting(
			ConfigValues.ofDouble("custom_sky_intensity", 0.01D, 0.001D, 0.05D, 0.001D));
	private final ConfigValue<Double> customSkyAlpha = setting(
			ConfigValues.ofDouble("custom_sky_alpha", 1.0D, 0.3D, 1.0D, 0.05D));
	private final ConfigValue<Integer> customSkyColor = setting(
			ConfigValues.ofColor("custom_sky_color", 0xFF0096FF));
	private final ConfigValue<Double> ringTilt = setting(
			ConfigValues.ofDouble("ring_tilt", 0.3D, 0.0D, 1.0D, 0.05D));
	private final ConfigValue<Double> galaxyIntensity = setting(
			ConfigValues.ofDouble("galaxy_intensity", 1.0D, 0.0D, 2.0D, 0.05D));

	private final ConfigValue<Boolean> atmosphericParticles = setting(
			ConfigValues.ofBoolean("atmospheric_particles", false));
	private final ConfigValue<ParticlePreset> particlePreset = setting(
			ConfigValues.ofEnum("particle_preset", ParticlePreset.SNOW));
	private final ConfigValue<Integer> particleAmount = setting(
			ConfigValues.ofInt("particle_amount", 50, 10, 100, 5));
	private final ConfigValue<Integer> particleWind = setting(
			ConfigValues.ofInt("particle_wind", 35, 0, 100, 5));

	private final ConfigValue<Boolean> customWorldEnabled = setting(
			ConfigValues.ofBoolean("custom_world", false));
	private final ConfigValue<Boolean> customWorldSky = setting(
			ConfigValues.ofBoolean("sky_custom", true));
	private final ConfigValue<Integer> customWorldSkyColor = setting(
			ConfigValues.ofColor("sky_color", 0xFF1E003C));
	private final ConfigValue<Boolean> customLightColor = setting(
			ConfigValues.ofBoolean("custom_light_color", true));
	private final ConfigValue<Integer> worldTint = setting(
			ConfigValues.ofColor("world_tint", 0xFFC896FF));
	private final ConfigValue<TimePreset> timePreset = setting(
			ConfigValues.ofEnum("time", TimePreset.NONE));
	private final ConfigValue<Double> customTime = setting(
			ConfigValues.ofDouble("custom_time", 1000.0D, 0.0D, 24000.0D, 100.0D));
	private final ConfigValue<WeatherPreset> weatherPreset = setting(
			ConfigValues.ofEnum("weather", WeatherPreset.NONE));
	private final ConfigValue<Double> customRain = setting(
			ConfigValues.ofDouble("custom_rain", 0.0D, 0.0D, 1.0D, 0.1D));
	private final ConfigValue<Double> customThunder = setting(
			ConfigValues.ofDouble("custom_thunder", 0.0D, 0.0D, 1.0D, 0.1D));
	private final ConfigValue<Boolean> customFog = setting(
			ConfigValues.ofBoolean("custom_fog", true));
	private final ConfigValue<Integer> fogColor = setting(
			ConfigValues.ofColor("fog_color", 0xFFFFAFAF));
	private final ConfigValue<Double> fogEnd = setting(
			ConfigValues.ofDouble("fog_end", 64.0D, 4.0D, 512.0D, 4.0D));
	private final ConfigValue<Double> fogStart = setting(
			ConfigValues.ofDouble("fog_start", 32.0D, 0.0D, 512.0D, 4.0D));

	private double elapsedRenderSeconds;
	private long previousRenderNanos;

	public AmbianceFeature() {
		super("ambiance", "Ambiance",
				"Custom sky, atmospheric particles and custom world controls.",
				FeatureCategory.RENDER);
		instance = this;

		customSkyMode.visibleWhen(customSkyEnabled::value);
		customSkySpeed.visibleWhen(customSkyEnabled::value);
		customSkyScale.visibleWhen(customSkyEnabled::value);
		customSkyIntensity.visibleWhen(customSkyEnabled::value);
		customSkyAlpha.visibleWhen(customSkyEnabled::value);
		customSkyColor.visibleWhen(customSkyEnabled::value);
		ringTilt.visibleWhen(customSkyEnabled::value);
		galaxyIntensity.visibleWhen(customSkyEnabled::value);

		particlePreset.visibleWhen(atmosphericParticles::value);
		particleAmount.visibleWhen(atmosphericParticles::value);
		particleWind.visibleWhen(atmosphericParticles::value);

		customWorldSky.visibleWhen(customWorldEnabled::value);
		customWorldSkyColor.visibleWhen(customWorldEnabled::value);
		customLightColor.visibleWhen(customWorldEnabled::value);
		worldTint.visibleWhen(customWorldEnabled::value);
		timePreset.visibleWhen(customWorldEnabled::value);
		customTime.visibleWhen(customWorldEnabled::value);
		weatherPreset.visibleWhen(customWorldEnabled::value);
		customRain.visibleWhen(customWorldEnabled::value);
		customThunder.visibleWhen(customWorldEnabled::value);
		customFog.visibleWhen(customWorldEnabled::value);
		fogColor.visibleWhen(customWorldEnabled::value);
		fogEnd.visibleWhen(customWorldEnabled::value);
		fogStart.visibleWhen(customWorldEnabled::value);

		customSkyMode.format(value -> value.displayName());
		particlePreset.format(value -> value.displayName());
		timePreset.format(value -> value.displayName());
		weatherPreset.format(value -> value.displayName());
	}

	@Override
	protected void onEnable() {
		elapsedRenderSeconds = 0.0D;
		previousRenderNanos = 0L;
	}

	@Override
	protected void onDisable() {
		elapsedRenderSeconds = 0.0D;
		previousRenderNanos = 0L;
	}

	public static Vector4f tintFogColour(Vector4f original) {
		AmbianceFeature feature = instance;
		if (feature == null || !feature.enabled()) {
			return original;
		}

		if (feature.customWorldEnabled.value() && feature.customFog.value()) {
			int color = feature.fogColor.value();
			return new Vector4f(
					(color >> 16 & 0xFF) / 255.0F,
					(color >> 8 & 0xFF) / 255.0F,
					(color & 0xFF) / 255.0F,
					(color >>> 24 & 0xFF) / 255.0F);
		}

		if (feature.intensity.value() == 0) {
			return original;
		}

		int tint = feature.colour.value();
		double strength = feature.intensity.value() / 100.0D;
		return new Vector4f(
				blend(original.x, (tint >> 16 & 0xFF) / 255.0F, strength),
				blend(original.y, (tint >> 8 & 0xFF) / 255.0F, strength),
				blend(original.z, (tint & 0xFF) / 255.0F, strength),
				original.w);
	}

	public static boolean customFogEnabled() {
		AmbianceFeature feature = instance;
		return feature != null && feature.enabled() && feature.customWorldEnabled.value()
				&& feature.customFog.value();
	}

	public static Vector4f customFogColor() {
		AmbianceFeature feature = instance;
		if (feature == null) {
			return new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
		}
		int color = feature.fogColor.value();
		return new Vector4f(
				(color >> 16 & 0xFF) / 255.0F,
				(color >> 8 & 0xFF) / 255.0F,
				(color & 0xFF) / 255.0F,
				(color >>> 24 & 0xFF) / 255.0F);
	}

	public static float customFogStart() {
		AmbianceFeature feature = instance;
		return feature == null ? 0.0F : clampFogDistance(feature.fogStart.value().floatValue());
	}

	public static float customFogEnd() {
		AmbianceFeature feature = instance;
		return feature == null ? 64.0F
				: Math.max(customFogStart(), clampFogDistance(feature.fogEnd.value().floatValue()));
	}

	public static long customTimeOfDay(long original) {
		AmbianceFeature feature = instance;
		if (feature == null || !feature.enabled() || !feature.customWorldEnabled.value()) {
			return original;
		}
		return resolveTimeOfDay(original, feature.timePreset.value(), feature.customTime.value());
	}

	static long resolveTimeOfDay(long original, TimePreset preset, double customTime) {
		if (preset == null || preset == TimePreset.NONE) {
			return original;
		}

		double target = switch (preset) {
			case DAY -> 1_000.0D;
			case MIDNIGHT -> 18_000.0D;
			case NIGHT -> 12_300.0D;
			case CUSTOM -> Double.isFinite(customTime) ? customTime : 1_000.0D;
			case NONE -> original;
		};
		return Math.round(Math.max(0.0D, Math.min(23_999.0D, target)));
	}

	public static float customRainGradient() {
		AmbianceFeature feature = instance;
		if (feature == null || !feature.enabled() || !feature.customWorldEnabled.value()) {
			return -1.0F;
		}

		return switch (feature.weatherPreset.value()) {
			case SUNNY -> 0.0F;
			case RAINY, THUNDER -> 1.0F;
			case SNOWY -> 0.9F;
			case CUSTOM -> clamp01(feature.customRain.value().floatValue());
			default -> -1.0F;
		};
	}

	public static float customThunderGradient() {
		AmbianceFeature feature = instance;
		if (feature == null || !feature.enabled() || !feature.customWorldEnabled.value()) {
			return -1.0F;
		}

		return switch (feature.weatherPreset.value()) {
			case THUNDER -> 1.0F;
			case CUSTOM -> clamp01(feature.customThunder.value().floatValue());
			case SUNNY, RAINY, SNOWY -> 0.0F;
			default -> -1.0F;
		};
	}

	public static boolean customWorldLightColor() {
		AmbianceFeature feature = instance;
		return feature != null && feature.enabled() && feature.customWorldEnabled.value()
				&& feature.customLightColor.value();
	}

	public static int customWorldTint() {
		AmbianceFeature feature = instance;
		return feature == null ? 0xFFC896FF : feature.worldTint.value();
	}

	public static boolean hideCelestial() {
		AmbianceFeature feature = instance;
		return feature != null && shouldHideCelestial(feature.enabled(), feature.customSkyEnabled.value(),
				feature.customWorldEnabled.value(), feature.customWorldSky.value());
	}

	public static boolean hideVanillaSky() {
		AmbianceFeature feature = instance;
		return feature != null && shouldHideCelestial(feature.enabled(), feature.customSkyEnabled.value(),
				feature.customWorldEnabled.value(), feature.customWorldSky.value());
	}

	static boolean shouldHideCelestial(boolean ambianceEnabled, boolean customSkyEnabled,
			boolean customWorldEnabled, boolean customWorldSky) {
		return ambianceEnabled && (customSkyEnabled || customWorldEnabled && customWorldSky);
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || client.player == null) {
			return;
		}

		Camera camera = client.gameRenderer.getCamera();
		Vec3d cameraPosition = camera.getCameraPos();
		MatrixStack.Entry matrices = context.matrices().peek();
		updateRenderClock();

		if (customSkyEnabled.value()) {
			drawCustomSky(context, matrices, client);
		} else if (customWorldEnabled.value() && customWorldSky.value()) {
			drawSolidSky(context, matrices, customWorldSkyColor.value(), skyboxDistance(client));
		}

		if (atmosphericParticles.value()
				&& client.world.getDimension().hasSkyLight()
				&& !client.world.getDimension().hasCeiling()) {
			drawAtmosphericParticles(context, matrices, cameraPosition, elapsedRenderSeconds);
		}
	}

	private void updateRenderClock() {
		long now = System.nanoTime();
		if (previousRenderNanos != 0L) {
			double delta = (now - previousRenderNanos) / 1_000_000_000.0D;
			if (Double.isFinite(delta) && delta > 0.0D) {
				elapsedRenderSeconds += Math.min(MAX_FRAME_DELTA_SECONDS, delta);
			}
		}
		previousRenderNanos = now;
	}

	private double skyboxDistance(MinecraftClient client) {
		return Math.max(1.0D, client.options.getViewDistance().getValue() * 16.0D - 1.0D);
	}

	private void drawCustomSky(WorldRenderContext context, MatrixStack.Entry matrices,
			MinecraftClient client) {
		double phase = elapsedRenderSeconds * customSkySpeed.value();
		double pulse = Math.sin(phase * customSkyScale.value() * 0.1D) * 0.5D + 0.5D;
		int preset = presetColor(customSkyMode.value());
		double strength = Math.min(1.0D,
				(0.35D + customSkyIntensity.value() * 10.0D) * galaxyIntensity.value());
		int color = blendColors(customSkyColor.value(), preset, strength * pulse);
		drawSkyCube(context, matrices, color,
				(int) Math.round(clamp01(customSkyAlpha.value().floatValue()) * 255.0D),
				skyboxDistance(client),
				customSkyMode.value() == CustomSkyMode.SATURN ? ringTilt.value() : 0.0D);
	}

	private void drawSolidSky(WorldRenderContext context, MatrixStack.Entry matrices,
			int color, double distance) {
		drawSkyCube(context, matrices, color, 255, distance, 0.0D);
	}

	private void drawSkyCube(WorldRenderContext context, MatrixStack.Entry matrices,
			int color, int alpha, double distance, double tilt) {
		VertexConsumer consumer = context.consumers().getBuffer(WorldLayers.filledBox());
		int argb = color & 0x00FFFFFF | Math.max(0, Math.min(255, alpha)) << 24;
		for (int face : NeighbourFaces.ALL) {
			int faceColor = tilt <= 0.0D ? argb
					: blendColors(argb, presetColor(CustomSkyMode.SATURN),
							Math.min(0.25D, tilt * (face + 1) * 0.01D)) & 0x00FFFFFF
							| argb & 0xFF000000;
			ShapeRenderer.drawBoxFace(consumer, matrices, face,
					-distance, -distance, -distance,
					distance, distance, distance, faceColor);
		}
	}

	private void drawAtmosphericParticles(WorldRenderContext context, MatrixStack.Entry matrices,
			Vec3d cameraPosition, double elapsed) {
		VertexConsumer consumer = context.consumers().getBuffer(WorldLayers.filledBox());
		int count = Math.round(particleAmount.value() * 1.5F);
		double wind = particleWind.value() / 100.0D;
		double windOffset = Math.sin(elapsed * wind * 0.125D) * 16.0D;
		Random random = new Random(0xA7A0C0DEL);

		for (int index = 0; index < count; index++) {
			double angle = random.nextDouble() * Math.PI * 2.0D;
			double radius = 8.0D + random.nextDouble() * 24.0D;
			double fall = (elapsed * (0.35D + random.nextDouble() * 0.35D)
					+ random.nextDouble() * 16.0D) % 16.0D;
			double x = cameraPosition.x + Math.cos(angle) * radius + windOffset;
			double y = cameraPosition.y + 8.0D - fall;
			double z = cameraPosition.z + Math.sin(angle) * radius;
			double size = particlePreset.value() == ParticlePreset.SNOW
					? 0.07D + random.nextDouble() * 0.05D
					: 0.09D + random.nextDouble() * 0.08D;
			int color = particlePreset.value() == ParticlePreset.SNOW
					? 0xFFFFFFFF : 0xFFFFA0C8;
			int argb = color & 0x00FFFFFF | 0xB0000000;

			for (int face : NeighbourFaces.ALL) {
				ShapeRenderer.drawBoxFace(consumer, matrices, face,
						x - cameraPosition.x - size, y - cameraPosition.y - size,
						z - cameraPosition.z - size,
						x - cameraPosition.x + size, y - cameraPosition.y + size,
						z - cameraPosition.z + size, argb);
			}
		}
	}

	private static int presetColor(CustomSkyMode mode) {
		return switch (mode) {
			case DRAIN -> 0xFF00A5FF;
			case NEBULA -> 0xFF9A5FFF;
			case PLASMA -> 0xFFFF5A00;
			case BLOOM -> 0xFFFF009C;
			case SATURN -> 0xFFFFB347;
			case NORTHERN_LIGHTS -> 0xFF00FFD5;
			case BLACK_HOLE -> 0xFF080018;
		};
	}

	private static int blendColors(int first, int second, double strength) {
		double fraction = Math.max(0.0D, Math.min(1.0D, strength));
		int red = (int) Math.round(((first >> 16 & 0xFF) * (1.0D - fraction)
				+ (second >> 16 & 0xFF) * fraction));
		int green = (int) Math.round(((first >> 8 & 0xFF) * (1.0D - fraction)
				+ (second >> 8 & 0xFF) * fraction));
		int blue = (int) Math.round(((first & 0xFF) * (1.0D - fraction)
				+ (second & 0xFF) * fraction));
		return 0xFF000000 | red << 16 | green << 8 | blue;
	}

	private static float blend(float original, float tint, double strength) {
		return (float) (original + (tint - original) * strength);
	}

	static float clamp01(float value) {
		return Float.isFinite(value) ? Math.max(0.0F, Math.min(1.0F, value)) : 0.0F;
	}

	private static float clampFogDistance(float value) {
		return Float.isFinite(value) ? Math.max(0.0F, Math.min(512.0F, value)) : 64.0F;
	}

	public enum CustomSkyMode {
		DRAIN, NEBULA, PLASMA, BLOOM, SATURN, NORTHERN_LIGHTS, BLACK_HOLE;

		String displayName() {
			return switch (this) {
				case DRAIN -> "Drain";
				case NEBULA -> "Nebula";
				case PLASMA -> "Plasma";
				case BLOOM -> "Bloom";
				case SATURN -> "Saturn";
				case NORTHERN_LIGHTS -> "Northern Lights";
				case BLACK_HOLE -> "Black Hole";
			};
		}
	}

	public enum ParticlePreset {
		SNOW, ROSE_PETALS;

		String displayName() {
			return this == SNOW ? "Snow" : "Rose Petals";
		}
	}

	public enum TimePreset {
		NONE, DAY, MIDNIGHT, NIGHT, CUSTOM;

		String displayName() {
			return switch (this) {
				case NONE -> "None";
				case DAY -> "Day";
				case MIDNIGHT -> "Midnight";
				case NIGHT -> "Night";
				case CUSTOM -> "Custom";
			};
		}
	}

	public enum WeatherPreset {
		NONE, SUNNY, RAINY, THUNDER, SNOWY, CUSTOM;

		String displayName() {
			return switch (this) {
				case NONE -> "None";
				case SUNNY -> "Sunny";
				case RAINY -> "Rainy";
				case THUNDER -> "Thunder";
				case SNOWY -> "Snowy";
				case CUSTOM -> "Custom";
			};
		}
	}
}
