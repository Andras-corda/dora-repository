package com.qbits.dora.scent;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class WisteriaScentEffect extends MobEffect {
    private static final int BURN_INTERVAL = 20;
    private static final int BURN_SECONDS = 2;

    public WisteriaScentEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xB48FE0);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (WisteriaScent.isRepelled(entity) && !entity.fireImmune()) {
            entity.setSecondsOnFire(BURN_SECONDS);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % BURN_INTERVAL == 0;
    }
}
