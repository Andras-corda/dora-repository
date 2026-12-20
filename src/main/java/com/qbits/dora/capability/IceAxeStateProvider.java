package com.qbits.dora.capability;

import com.qbits.dora.init.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class IceAxeStateProvider implements ICapabilitySerializable<CompoundTag> {
    private final IceAxeState state = new IceAxeState();
    private final LazyOptional<IIceAxeState> optional =
            LazyOptional.of(() -> state);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability,
            @Nullable Direction side) {
        return ModCapabilities.ICE_AXE_STATE.orEmpty(capability, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Hanging", state.isHanging());
        tag.putBoolean("HadNoGravity", state.hadNoGravity());
        tag.putInt("DurationTicks", state.getDurationTicks());

        BlockPos pos = state.getPlantedBlockPos();
        if (pos != null) {
            tag.putLong("PlantedBlockPos", pos.asLong());
        }

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        // This action is temporary; don't resume a hang after loading.
        state.stopHanging();
    }

    public void invalidate() {
        optional.invalidate();
    }
}
