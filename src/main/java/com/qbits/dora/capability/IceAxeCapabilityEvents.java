package com.qbits.dora.capability;

import com.qbits.dora.Dora;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class IceAxeCapabilityEvents {
    private static final ResourceLocation ICE_AXE_STATE_ID =
            new ResourceLocation(Dora.MODID, "ice_axe_state");

    private IceAxeCapabilityEvents() {}

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            IceAxeStateProvider provider = new IceAxeStateProvider();
            event.addCapability(ICE_AXE_STATE_ID, provider);
            event.addListener(provider::invalidate);
        }
    }
}
