package com.qbits.dora.entity;

import com.qbits.dora.Dora;
import com.qbits.dora.init.ModBiomes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class NightWolves {
    private static final int MAX_NEARBY = 8;
    private static final double RANGE = 48.0;

    @SubscribeEvent
    public static void onSpawnCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        if (event.getEntityType() != EntityType.WOLF || event.getSpawnType() != MobSpawnType.NATURAL) {
            return;
        }
        ServerLevel level = event.getLevel().getLevel();
        if (!level.getBiome(event.getPos()).is(ModBiomes.MAPLE_FOREST)) {
            return;
        }
        if (level.isDay() || level.getEntitiesOfClass(Wolf.class, new AABB(event.getPos()).inflate(RANGE)).size() >= MAX_NEARBY) {
            event.setResult(Event.Result.DENY);
        }
    }
}
