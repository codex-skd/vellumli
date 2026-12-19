package com.skd.vellumli.fabric.xplat;

import net.fabricmc.loader.api.ModContainer;

import com.skd.vellumli.xplat.XplatModContainer;

import java.nio.file.Path;
import java.util.List;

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
	public Path getPath(String s) {
		return container.findPath(s).orElseThrow();
	}

	@Override
	public List<Path> getRootPaths() {
		return container.getRootPaths();
	}
}
