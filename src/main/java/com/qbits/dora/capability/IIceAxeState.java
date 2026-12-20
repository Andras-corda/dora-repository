package com.qbits.dora.capability;

import net.minecraft.core.BlockPos;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;


@AutoRegisterCapability
public interface IIceAxeState {
    boolean isHanging();

    boolean hadNoGravity();

    BlockPos getPlantedBlockPos();

    int getDurationTicks();
    void updateDurationTicks();

    void stopHanging();
    void startHanging(BlockPos blockPos, boolean noGravity);
}
