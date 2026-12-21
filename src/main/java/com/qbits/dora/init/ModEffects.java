package com.qbits.dora.init;

import com.qbits.dora.Dora;
import com.qbits.dora.scent.WisteriaScentEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Dora.MODID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, Dora.MODID);

    public static final RegistryObject<MobEffect> WISTERIA_SCENT = EFFECTS.register("wisteria_scent", WisteriaScentEffect::new);

    public static final RegistryObject<Potion> WISTERIA_SCENT_POTION = POTIONS.register("wisteria_scent",
            () -> new Potion("wisteria_scent", new MobEffectInstance(WISTERIA_SCENT.get(), 3 * 60 * 20)));
    public static final RegistryObject<Potion> LONG_WISTERIA_SCENT_POTION = POTIONS.register("long_wisteria_scent",
            () -> new Potion("wisteria_scent", new MobEffectInstance(WISTERIA_SCENT.get(), 8 * 60 * 20)));
}
