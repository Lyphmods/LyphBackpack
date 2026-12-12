package io.github.lyphmods.backpack;

/**
 * A corner of the screen, for the compass display (SPEC.md §15). Lives beside the options rather
 * than in client code because the options are built on both sides.
 */
public enum HudCorner {
	TOP_LEFT(false, false),
	TOP_RIGHT(true, false),
	BOTTOM_LEFT(false, true),
	BOTTOM_RIGHT(true, true);

	private final boolean right;
	private final boolean bottom;

	HudCorner(boolean right, boolean bottom) {
		this.right = right;
		this.bottom = bottom;
	}

	/** Left edge of a {@code size}-wide element {@code margin} away from this corner's sides. */
	public int x(int screenWidth, int size, int margin) {
		return right ? screenWidth - margin - size : margin;
	}

	/** Top edge of a {@code size}-high element {@code margin} away from this corner's sides. */
	public int y(int screenHeight, int size, int margin) {
		return bottom ? screenHeight - margin - size : margin;
	}
}
