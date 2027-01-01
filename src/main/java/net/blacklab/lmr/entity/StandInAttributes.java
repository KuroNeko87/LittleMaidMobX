package net.blacklab.lmr.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.entity.ai.attributes.AttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;

/**
 * What her stand-in player can do: her own values, and those that only players have. Other mods give every player more of
 * them and expect to find them again.
 */
public class StandInAttributes extends AttributeMap {

	private final AbstractAttributeMap hers;
	private final AbstractAttributeMap ofPlayer;

	public StandInAttributes(AbstractAttributeMap hers, AbstractAttributeMap ofPlayer) {
		this.hers = hers;
		this.ofPlayer = ofPlayer;
		// Epic Fight Mod sets the weight of a player when he enters the world, which a stand-in never does. Whoever weighs
		// nothing is thrown out of the world by the first blow.
		IAttributeInstance weight = ofPlayer.getAttributeInstanceByName("weight");
		if (weight != null && weight.getBaseValue() <= 0D) {
			weight.setBaseValue(hers.getAttributeInstance(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() * 2D);
		}
	}

	@Override
	public ModifiableAttributeInstance getAttributeInstance(IAttribute attribute) {
		IAttributeInstance found = hers.getAttributeInstance(attribute);
		return (ModifiableAttributeInstance) (found != null ? found : ofPlayer.getAttributeInstance(attribute));
	}

	@Override
	public ModifiableAttributeInstance getAttributeInstanceByName(String name) {
		IAttributeInstance found = hers.getAttributeInstanceByName(name);
		return (ModifiableAttributeInstance) (found != null ? found : ofPlayer.getAttributeInstanceByName(name));
	}

	@Override
	public IAttributeInstance registerAttribute(IAttribute attribute) {
		return ofPlayer.registerAttribute(attribute);
	}

	/** Hers only: these are the ones that are saved and sent. */
	@Override
	public java.util.Collection<IAttributeInstance> getAllAttributes() {
		return hers.getAllAttributes();
	}

	@Override
	public void onAttributeModified(IAttributeInstance instance) {
		hers.onAttributeModified(instance);
	}
}
