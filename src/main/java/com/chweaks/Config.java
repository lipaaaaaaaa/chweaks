package com.chweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Config {
	private static final Logger LOGGER = LoggerFactory.getLogger("chweaks");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance = new Config();

	public boolean fullbright = false;
	public boolean blockHotbarScroll = false;
	public boolean alternateBindings = false;
	public boolean alwaysSprint = false;
	public Map<String, String> alternateBinds = new LinkedHashMap<>();
	private transient int revision;

	public static Config get() {
		return instance;
	}

	public static void load() {
		Path path = path();
		boolean canSave = true;

		if (Files.exists(path)) {
			boolean readFailed = false;
			try (Reader reader = Files.newBufferedReader(path)) {
				Config loaded = GSON.fromJson(reader, Config.class);
				if (loaded != null) {
					if (loaded.alternateBinds == null) {
						loaded.alternateBinds = new LinkedHashMap<>();
					}
					loaded.revision = 1;
					instance = loaded;
					return;
				}
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("failed to read config", e);
				readFailed = true;
			}

			if (!readFailed) {
				LOGGER.warn("config is empty");
			}

			// keep the broken file next to the new one instead of overwriting it
			canSave = backupInvalidConfig(path);
		}

		instance = new Config();
		instance.revision = 1;
		if (canSave) {
			instance.save();
		}
	}

	private static boolean backupInvalidConfig(Path path) {
		String name = path.getFileName().toString();
		Path backup = path.resolveSibling(name + ".bak");
		int index = 1;

		// never replace an older backup
		while (Files.exists(backup)) {
			backup = path.resolveSibling(name + ".bak." + index);
			index++;
		}

		try {
			Files.move(path, backup);
			return true;
		} catch (IOException e) {
			LOGGER.warn("failed to back up invalid config", e);
			return false;
		}
	}

	public void save() {
		Path path = path();

		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("failed to write config", e);
		}
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("chweaks.json");
	}

	public int revision() {
		return this.revision;
	}

	public String getAlternate(String mappingName) {
		String token = this.alternateBinds.get(mappingName);
		return token == null ? "" : token;
	}

	public void setAlternate(String mappingName, String token) {
		if (token == null || token.isEmpty()) {
			this.alternateBinds.remove(mappingName);
		} else {
			this.alternateBinds.put(mappingName, token);
		}

		this.revision++;
		this.save();
	}
}
