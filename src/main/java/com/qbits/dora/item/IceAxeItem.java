package com.qbits.dora.item;

import com.qbits.dora.Dora;
import com.qbits.dora.init.ModCapabilities;
import com.qbits.dora.init.ModTags;
import com.qbits.dora.network.IceAxeJumpPacket;
import com.qbits.dora.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class IceAxeItem extends DiggerItem {
    private static final int MAX_DURATION_TICKS = 100; // 5s
    private static final int MAX_DISTANCE = 2;
    private static final float JUMP_POWER = 0.42f;
    private static final int COOLDOWN_DURATION = 10;

    public IceAxeItem(int durability, Properties properties) {
        super(2.5F, -1F, Tiers.IRON, ModTags.ICE_AXE_USABLE, properties.durability(durability));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);

        if (player.getCapability(ModCapabilities.ICE_AXE_STATE)
                .map(state -> state.isHanging())
                .orElse(false)) {
            return InteractionResultHolder.pass(itemStack);
        }

        BlockHitResult povHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);

        if (povHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.fail(itemStack);
        }

        BlockPos blockPos = povHitResult.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);

        if (player.onGround() || !isPlantable(blockState) || !isReachable(player.position(), blockPos)) {
            return InteractionResultHolder.fail(itemStack);
        }

        // setup player gravity and store parameter to restore on exit
        if (!level.isClientSide()) {
            player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
                state.startHanging(blockPos,player.isNoGravity());
            });
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.setNoGravity(true);

        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(itemStack);
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        // used to set the max duration of the item to be able to call releaseUsing
        return MAX_DURATION_TICKS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        // should be called after MAX_DURATION_TICKS time passed
        if (entity instanceof Player player) {
            endHang(player, itemStack);
        }
        return itemStack;
    }

    @Override
    public void releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int n) {
        if (entity instanceof Player player) {
            endHang(player, itemStack);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
            if (state.isHanging() && player.getUseItem().getItem() instanceof IceAxeItem axe)
            {
                axe.endHang(player, player.getUseItem());
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;

        if (event.phase != TickEvent.Phase.END) {
            return;
        }



        // check for jump activation
        if (player.level().isClientSide) {
            if (player.getUseItem().getItem() instanceof IceAxeItem axe
                    && Minecraft.getInstance().options.keyJump.isDown())
            {
                ModNetwork.CHANNEL.sendToServer(new IceAxeJumpPacket());
                player.setDeltaMovement(
                        0,
                        JUMP_POWER * (1 + player.getJumpBoostPower()),
                        0
                );
                player.hasImpulse = true;
                player.hurtMarked = true;
            }
            return;
        }

        if (!(player.getUseItem().getItem() instanceof IceAxeItem axe)) {
            return;
        }

        player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
            if (!state.isHanging()) {
                return;
            }

            // check that looked at block == base block
            BlockHitResult povHitResult = getPlayerPOVHitResult(player.level(), player, ClipContext.Fluid.ANY);
            if (
                    povHitResult.getType() != HitResult.Type.BLOCK
                    || !povHitResult.getBlockPos().equals(state.getPlantedBlockPos())
                    || !axe.isPlantable(
                            player.level().getBlockState(state.getPlantedBlockPos())
                    )
            ) {
                axe.endHang(player,player.getUseItem());
                return;
            }

            player.setDeltaMovement(Vec3.ZERO);

            // glisser vers la fin du timer ?

        });
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();

        player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
            if(player.getUseItem().getItem() instanceof IceAxeItem axe && state.isHanging()) {
                axe.endHang(player, player.getUseItem());
            }
        });
    }

    public void releaseWithJump(Player player) {
        endHang(player, player.getUseItem());
    }

    private void endHang(Player player, ItemStack itemStack) {
        player.getCapability(ModCapabilities.ICE_AXE_STATE).ifPresent(state -> {
            if (!state.isHanging()) {
                return;
            }

            itemStack.hurtAndBreak(1, player, p ->
                    p.broadcastBreakEvent(player.getUsedItemHand()));
            player.getCooldowns().addCooldown(this, COOLDOWN_DURATION);

            player.setNoGravity(state.hadNoGravity());
            player.fallDistance = 0.0F;
            player.stopUsingItem();
            state.stopHanging();
        });
    }

    private boolean isReachable(Vec3 playerPos, BlockPos blockPos) {
        return blockPos.getCenter().distanceTo(playerPos) <= MAX_DISTANCE;
    }

    private boolean isPlantable(BlockState state) {
        return state.is(ModTags.ICE_AXE_USABLE);
    }
}
