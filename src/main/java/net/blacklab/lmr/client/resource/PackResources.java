package net.blacklab.lmr.client.resource;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.client.sound.SoundLoader;
import net.blacklab.lmr.client.sound.SoundRegistry;
import net.blacklab.lmr.client.sound.Voices;
import net.blacklab.lmr.pack.PackLibrary;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.util.ResourceLocation;

/** Gives the pictures and sounds of all packs to the game, straight from their archives. */
public class PackResources implements IResourcePack {

	private static final Set<String> DOMAINS = new HashSet<>(Arrays.asList("minecraft", LittleMaidReengaged.DOMAIN));
	private static final Pattern SOUND = Pattern.compile("sounds/voice/([0-9]{1,6})\\.ogg");

	@Override
	public InputStream getInputStream(ResourceLocation location) throws IOException {
		if (location.getNamespace().equals(LittleMaidReengaged.DOMAIN)) {
			if (location.getPath().equals("sounds.json")) {
				return new ByteArrayInputStream(soundList().toString().getBytes(StandardCharsets.UTF_8));
			}
			int number = soundNumber(location);
			if (number >= 0) {
				return SoundLoader.open(number);
			}
		} else {
			PackLibrary.Picture picture = PackLibrary.picture(location.getPath());
			if (picture != null) {
				return picture.pack().openPicture(picture.entry());
			}
		}
		throw new FileNotFoundException(location.toString());
	}

	@Override
	public boolean resourceExists(ResourceLocation location) {
		if (location.getNamespace().equals(LittleMaidReengaged.DOMAIN)) {
			return location.getPath().equals("sounds.json") ? SoundLoader.isFoundSoundpack() : soundNumber(location) >= 0;
		}
		PackLibrary.Picture picture = PackLibrary.picture(location.getPath());
		// The game already has the pictures of mods.
		return picture != null && picture.pack().origin == net.blacklab.lmr.pack.PackFile.Origin.PACK;
	}

	private static int soundNumber(ResourceLocation location) {
		Matcher matcher = SOUND.matcher(location.getPath());
		int number = matcher.matches() ? Integer.parseInt(matcher.group(1)) : -1;
		return number < SoundLoader.count() ? number : -1;
	}

	private static void addSound(JsonObject all, String name, List<String> numbers) {
		JsonArray files = new JsonArray();
		numbers.forEach(number -> files.add(LittleMaidReengaged.DOMAIN + ":voice/" + number));
		JsonObject sound = new JsonObject();
		sound.add("sounds", files);
		all.add(name, sound);
	}

	private static JsonObject soundList() {
		JsonObject all = new JsonObject();
		for (String name : SoundRegistry.getRegisteredNamesList()) {
			List<String> numbers = SoundRegistry.getPathListFromRegisteredName(name);
			if (numbers != null) {
				addSound(all, name, numbers);
			}
		}
		Voices.forEachName((name, numbers) -> addSound(all, name, numbers));
		return all;
	}

	@Override
	public Set<String> getResourceDomains() {
		return DOMAINS;
	}

	@Override
	public <T extends IMetadataSection> T getPackMetadata(MetadataSerializer serializer, String section) {
		return null;
	}

	@Override
	public BufferedImage getPackImage() throws IOException {
		throw new FileNotFoundException("pack.png");
	}

	@Override
	public String getPackName() {
		return "LittleMaidMobX packs";
	}
}
