package net.blacklab.lmr.pack.old;

/** A corner with its place in the picture, as in Minecraft 1.6. */
public class OldVertex {

	public OldVector place;
	public float u;
	public float v;

	public OldVertex(float x, float y, float z, float u, float v) {
		this(OldVector.of(x, y, z), u, v);
	}

	private OldVertex(OldVector place, float u, float v) {
		this.place = place;
		this.u = u;
		this.v = v;
	}

	public OldVertex at(float u, float v) {
		return new OldVertex(place, u, v);
	}
}
