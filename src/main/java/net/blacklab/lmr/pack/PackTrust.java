package net.blacklab.lmr.pack;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * Remembers which packs may run their models. The answer belongs to the exact content of a file: a changed file asks again.
 * An allowed pack can do everything the game can do.
 */
public final class PackTrust {

	public enum Choice {
		/** Nobody has answered yet. Treated like {@link #PICTURES}. */
		ASK,
		ALLOW,
		PICTURES,
		BLOCK
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private final Path file;
	private final Path recommendations;
	private final Map<String, Choice> choices = new LinkedHashMap<>();
	private final Map<String, String> names = new LinkedHashMap<>();
	private final Map<String, Boolean> recommended = new LinkedHashMap<>();

	public PackTrust(Path folder) {
		file = folder.resolve("pack-trust.json");
		recommendations = folder.resolve("recommended-packs.json");
	}

	/** A damaged file allows nothing. */
	public void load() throws IOException {
		choices.clear();
		names.clear();
		recommended.clear();
		if (Files.exists(recommendations)) {
			try (Reader in = Files.newBufferedReader(recommendations)) {
				for (JsonElement hash : GSON.fromJson(in, JsonArray.class)) {
					recommended.put(hash.getAsString(), true);
				}
			} catch (RuntimeException e) {
				throw new IOException(recommendations.getFileName() + " is damaged", e);
			}
		}
		if (!Files.exists(file)) {
			return;
		}
		try (Reader in = Files.newBufferedReader(file)) {
			JsonObject all = GSON.fromJson(in, JsonObject.class);
			for (Map.Entry<String, JsonElement> entry : all.entrySet()) {
				JsonObject pack = entry.getValue().getAsJsonObject();
				choices.put(entry.getKey(), Choice.valueOf(pack.get("choice").getAsString()));
				names.put(entry.getKey(), pack.get("name").getAsString());
			}
		} catch (JsonParseException | IllegalStateException | IllegalArgumentException | NullPointerException e) {
			choices.clear();
			names.clear();
			throw new IOException(file.getFileName() + " is damaged, every pack asks again", e);
		}
	}

	public void save() throws IOException {
		JsonObject all = new JsonObject();
		choices.forEach((hash, choice) -> {
			JsonObject pack = new JsonObject();
			pack.addProperty("name", names.get(hash));
			pack.addProperty("choice", choice.name());
			all.add(hash, pack);
		});
		Files.createDirectories(file.getParent());
		Path part = file.resolveSibling(file.getFileName() + ".tmp");
		try (Writer out = Files.newBufferedWriter(part)) {
			GSON.toJson(all, out);
		}
		Files.move(part, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
	}

	/** The author of a modpack has listed this file. The player still decides. */
	public boolean isRecommended(PackFile pack) {
		try {
			return !recommended.isEmpty() && recommended.containsKey(pack.hash());
		} catch (IOException e) {
			return false;
		}
	}

	public Choice of(PackFile pack) {
		if (pack.origin != PackFile.Origin.PACK) {
			return Choice.ALLOW;
		}
		if (!pack.hasCode()) {
			// Pictures and sounds only.
			return Choice.ALLOW;
		}
		try {
			return choices.getOrDefault(pack.hash(), Choice.ASK);
		} catch (IOException e) {
			return Choice.ASK;
		}
	}

	public void set(PackFile pack, Choice choice) throws IOException {
		choices.put(pack.hash(), choice);
		names.put(pack.hash(), pack.name);
	}
}
