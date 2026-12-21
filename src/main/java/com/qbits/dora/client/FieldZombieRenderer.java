package com.qbits.dora.client;

import com.qbits.dora.Dora;
import com.qbits.dora.entity.FieldZombie;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public class FieldZombieRenderer extends ZombieRenderer {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[FieldZombie.VARIANTS];

    static {
        for (int i = 0; i < TEXTURES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(Dora.MODID, "textures/entity/zombie/field_zombie_" + (i + 1) + ".png");
        }
    }

    public FieldZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie zombie) {
        return zombie instanceof FieldZombie field ? TEXTURES[field.getVariant()] : super.getTextureLocation(zombie);
    }
}
