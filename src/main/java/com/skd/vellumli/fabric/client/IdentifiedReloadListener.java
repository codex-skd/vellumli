package com.skd.vellumli.fabric.client;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Wraps a vanilla reload listener so it can be registered through Fabric's {@code ResourceManagerHelper}.
 */
public class IdentifiedReloadListener implements IdentifiableResourceReloadListener {
	private final ResourceLocation id;
	private final PreparableReloadListener delegate;
	private final Collection<ResourceLocation> dependencies;

	public IdentifiedReloadListener(ResourceLocation id, PreparableReloadListener delegate) {
		this(id, delegate, Collections.emptyList());
	}

	public IdentifiedReloadListener(ResourceLocation id, PreparableReloadListener delegate, Collection<ResourceLocation> dependencies) {
		this.id = id;
		this.delegate = delegate;
		this.dependencies = dependencies;
	}

	@Override
	public ResourceLocation getFabricId() {
		return id;
	}

	@Override
	public Collection<ResourceLocation> getFabricDependencies() {
		return dependencies;
	}

	@Override
	public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepareProfiler,
			ProfilerFiller applyProfiler, Executor backgroundExecutor, Executor gameExecutor) {
		return delegate.reload(barrier, manager, prepareProfiler, applyProfiler, backgroundExecutor, gameExecutor);
	}

	@Override
	public String getName() {
		return delegate.getName();
	}
}
