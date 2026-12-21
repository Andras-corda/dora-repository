package com.qbits.dora.init;

import com.qbits.dora.Dora;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModPaintings {
    public static final DeferredRegister<PaintingVariant> PAINTINGS = DeferredRegister.create(ForgeRegistries.PAINTING_VARIANTS, Dora.MODID);


    public static final RegistryObject<PaintingVariant> AUTUMN_TREE
            = PAINTINGS.register("autumn_tree", () -> new PaintingVariant(16, 32));
}
