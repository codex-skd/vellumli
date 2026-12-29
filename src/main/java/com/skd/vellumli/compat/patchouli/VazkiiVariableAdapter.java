package com.skd.vellumli.compat.patchouli;

import com.google.gson.JsonElement;

import vazkii.patchouli.api.IVariable;

public final class VazkiiVariableAdapter implements IVariable {

	private final com.skd.vellumli.api.IVariable delegate;

	private VazkiiVariableAdapter(com.skd.vellumli.api.IVariable delegate) {
		this.delegate = delegate;
	}

	public static IVariable wrap(com.skd.vellumli.api.IVariable variable) {
		if (variable == null) {
			return null;
		}
		if (variable instanceof VellumliVariableAdapter adapter) {
			return adapter.getDelegate();
		}
		return new VazkiiVariableAdapter(variable);
	}

	public com.skd.vellumli.api.IVariable getDelegate() {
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
