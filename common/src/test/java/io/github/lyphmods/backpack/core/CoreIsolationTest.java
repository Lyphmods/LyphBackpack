package io.github.lyphmods.backpack.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Enforces the handbook rule that the {@code core} package is plain Java: no Minecraft and no
 * loader import, so its logic survives game updates and stays unit-testable.
 */
class CoreIsolationTest {
	private static final Path CORE_SOURCES = Path.of("src/main/java/io/github/lyphmods/backpack/core");
	private static final Pattern FORBIDDEN_IMPORT =
			Pattern.compile("^import\\s+(static\\s+)?(net\\.minecraft|com\\.mojang|net\\.fabricmc|net\\.neoforged)\\.",
					Pattern.MULTILINE);

	@Test
	void coreImportsNoMinecraftNorLoaderClass() throws IOException {
		if (!Files.isDirectory(CORE_SOURCES)) {
			return;
		}
		List<Path> offenders;
		try (Stream<Path> files = Files.walk(CORE_SOURCES)) {
			offenders = files.filter(file -> file.toString().endsWith(".java"))
					.filter(CoreIsolationTest::hasForbiddenImport)
					.toList();
		}
		assertTrue(offenders.isEmpty(), "core must stay plain Java, offending files: " + offenders);
	}

	private static boolean hasForbiddenImport(Path file) {
		try {
			return FORBIDDEN_IMPORT.matcher(Files.readString(file)).find();
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}
}
