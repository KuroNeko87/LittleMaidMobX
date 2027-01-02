package net.blacklab.lmr.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;

/** The registry is the only witness when a maid is missing, so its file must survive everything. */
class MaidRegistryTest {

	private static MaidRecord record(MaidState state) {
		MaidRecord record = new MaidRecord(new UUID(1, 2));
		record.owner = new UUID(3, 4);
		record.name = "Mirei";
		record.look = "default_Orign";
		record.color = 12;
		record.job = "Escorter";
		record.health = 19.5F;
		record.dimension = -1;
		record.position = new BlockPos(-1234567, 70, 1234567);
		record.seen = 5_000_000_000L;
		record.state = state;
		record.generation = 3;
		record.copy = new NBTTagCompound();
		record.copy.setString("id", "lmreengaged:littlemaid");
		record.copyTime = 4_999_999_000L;
		return record;
	}

	private static NBTTagCompound file(NBTTagCompound... entries) {
		NBTTagList list = new NBTTagList();
		for (NBTTagCompound entry : entries) {
			list.appendTag(entry);
		}
		NBTTagCompound file = new NBTTagCompound();
		file.setTag("Maids", list);
		return file;
	}

	private static MaidRegistry load(NBTTagCompound file) {
		MaidRegistry registry = new MaidRegistry("test");
		registry.readFromNBT(file);
		return registry;
	}

	@Test
	void anEntrySurvivesSavingAndLoading() {
		NBTTagCompound file = file(record(MaidState.NOT_FOUND).write());
		assertEquals(file, load(file).writeToNBT(new NBTTagCompound()));
	}

	@Test
	void aMaidWithoutOwnerOrCopyIsAllowed() {
		MaidRecord record = new MaidRecord(new UUID(5, 6));
		MaidRecord loaded = load(file(record.write())).get(record.maid);
		assertNull(loaded.owner);
		assertNull(loaded.copy);
		assertFalse(loaded.canBeRecovered());
	}

	@Test
	void sheIsNotInTheWorldWhenTheGameStarts() {
		assertEquals(MaidState.UNLOADED, load(file(record(MaidState.LOADED).write())).get(new UUID(1, 2)).state);
	}

	@Test
	void afterACrashDuringRevivalSheIsStillReviving() {
		assertEquals(MaidState.REVIVING, load(file(record(MaidState.REVIVING).write())).get(new UUID(1, 2)).state);
	}

	@Test
	void anUnreadableEntryDoesNotHurtTheOthersAndIsKept() {
		NBTTagCompound broken = new NBTTagCompound();
		broken.setString("Name", "nobody");
		NBTTagCompound file = file(broken, record(MaidState.UNLOADED).write());
		MaidRegistry registry = load(file);
		assertEquals(1, registry.all().size());
		NBTTagList saved = registry.writeToNBT(new NBTTagCompound()).getTagList("Maids", 10);
		assertEquals(2, saved.tagCount());
		assertEquals(broken, saved.getCompoundTagAt(1));
	}

	@Test
	void anUnknownStateDoesNotDeclareHerDead() {
		NBTTagCompound entry = record(MaidState.DEAD).write();
		entry.setString("State", "SOMETHING_NEW");
		assertEquals(MaidState.UNLOADED, load(file(entry)).get(new UUID(1, 2)).state);
	}

	@Test
	void onlyMissingMaidsCanBeRecovered() {
		for (MaidState state : MaidState.values()) {
			assertEquals(state == MaidState.NOT_FOUND || state == MaidState.REMOVED || state == MaidState.IN_CONTRACT, record(state).canBeRecovered(), state.name());
		}
	}

	@Test
	void theListCannotBeChangedFromOutside() {
		assertThrows(UnsupportedOperationException.class, () -> load(file(record(MaidState.DEAD).write())).all().clear());
		assertTrue(load(new NBTTagCompound()).all().isEmpty());
	}
}
