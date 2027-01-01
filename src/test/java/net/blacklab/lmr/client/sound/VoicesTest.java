package net.blacklab.lmr.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import net.blacklab.lmr.client.sound.Voices.Voice;
import net.blacklab.lmr.util.EnumSound;

class VoicesTest {

	private static Voice voice(String look, String prefix, SoundRegistry sounds) {
		return new Voice("pack:test", "test", "test.zip", look, sounds, prefix);
	}

	private static SoundRegistry registry(String look, String file) {
		SoundRegistry sounds = new SoundRegistry();
		sounds.addName(EnumSound.attack, look, -1, "Attack");
		sounds.addPath("attack", file);
		return sounds;
	}

	@Test
	void twoPacksMayUseTheSameName() {
		Voice first = voice(null, "voice0.", registry(SoundRegistry.DEFAULT_TEXTURE_REGISTRATION_KEY, "1"));
		Voice second = voice(null, "voice1.", registry(SoundRegistry.DEFAULT_TEXTURE_REGISTRATION_KEY, "2"));
		assertEquals("voice0.attack", Voices.line(first, EnumSound.attack, "any", 12).event());
		assertEquals("voice1.attack", Voices.line(second, EnumSound.attack, "any", 12).event());
	}

	@Test
	void voiceOfOneLookFitsEveryMaid() {
		Voice voice = voice("Sakura_Orign", "voice0.", registry("Sakura_Orign", "1"));
		assertEquals("voice0.attack", Voices.line(voice, EnumSound.attack, "default_Orign", 3).event());
		assertNull(Voices.line(voice, EnumSound.death, "default_Orign", 3));
	}

	@Test
	void missingVoiceIsNotFound() {
		assertNull(Voices.find("pack:not_here"));
	}
}
