package com.skd.vellumli.compat.patchouli;

import net.minecraft.core.HolderLookup;

import vazkii.patchouli.api.IVariable;
import vazkii.patchouli.api.IVariableProvider;

public final class VellumliVariableProviderAdapter implements com.skd.vellumli.api.IVariableProvider {

	private final IVariableProvider delegate;

	private VellumliVariableProviderAdapter(IVariableProvider delegate) {
		this.delegate = delegate;
	}

	public static com.skd.vellumli.api.IVariableProvider wrap(IVariableProvider provider) {
		if (provider == null) {
			return null;
		}
		if (provider instanceof VazkiiVariableProviderAdapter adapter) {
			return adapter.getDelegate();
		}
		return new VellumliVariableProviderAdapter(provider);
	}

	public IVariableProvider getDelegate() {
		return delegate;
	}

	@Override
	public com.skd.vellumli.api.IVariable get(String key, HolderLookup.Provider registries) {
		IVariable result = delegate.get(key, registries);
		return result == null ? null : VellumliVariableAdapter.wrap(result);
	}

	@Override
	public boolean has(String key) {
		return delegate.has(key);
	}

}
