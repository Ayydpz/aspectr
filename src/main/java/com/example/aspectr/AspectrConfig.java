package com.ayydpz.aspectr;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AspectrConfig {
	public static final float MIN_RATIO = 0.75f;
	public static final float MAX_RATIO = 2.40f;

	private static final Path CONFIG_PATH = FabricLoader.getInstance()
			.getConfigDir()
			.resolve("aspectr.properties");

	// 0.0f = Native monitor/window aspect ratio
	private static float aspectRatio = 0.0f;

	private AspectrConfig() {}

	public static float getAspectRatio() {
		return aspectRatio;
	}

	public static boolean isNative() {
		return aspectRatio <= 0.0f;
	}

	public static void setAspectRatio(float value) {
		aspectRatio = value <= 0.0f ? 0.0f : Math.max(MIN_RATIO, Math.min(MAX_RATIO, value));
		save();
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			return;
		}
		Properties props = new Properties();
		try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
			props.load(in);
			float parsed = Float.parseFloat(props.getProperty("aspectRatio", "0.0"));
			aspectRatio = parsed <= 0.0f ? 0.0f : Math.max(MIN_RATIO, Math.min(MAX_RATIO, parsed));
		} catch (IOException | NumberFormatException ignored) {
			aspectRatio = 0.0f;
		}
	}

	public static void save() {
		Properties props = new Properties();
		props.setProperty("aspectRatio", Float.toString(aspectRatio));
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
				props.store(out, "Aspectr Configuration");
			}
		} catch (IOException ignored) {
		}
	}
}
