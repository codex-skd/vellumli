package com.skd.vellumli.compat.patchouli;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import vazkii.patchouli.api.IStateMatcher;
import vazkii.patchouli.api.TriPredicate;

public final class BridgeStateMatcher implements IStateMatcher {

	private final BlockState displayed;
	private final TriPredicate<BlockGetter, BlockPos, BlockState> predicate;

	public BridgeStateMatcher(BlockState displayed, TriPredicate<BlockGetter, BlockPos, BlockState> predicate) {
		this.displayed = displayed;
		this.predicate = predicate;
	}

	@Override
	public BlockState getDisplayedState(long ticks) {
		return displayed;
	}

	@Override
	public TriPredicate<BlockGetter, BlockPos, BlockState> getStatePredicate() {
		return predicate;
	}

}
