package com.qbits.dora.client;

import com.qbits.dora.Dora;
import com.qbits.dora.init.ModBiomes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID, value = Dist.CLIENT)
public class BiomeFog {
    private static final float DAY_NEAR = 0.2F;
    private static final float DAY_FAR = 0.85F;
    private static final float NIGHT_NEAR = 0.05F;
    private static final float NIGHT_FAR = 0.55F;
    private static final float[] NIGHT_COLOR = {0.14F, 0.18F, 0.26F};
    private static final float NIGHT_TINT = 0.6F;

    private static final float MIST_NEAR = 0.0F;
    private static final float MIST_FAR = 0.3F;
    private static final float[] MIST_COLOR = {0.84F, 0.85F, 0.88F};
    private static final float MIST_TINT = 0.7F;
    private static final float MIST_TOP = 100.0F;
    private static final float MIST_FADE = 28.0F;
    private static final float[] GOLD_COLOR = {1.0F, 0.68F, 0.36F};
    private static final float GOLD_TINT = 0.55F;

    private static final float HAZE_NEAR = 0.1F;
    private static final float HAZE_FAR = 0.8F;
    private static final float[] HAZE_COLOR = {0.88F, 0.8F, 0.95F};
    private static final float HAZE_TINT = 0.35F;

    private static final float SPEED = 0.01F;
    private static float pumpkin;
    private static float maple;
    private static float sanctuary;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        Holder<Biome> biome = minecraft.level.getBiome(minecraft.player.blockPosition());
        pumpkin = Mth.approach(pumpkin, biome.is(ModBiomes.PUMPKIN_FIELD) ? 1.0F : 0.0F, SPEED);
        maple = Mth.approach(maple, biome.is(ModBiomes.MAPLE_FOREST) ? 1.0F : 0.0F, SPEED);
        sanctuary = Mth.approach(sanctuary, biome.is(ModBiomes.BLOOMING_SANCTUARY) ? 1.0F : 0.0F, SPEED);
    }

    private static boolean active() {
        Minecraft minecraft = Minecraft.getInstance();
        return (pumpkin > 0.0F || maple > 0.0F || sanctuary > 0.0F) && minecraft.level != null && minecraft.player != null
                && !minecraft.player.hasEffect(MobEffects.BLINDNESS) && !minecraft.player.hasEffect(MobEffects.DARKNESS);
    }

    private static float night(float partialTick) {
        float day = Mth.clamp(Mth.cos(Minecraft.getInstance().level.getTimeOfDay(partialTick) * Mth.TWO_PI) * 2.0F + 0.5F, 0.0F, 1.0F);
        return 1.0F - day;
    }

    private static float dayTime(float partialTick) {
        return (Minecraft.getInstance().level.getDayTime() % 24000L) + partialTick;
    }

    private static float morning(float partialTick, double cameraY) {
        float s = (dayTime(partialTick) + 2000.0F) % 24000.0F;
        float strength;
        if (s < 2000.0F) {
            strength = s / 2000.0F;
        } else if (s < 3000.0F) {
            strength = 1.0F;
        } else if (s < 6000.0F) {
            strength = 1.0F - (s - 3000.0F) / 3000.0F;
        } else {
            strength = 0.0F;
        }
        float low = Mth.clamp((MIST_TOP - (float) cameraY) / MIST_FADE, 0.0F, 1.0F);
        return maple * (float) Mth.smoothstep(strength) * low;
    }

    private static float golden(float partialTick) {
        return maple * Mth.clamp(1.0F - Math.abs(dayTime(partialTick) - 12000.0F) / 1500.0F, 0.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!active() || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || event.getType() != FogType.NONE) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float far = event.getFarPlaneDistance();
        float near = event.getNearPlaneDistance();
        if (pumpkin > 0.0F) {
            float night = night(partialTick);
            near = Mth.lerp(pumpkin, near, far * Mth.lerp(night, DAY_NEAR, NIGHT_NEAR));
            far = Mth.lerp(pumpkin, far, far * Mth.lerp(night, DAY_FAR, NIGHT_FAR));
        }
        if (sanctuary > 0.0F) {
            near = Mth.lerp(sanctuary, near, far * HAZE_NEAR);
            far = Mth.lerp(sanctuary, far, far * HAZE_FAR);
        }
        float mist = morning(partialTick, event.getCamera().getPosition().y);
        if (mist > 0.0F) {
            near = Mth.lerp(mist, near, far * MIST_NEAR);
            far = Mth.lerp(mist, far, far * MIST_FAR);
        }
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!active() || event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        tint(event, NIGHT_COLOR, pumpkin * night(partialTick) * NIGHT_TINT);
        tint(event, HAZE_COLOR, sanctuary * (1.0F - night(partialTick)) * HAZE_TINT);
        tint(event, GOLD_COLOR, golden(partialTick) * GOLD_TINT);
        tint(event, MIST_COLOR, morning(partialTick, event.getCamera().getPosition().y) * MIST_TINT);
    }

    private static void tint(ViewportEvent.ComputeFogColor event, float[] color, float amount) {
        if (amount <= 0.0F) {
            return;
        }
        event.setRed(Mth.lerp(amount, event.getRed(), color[0]));
        event.setGreen(Mth.lerp(amount, event.getGreen(), color[1]));
        event.setBlue(Mth.lerp(amount, event.getBlue(), color[2]));
    }
}
