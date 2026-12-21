package com.qbits.dora.capability;

import net.minecraft.core.BlockPos;

public class IceAxeState implements IIceAxeState {
    private boolean hanging;
    private boolean hadNoGravity;
    private BlockPos plantedBlockPos;
    private int durationTicks;

    @Override public boolean isHanging() { return hanging; }

    @Override public boolean hadNoGravity() { return hadNoGravity; }

    @Override public BlockPos getPlantedBlockPos() { return plantedBlockPos; }

    @Override public int getDurationTicks() { return durationTicks; }
    @Override
    public void updateDurationTicks() {
        durationTicks++;
    }

    @Override
    public void stopHanging() {
        hanging = false;
        plantedBlockPos = null;
        durationTicks = 0;
    }
    @Override
    public void startHanging(BlockPos blockPos, boolean noGravity) {
        hanging = true;
        plantedBlockPos = blockPos;
        durationTicks = 0;
        hadNoGravity =  noGravity;
    }
}
