package io.github.lyphmods.backpack.platform;

import net.minecraft.resources.ResourceKey;

/**
 * Registers one value in a game registry. Each loader supplies its own way (Fabric registers
 * directly, NeoForge inside its {@code RegisterEvent}), so the list of content lives once in
 * common code.
 */
@FunctionalInterface
public interface Registrar<T> {
	void register(ResourceKey<T> key, T value);
}
