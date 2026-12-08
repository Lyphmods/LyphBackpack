package io.github.lyphmods.backpack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loader-independent entry point: each loader module calls {@link #init()} once at startup,
 * so registration and wiring live in common code and are written only once.
 */
public final class LyphBackpack {
	public static final String MOD_ID = "lyph_backpack";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private LyphBackpack() {
	}

	public static void init() {
		LOG.info("LyphBackpack loaded");
	}
}
