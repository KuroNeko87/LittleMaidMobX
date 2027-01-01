package net.blacklab.lmr.pack.old;

import net.minecraft.util.math.MathHelper;

/** A direction or place, as in Minecraft 1.6. */
public class OldVector {

	public final double x;
	public final double y;
	public final double z;

	private OldVector(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public static OldVector of(double x, double y, double z) {
		return new OldVector(x, y, z);
	}

	/** From here to the other. Not the other way round. */
	public OldVector to(OldVector other) {
		return new OldVector(other.x - x, other.y - y, other.z - z);
	}

	public OldVector normalize() {
		double length = MathHelper.sqrt(x * x + y * y + z * z);
		return length < 1.0E-4D ? new OldVector(0, 0, 0) : new OldVector(x / length, y / length, z / length);
	}

	public OldVector cross(OldVector other) {
		return new OldVector(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
	}
}
