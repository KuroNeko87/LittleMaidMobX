package net.blacklab.lmr.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

import net.blacklab.lmr.rules.Choices;
import net.blacklab.lmr.rules.Preset;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.rules.Rules;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

/** For operators: shows what the registry knows, brings missing maids back, and sets the rules. */
public class CommandMaids extends CommandBase {

	private static final int PAGE = 10;

	@Override
	public String getName() {
		return "lmmx";
	}

	@Override
	public String getUsage(ICommandSender sender) {
		return "/lmmx list [page] | missing | info <id> | recover <id> [confirm] | rules | preset <Classic|Enhanced> | rule <name> <preset|on|off>";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
		MaidRegistry registry = MaidRegistry.of(server.getWorld(0));
		String action = args.length == 0 ? "" : args[0];
		if (action.equals("list") && args.length <= 2) {
			List<MaidRecord> maids = new ArrayList<>(registry.all());
			int pages = Math.max(1, (maids.size() + PAGE - 1) / PAGE);
			int page = args.length == 2 ? parseInt(args[1], 1, pages) : 1;
			say(sender, maids.size() + " maids, page " + page + " of " + pages + ". Maids appear here once their area has been loaded.");
			maids.stream().skip((page - 1L) * PAGE).limit(PAGE).forEach(maid -> say(sender, line(maid)));
		} else if (action.equals("missing") && args.length == 1) {
			List<MaidRecord> maids = new ArrayList<>(registry.all());
			maids.removeIf(maid -> maid.state != MaidState.NOT_FOUND && maid.state != MaidState.REMOVED);
			say(sender, maids.isEmpty() ? "No maid is missing." : maids.size() + " missing:");
			maids.forEach(maid -> say(sender, line(maid)));
		} else if (action.equals("info") && args.length == 2) {
			MaidRecord maid = find(registry, args[1]);
			say(sender, line(maid));
			say(sender, "ID " + maid.maid + ", employer " + maid.owner);
			say(sender, "Job " + maid.job + ", health " + maid.health + ", look " + maid.look + ", recovered " + maid.generation + " times");
			say(sender, maid.copy == null ? "No copy of her data." : "Copy of her data: " + age(server, maid.copyTime) + " old.");
		} else if (action.equals("recover") && (args.length == 2 || args.length == 3 && args[2].equals("confirm"))) {
			recover(server, sender, registry, find(registry, args[1]), args.length == 3);
		} else if (action.equals("rules") && args.length == 1) {
			Choices choices = Rules.now();
			say(sender, "Preset: " + choices.preset.key);
			for (Rule rule : Rule.values()) {
				say(sender, rule.key + ": " + Choices.word(choices.isOn(rule)) + (choices.own(rule) == null ? " (preset)" : ""));
			}
		} else if (action.equals("preset") && args.length == 2 && Preset.byKey(args[1]) != null) {
			Rules.change(Rules.now().with(Preset.byKey(args[1])));
			notifyCommandListener(sender, this, "Preset: %s", Rules.now().preset.key);
		} else if (action.equals("rule") && args.length == 3 && Rule.byKey(args[1]) != null) {
			Rule rule = Rule.byKey(args[1]);
			try {
				Rules.change(Rules.now().with(rule, Choices.parse(args[2])));
			} catch (IllegalArgumentException e) {
				throw new WrongUsageException(getUsage(sender));
			}
			notifyCommandListener(sender, this, "%s: %s", rule.key, Choices.word(rule.isOn()));
		} else {
			throw new WrongUsageException(getUsage(sender));
		}
	}

	private void recover(MinecraftServer server, ICommandSender sender, MaidRegistry registry, MaidRecord maid, boolean confirmed) throws CommandException {
		if (!maid.canBeRecovered()) {
			throw new CommandException("%s cannot be recovered: %s", maid.name, maid.copy == null ? "there is no copy of her data" : "she is not missing (" + state(maid) + ")");
		}
		if (!confirmed) {
			say(sender, maid.name + " will appear here as she was " + age(server, maid.copyTime) + " ago, with the items she had then.");
			if (maid.state == MaidState.REMOVED) {
				say(sender, "She was taken without dying. If another mod is carrying her, put her down there instead.");
			}
			if (maid.state == MaidState.IN_CONTRACT) {
				say(sender, "Her contract is being transferred. It becomes worthless, and she works for her former employer again.");
			}
			say(sender, "To do it: /lmmx recover " + shortId(maid) + " confirm");
			return;
		}
		if (sender.getCommandSenderEntity() == null) {
			throw new CommandException("Stand where she should appear and use the command there.");
		}
		Vec3d place = sender.getPositionVector();
		if (registry.recover(maid, (WorldServer) sender.getEntityWorld(), place.x, place.y, place.z) == null) {
			throw new CommandException("%s could not be recovered. Her entry is unchanged.", maid.name);
		}
		notifyCommandListener(sender, this, "%s was recovered.", maid.name);
	}

	private static MaidRecord find(MaidRegistry registry, String id) throws CommandException {
		List<MaidRecord> found = new ArrayList<>();
		for (MaidRecord maid : registry.all()) {
			if (maid.maid.toString().startsWith(id.toLowerCase(Locale.ROOT))) {
				found.add(maid);
			}
		}
		if (found.size() != 1) {
			throw new CommandException(found.isEmpty() ? "No maid has an ID that starts with %s." : "Several maids have an ID that starts with %s.", id);
		}
		return found.get(0);
	}

	private static String line(MaidRecord maid) {
		return shortId(maid) + " " + maid.name + ": " + state(maid) + ", dimension " + maid.dimension + " at "
				+ maid.position.getX() + " " + maid.position.getY() + " " + maid.position.getZ();
	}

	private static String shortId(MaidRecord maid) {
		return maid.maid.toString().substring(0, 8);
	}

	private static String state(MaidRecord maid) {
		return maid.state.name().toLowerCase(Locale.ROOT).replace('_', ' ');
	}

	private static String age(MinecraftServer server, long time) {
		long minutes = Math.max(0, server.getWorld(0).getTotalWorldTime() - time) / 1200;
		return minutes < 120 ? minutes + " minutes" : minutes / 60 + " hours";
	}

	private static void say(ICommandSender sender, String text) {
		sender.sendMessage(new TextComponentString(text));
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
		if (args.length == 1) {
			return getListOfStringsMatchingLastWord(args, "list", "missing", "info", "recover", "rules", "preset", "rule");
		}
		if (args.length == 2 && args[0].equals("preset")) {
			return getListOfStringsMatchingLastWord(args, Preset.CLASSIC.key, Preset.ENHANCED.key);
		}
		if (args.length == 2 && args[0].equals("rule")) {
			List<String> keys = new ArrayList<>();
			for (Rule rule : Rule.values()) {
				keys.add(rule.key);
			}
			return getListOfStringsMatchingLastWord(args, keys);
		}
		if (args.length == 3 && args[0].equals("rule")) {
			return getListOfStringsMatchingLastWord(args, "preset", "on", "off");
		}
		if (args.length == 2 && (args[0].equals("info") || args[0].equals("recover"))) {
			List<String> ids = new ArrayList<>();
			MaidRegistry.of(server.getWorld(0)).all().forEach(maid -> ids.add(shortId(maid)));
			return getListOfStringsMatchingLastWord(args, ids);
		}
		return Collections.emptyList();
	}
}
