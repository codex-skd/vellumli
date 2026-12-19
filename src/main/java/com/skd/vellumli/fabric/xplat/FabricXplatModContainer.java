package com.skd.vellumli.fabric.xplat;

import net.fabricmc.loader.api.ModContainer;

import com.skd.vellumli.xplat.XplatModContainer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FabricXplatModContainer implements XplatModContainer {
	private final ModContainer container;

	public FabricXplatModContainer(ModContainer container) {
		this.container = container;
	}

	@Override
	public String getId() {
		return container.getMetadata().getId();
	}

	@Override
	public String getName() {
		return container.getMetadata().getName();
	}

	@Override
	public void visit(String basePath, Visitor visitor) {
		for (Path root : container.getRootPaths()) {
			Path dir = root.resolve(basePath);
			if (!Files.exists(dir)) {
				continue;
			}
			try (Stream<Path> stream = Files.walk(dir)) {
				for (Path path : (Iterable<Path>) stream::iterator) {
					if (!Files.isRegularFile(path)) {
						continue;
					}
					Path relative = root.relativize(path);
					visitor.visit(relative, () -> Files.newInputStream(path));
				}
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}
}
