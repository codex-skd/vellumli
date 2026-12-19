package com.skd.vellumli.forge.xplat;

import net.minecraftforge.fml.ModContainer;

import com.skd.vellumli.xplat.XplatModContainer;

import org.apache.commons.io.function.IOSupplier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class ForgeXplatModContainer implements XplatModContainer {
	private final ModContainer container;

	public ForgeXplatModContainer(ModContainer container) {
		this.container = container;
	}

	@Override
	public String getId() {
		return container.getModId();
	}

	@Override
	public String getName() {
		return container.getModInfo().getDisplayName();
	}

	@Override
	public void visit(String basePath, Visitor visitor) {
		Path root;
		try {
			root = container.getModInfo().getOwningFile().getFile().getSecureJar().getRootPath();
		} catch (Exception e) {
			return;
		}
		Path base = root.resolve(basePath);
		if (!Files.exists(base)) {
			return;
		}
		try (Stream<Path> stream = Files.walk(base)) {
			stream.filter(Files::isRegularFile).forEach(file -> {
				Path relative = root.relativize(file);
				visitor.visit(relative, () -> Files.newInputStream(file));
			});
		} catch (IOException ignored) {
		}
	}
}
