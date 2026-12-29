package com.skd.vellumli.compat.patchouli;

import com.google.gson.JsonElement;

import vazkii.patchouli.api.IVariable;

public final class VellumliVariableAdapter implements com.skd.vellumli.api.IVariable {

	private final IVariable delegate;

	private VellumliVariableAdapter(IVariable delegate) {
		this.delegate = delegate;
	}

	public static com.skd.vellumli.api.IVariable wrap(IVariable variable) {
		if (variable == null) {
			return null;
		}
		if (variable instanceof VazkiiVariableAdapter adapter) {
			return adapter.getDelegate();
		}
		return new VellumliVariableAdapter(variable);
	}

	public IVariable getDelegate() {
		return delegate;
	}

	@Override
	public <T> T as(Class<T> clazz) {
		return delegate.as(clazz);
	}

	@Override
	public JsonElement unwrap() {
		return delegate.unwrap();
	}

}
