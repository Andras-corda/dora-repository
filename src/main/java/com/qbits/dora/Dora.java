package com.qbits.dora;

import com.mojang.logging.LogUtils;
import com.qbits.dora.block.WoodFlammability;
import com.qbits.dora.brewing.PotionModifierRecipe;
import com.qbits.dora.init.ModBlockEntities;
import com.qbits.dora.init.ModFeatures;
import com.qbits.dora.init.ModStructures;
import com.qbits.dora.init.ModBlocks;
import com.qbits.dora.init.ModCreativeTabs;
import com.qbits.dora.init.ModEffects;
import com.qbits.dora.init.ModEntities;
import com.qbits.dora.init.ModItems;
import com.qbits.dora.init.ModPaintings;
import com.qbits.dora.init.ModParticles;
import com.qbits.dora.init.ModRecipes;
import com.qbits.dora.init.ModSounds;
import com.qbits.dora.network.ModNetwork;
import com.qbits.dora.worldgen.DoraRegion;
import com.qbits.dora.worldgen.DoraSurfaceRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

@Mod(Dora.MODID)
public class Dora {
    public static final String MODID = "dora";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Dora(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModFeatures.FEATURES.register(bus);
        ModParticles.PARTICLES.register(bus);
        ModRecipes.SERIALIZERS.register(bus);
        ModFeatures.TREE_DECORATORS.register(bus);
        ModEntities.ENTITY_TYPES.register(bus);
        ModStructures.STRUCTURE_TYPES.register(bus);
        ModStructures.PIECES.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModPaintings.PAINTINGS.register(bus);
        ModEffects.POTIONS.register(bus);
        ModNetwork.register();
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            WoodFlammability.register();
            ComposterBlock.COMPOSTABLES.put(ModItems.LUMINA_SEEDS.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.OYSTER_MUSHROOM.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.WISTERIA_PETALS.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.BOTTLE_BRUSH.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.JARRAHDALE_SEEDS.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModItems.WARTY_GOBLIN_SEEDS.get(), 0.3F);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.MAPLE_SAPLING.getId(), ModBlocks.POTTED_MAPLE_SAPLING);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.WILLOW_SAPLING.getId(), ModBlocks.POTTED_WILLOW_SAPLING);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.ENGLISH_OAK_SAPLING.getId(), ModBlocks.POTTED_ENGLISH_OAK_SAPLING);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.WISTERIA_SAPLING.getId(), ModBlocks.POTTED_WISTERIA_SAPLING);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.FROZEN_SAPLING.getId(), ModBlocks.POTTED_FROZEN_SAPLING);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.ROUND_CACTUS.getId(), ModBlocks.POTTED_ROUND_CACTUS);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.ALOE_VERA.getId(), ModBlocks.POTTED_ALOE_VERA);
            ComposterBlock.COMPOSTABLES.put(ModItems.ALOE_VERA.get(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.SPINIFEX.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.TALL_SPINIFEX.get().asItem(), 0.5F);
            Regions.register(new DoraRegion(ResourceLocation.fromNamespaceAndPath(MODID, "overworld"), 2));
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, MODID, DoraSurfaceRules.overworld());
            BrewingRecipeRegistry.addRecipe(PotionModifierRecipe.doubleDuration(ModItems.MAPLE_SYRUP));
            BrewingRecipeRegistry.addRecipe(PotionModifierRecipe.doubleLevel(() -> ModBlocks.WARTY_GOBLIN.get().asItem(), effect -> effect.getEffect() == MobEffects.POISON));
            brew(Potions.AWKWARD, ModBlocks.WISTERIA_VINES.get().asItem(), ModEffects.WISTERIA_SCENT_POTION.get());
            brew(ModEffects.WISTERIA_SCENT_POTION.get(), Items.REDSTONE, ModEffects.LONG_WISTERIA_SCENT_POTION.get());
        });
    }

    private static void brew(Potion input, Item ingredient, Potion output) {
        for (Item container : new Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
            BrewingRecipeRegistry.addRecipe(StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(container), input)),
                    Ingredient.of(ingredient), PotionUtils.setPotion(new ItemStack(container), output));
        }
    }
}
