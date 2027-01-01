package net.blacklab.lmr.gametest;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.blacklab.lmr.rules.Preset;
import net.blacklab.lmr.rules.Choices;
import net.blacklab.lmr.rules.Rules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.layout.PatternLayout;

/**
 * Runs all tests on a dedicated server, writes a report and stops it. Started by "gradlew gameTest", which starts the
 * server twice: the second time looks only at what was saved.
 */
@Mod(modid = "lmmxgametest", name = "LittleMaidMobX game tests", version = "1", dependencies = "required-after:lmreengaged", acceptableRemoteVersions = "*")
public class GameTests {

	static final Logger LOG = LogManager.getLogger("GameTest");

	private static final File REPORT = new File(System.getProperty("lmmx.gametest.report", "gametest.xml"));
	private static final boolean AGAIN = Boolean.getBoolean("lmmx.gametest.again");
	/** Only tests whose ID or text contains this. */
	private static final String ONLY = System.getProperty("lmmx.gametest.only", "").toLowerCase(java.util.Locale.ROOT);
	/** How much faster than a normal game. What a test finds does not depend on it, all times are counted in ticks. */
	private static final int SPEED = Integer.getInteger("lmmx.gametest.speed", 10);
	private static final int ROW = 8;

	private final List<GameTest> tests = new ArrayList<>();
	private final List<GameTest> running = new ArrayList<>();
	private final List<String> errors = Collections.synchronizedList(new ArrayList<>());
	private final Endurance.Times times = new Endurance.Times();
	private MinecraftServer server;
	private Preset preset;
	private int pens;
	private int pause;
	private boolean over;

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		ForgeChunkManager.setForcedChunkLoadingCallback(this, (tickets, world) -> {});
		AbstractAppender listener = new AbstractAppender("gametest", null, PatternLayout.createDefaultLayout()) {
			@Override
			public void append(LogEvent entry) {
				String from = entry.getLoggerName();
				if (entry.getLevel().isMoreSpecificThan(Level.ERROR) && !from.equals(LOG.getName())) {
					String text = entry.getMessage().getFormattedMessage();
					if (from.toLowerCase(java.util.Locale.ROOT).contains("maid") || from.contains("lmr") || text.contains("lmreengaged") || mentionsUs(entry.getThrown())) {
						errors.add(text + (entry.getThrown() == null ? "" : " " + entry.getThrown()));
					}
				}
			}
		};
		listener.start();
		((org.apache.logging.log4j.core.Logger) LogManager.getRootLogger()).addAppender(listener);
	}

	private static boolean mentionsUs(Throwable thrown) {
		if (thrown != null) {
			for (StackTraceElement line : thrown.getStackTrace()) {
				if (line.getClassName().startsWith("net.blacklab.lmr.") && !line.getClassName().startsWith("net.blacklab.lmr.gametest.")) {
					return true;
				}
			}
			return mentionsUs(thrown.getCause());
		}
		return false;
	}

	@Mod.EventHandler
	public void started(FMLServerStartedEvent event) {
		server = FMLCommonHandler.instance().getMinecraftServerInstance();
		for (String command : new String[] { "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamerule doMobLoot false",
				"gamerule randomTickSpeed 0", "gamerule sendCommandFeedback false", "gamerule logAdminCommands false", "time set 6000",
				"weather clear 1000000", "difficulty 1" }) {
			server.getCommandManager().executeCommand(server, command);
		}
		if (AGAIN) {
			tests.addAll(Saved.afterRestart(DimensionManager.getWorld(0)));
		} else if (Endurance.MINUTES > 0) {
			tests.addAll(Endurance.all());
			server.getCommandManager().executeCommand(server, "gamerule randomTickSpeed 3");
		} else {
			tests.addAll(Tests.all());
			if (!OtherMods.present()) {
				// Other mods add something of their own to creatures and items.
				tests.addAll(OldWorlds.all());
			}
			tests.addAll(OtherMods.all());
			tests.removeIf(test -> !(test.id + " " + test.text).toLowerCase(java.util.Locale.ROOT).contains(ONLY));
			tests.addAll(Saved.beforeRestart());
		}
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			times.before();
			return;
		}
		if (over) {
			return;
		}
		if (Endurance.MINUTES > 0) {
			times.after(DimensionManager.getWorld(0));
		}
		// The server thinks it is late and goes on without a pause.
		Field time = ObfuscationReflectionHelper.findField(MinecraftServer.class, "field_175591_ab");
		try {
			time.setLong(server, time.getLong(server) - 50L * (SPEED - 1));
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
		if (pause > 0) {
			pause--;
			return;
		}
		if (running.isEmpty() && !startNext()) {
			over = true;
			finish();
			return;
		}
		for (GameTest test : new ArrayList<>(running)) {
			if (!test.finished) {
				test.tick();
			}
			if (test.finished) {
				LOG.info("{} {} {}{}", test.failure == null ? "passed" : "FAILED", test.id, test.text, test.failure == null ? "" : ": " + test.failure);
				if (test.pen != null && !test.stays) {
					test.pen.clear();
				}
				running.remove(test);
			}
		}
	}

	/** As late as possible: nothing changes between this and the last save of the world. */
	@Mod.EventHandler
	public void stopping(FMLServerStoppingEvent event) throws IOException {
		if (!AGAIN && Endurance.MINUTES == 0) {
			Saved.remember();
		}
	}

	/** All tests of one preset side by side. */
	private boolean startNext() {
		List<GameTest> next = new ArrayList<>();
		for (GameTest test : tests) {
			if (!test.finished && test.going == null && (preset == null || test.preset == preset)) {
				next.add(test);
			}
		}
		if (next.isEmpty()) {
			if (preset == Preset.ENHANCED) {
				return false;
			}
			preset = preset == null ? Preset.CLASSIC : Preset.ENHANCED;
			Rules.change(new Choices(preset));
			LOG.info("Preset {}", preset.key);
			pause = 5;
			return true;
		}
		if (preset == null) {
			preset = Preset.CLASSIC;
			Rules.change(new Choices(preset));
			next.removeIf(test -> test.preset != preset);
		}
		WorldServer world = DimensionManager.getWorld(0);
		for (GameTest test : next) {
			int number = pens++;
			// Some below zero, where rounding goes wrong first.
			int x = 8 + (number % ROW - ROW / 2) * Pen.DISTANCE;
			int z = 8 + (number / ROW - 2) * Pen.DISTANCE;
			load(world, x, z);
			test.start(new Pen(world, number, x, z));
			running.add(test);
		}
		return true;
	}

	private void load(WorldServer world, int x, int z) {
		ForgeChunkManager.Ticket ticket = ForgeChunkManager.requestTicket(this, world, ForgeChunkManager.Type.NORMAL);
		for (int cx = (x >> 4) - 1; cx <= (x >> 4) + 1; cx++) {
			for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
				if (ticket != null) {
					ForgeChunkManager.forceChunk(ticket, new ChunkPos(cx, cz));
				}
				world.getChunkProvider().provideChunk(cx, cz);
			}
		}
	}

	private void finish() {
		GameTest quiet = new GameTest(Preset.CLASSIC, "ALL", "No error of the mod in the log", 1, pen -> null);
		quiet.finished = true;
		quiet.failure = errors.isEmpty() ? null : errors.size() + " errors, the first: " + errors.get(0);
		tests.add(quiet);
		int failed = 0;
		for (GameTest test : tests) {
			failed += test.failure == null ? 0 : 1;
		}
		LOG.info("{} tests, {} failed{}", tests.size(), failed, quiet.failure == null ? "" : ". " + quiet.failure);
		try {
			write(failed);
		} catch (IOException e) {
			LOG.error("The report cannot be written", e);
		}
		server.initiateShutdown();
	}

	/** As JUnit does it, for build servers and editors. */
	private void write(int failed) throws IOException {
		if (REPORT.getParentFile() != null) {
			Files.createDirectories(REPORT.getParentFile().toPath());
		}
		try (PrintWriter out = new PrintWriter(REPORT, StandardCharsets.UTF_8.name())) {
			out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
			out.printf("<testsuite name=\"%s\" tests=\"%d\" failures=\"%d\">%n", AGAIN ? "after a restart" : "game", tests.size(), failed);
			for (GameTest test : tests) {
				out.printf(java.util.Locale.ROOT, "  <testcase classname=\"%s.%s\" name=\"%s\" time=\"%.1f\"", test.preset.key, xml(test.id), xml(test.text), test.ticks / 20F);
				out.println(test.failure == null ? "/>" : ">\n    <failure message=\"" + xml(test.failure) + "\"/>\n  </testcase>");
			}
			out.println("</testsuite>");
		}
	}

	private static String xml(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace("\"", "&quot;").replaceAll("[\\x00-\\x1f]", " ");
	}
}
