package com.qbits.dora.init;

import com.qbits.dora.Dora;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class ModEvents {
    private static final String WARDEN_SPAWN_TAG = "dora_bad_christmas_chest";

    @SubscribeEvent
    public static void addCustomTrades(VillagerTradesEvent event) {
        if(event.getType() == VillagerProfession.CARTOGRAPHER) {
            Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

            trades.get(2).add((pTrader, pRandom) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 4),
                    new ItemStack(ModItems.ICE_AXE.get(), 1),
                    3,12,.03f
            ));
        }
    }

    @SubscribeEvent
    public static void addCustomWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> genericTrades = event.getGenericTrades();
        List<VillagerTrades.ItemListing> rareTrades = event.getRareTrades();

        genericTrades.add((pTrader, pRandom) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(ModItems.MAPLE_SYRUP.get(), 3),
                3,6,.03f
        ));

    }

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        RandomSource random = player.getRandom();
        Vec3 spawnPos = Vec3.ZERO;

        for (Slot slot : event.getContainer().slots) {
            ItemStack stack = slot.getItem();

            CompoundTag tag = stack.getTag();
            if (!stack.isEmpty() && stack.hasTag() && tag.contains("spawn_entity", Tag.TAG_STRING)) {

                player.sendSystemMessage(Component.literal("Item tag: " + tag.getAsString()));

                if (spawnPos == Vec3.ZERO) {
                    spawnPos = player.position().add(
                            player.getLookAngle().multiply(-1,0,-1).normalize().multiply(5,5,5)
                    ); // add offset based on looked at direction
                }

                ResourceLocation id = ResourceLocation.tryParse(tag.getString("spawn_entity"));
                if (id != null) {
                    EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
                    stack.shrink(1);

                    if (entityType != null) {
                        ServerLevel level = player.serverLevel();
                        entityType.spawn(
                                level,
                                BlockPos.containing(
                                        spawnPos.x + random.nextDouble() * 10.0 - 5.0,
                                        spawnPos.y,
                                        spawnPos.z + random.nextDouble() * 10.0 - 5.0
                                ),
                                MobSpawnType.MOB_SUMMONED
                        );

                    }
                }
            }
        }
    }
}
