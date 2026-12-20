package com.qbits.dora.network;

import com.qbits.dora.init.ModCapabilities;
import com.qbits.dora.item.IceAxeItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class IceAxeJumpPacket {

    public IceAxeJumpPacket() {
    }
    public IceAxeJumpPacket(FriendlyByteBuf friendlyByteBuf) {
    }

    public IceAxeJumpPacket(IceAxeJumpPacket iceAxeJumpPacket, FriendlyByteBuf friendlyByteBuf) {
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            if (!(player.getUseItem().getItem() instanceof IceAxeItem axe)) {
                return;
            }

            player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
                if (!state.isHanging()) return;

                axe.releaseWithJump(player);
            });
        });

        context.setPacketHandled(true);
    }
}
