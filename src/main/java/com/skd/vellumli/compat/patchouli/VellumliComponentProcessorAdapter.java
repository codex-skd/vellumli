package com.skd.vellumli.compat.patchouli;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.Level;

import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IComponentProcessor;
import vazkii.patchouli.api.IVariableProvider;

public final class VellumliComponentProcessorAdapter implements com.skd.vellumli.api.IComponentProcessor {

	private final IComponentProcessor delegate;

	public VellumliComponentProcessorAdapter(IComponentProcessor delegate) {
		this.delegate = delegate;
	}

	@Override
	public void setup(Level level, com.skd.vellumli.api.IVariableProvider variables) {
		delegate.setup(level, VazkiiVariableProviderAdapter.wrap(variables));
	}

	@Override
	public com.skd.vellumli.api.IVariable process(Level level, String key) {
		IVariable result = delegate.process(level, key);
		return result == null ? null : VellumliVariableAdapter.wrap(result);
	}

	@Override
	public void refresh(Screen parent, int left, int top) {
		delegate.refresh(parent, left, top);
	}

	@Override
	public boolean allowRender(String group) {
		return delegate.allowRender(group);
	}

}
