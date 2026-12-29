package com.skd.vellumli.compat.patchouli;

import net.minecraft.core.HolderLookup;

import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public final class VazkiiVariableProviderAdapter implements IVariableProvider {

	private final com.skd.vellumli.api.IVariableProvider delegate;

	private VazkiiVariableProviderAdapter(com.skd.vellumli.api.IVariableProvider delegate) {
		this.delegate = delegate;
	}

	public static IVariableProvider wrap(com.skd.vellumli.api.IVariableProvider provider) {
		if (provider == null) {
			return null;
		}
		if (provider instanceof VellumliVariableProviderAdapter adapter) {
			return adapter.getDelegate();
		}
		return new VazkiiVariableProviderAdapter(provider);
	}

	public com.skd.vellumli.api.IVariableProvider getDelegate() {
		return delegate;
	}

	@Override
	public IVariable get(String key, HolderLookup.Provider registries) {
		return VazkiiVariableAdapter.wrap(delegate.get(key, registries));
	}

	@Override
	public boolean has(String key) {
		return delegate.has(key);
	}

}
