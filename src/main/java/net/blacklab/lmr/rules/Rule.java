package net.blacklab.lmr.rules;

import net.minecraft.world.World;

/** What differs between the presets. Each can also be set by itself. The server decides, see {@link Rules}. */
public enum Rule {

	DYES("UseUpDyes", true, false, "A new colour costs one dye."),
	TRACER("TracerCostsRedstone", true, false, "Following redstone costs one redstone dust."),
	BOOST_SUGAR("BoostUsesMoreSugar", false, true, "With a boost of 3 she eats three pieces of sugar at once for her salary and to heal. Without this, always one."),
	FIRST_SLOTS("ProtectFirstSlots", false, true, "The first nine slots of a newly hired maid are protected."),
	PROTECT("ProtectEachOther", false, true, "She fights first whoever attacks her, then whoever attacks you, then whoever attacks your other maids. Without this, whoever is next to you."),
	CALL("CallMaids", false, true, "Maids can be called from the Maid Manager."),
	FAR_ORDERS("OrdersForFarMaids", false, true, "\"Wait\" and \"go on\" can be given to maids who are far away. They obey as soon as they are in the world again."),
	TELEPORT("TeleportToOwner", true, true, "A maid who cannot walk to you appears beside you."),
	CREATURES("CreatureLooks", false, true, "A maid may look like a creature of the game or of another mod."),
	TOTEM("MaidTotem", false, true, "The maid's totem can be crafted. In her inventory it saves her life once."),
	SHIELD("BlockWithShield", false, true, "With a shield in her other hand she blocks blows and arrows from the front, at most one in two seconds."),
	HOTBAR("RefillHotbar", false, true, "A maid who follows you refills stacks in your hotbar that are less than half full, from her unprotected slots."),
	SORT("SortIntoChests", false, true, "A full maid looks first for chests that already hold the same items."),
	BREED("BreedAnimals", false, true, "A maid with wheat or seeds in her hand breeds animals, up to BreedLimit of a kind."),
	GUARD("GuardPlace", false, true, "Maids can guard the place where they stand: they fight around it and go back to it."),
	OTHER_CHESTS("OtherChests", false, true, "A full maid also uses the chests and drawers of other mods that are named in ChestBlocks. Drawers only get what they already hold."),
	CONTRACT("MaidContracts", false, true, "The contract of a maid with an empty inventory can be transferred. Whoever uses it on the ground is her new employer."),
	WELCOME("WelcomeBack", false, true, "A maid who has not had you near for a long time, see WelcomeAfter, welcomes you back.");

	/** In the settings file. */
	public final String key;
	public final String comment;
	private final boolean classic;
	private final boolean enhanced;

	Rule(String key, boolean classic, boolean enhanced, String comment) {
		this.key = key;
		this.classic = classic;
		this.enhanced = enhanced;
		this.comment = comment;
	}

	public boolean in(Preset preset) {
		return preset == Preset.ENHANCED ? enhanced : classic;
	}

	/** For the server and for the world of a single player. */
	public boolean isOn() {
		return Rules.now().isOn(this);
	}

	/** For code that runs on both sides. */
	public boolean isOn(World world) {
		return world.isRemote ? isOnHere() : isOn();
	}

	/** For screens: what the server this player is on has told him. */
	public boolean isOnHere() {
		return Rules.here(this);
	}

	public static Rule byKey(String key) {
		for (Rule rule : values()) {
			if (rule.key.equalsIgnoreCase(key)) {
				return rule;
			}
		}
		return null;
	}
}
