package com.qbits.dora.init;

import com.qbits.dora.Dora;
import com.qbits.dora.capability.IIceAxeState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class ModCapabilities {
    public static final Capability<IIceAxeState> ICE_AXE_STATE =
            CapabilityManager.get(new CapabilityToken<>() {});

    private ModCapabilities() {}

}
