package com.qbits.dora.item;

import com.qbits.dora.Dora;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Dora.MODID)
public class IceAxeItem extends Item {
    private static final int MAX_DURATION_TICKS = 100; // 5s
    private static final int MAX_DISTANCE = 2;
    private static final float JUMP_POWER = 0.42f;
    private static final int COOLDOWN_DURATION = 5;

    private boolean isNoGravity;
    private boolean isClimbing;
    private BlockPos plantedBlockPos;
    private Player holder;
    private int durationTicks;

    public IceAxeItem(int durability, Properties properties) {
        super(properties.durability(durability));
        isClimbing = false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if (isClimbing) {
            return InteractionResultHolder.pass(itemStack);
        }

        BlockHitResult povHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);

        if (povHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.fail(itemStack);
        }

        BlockPos blockPos = povHitResult.getBlockPos();
        BlockState state = level.getBlockState(blockPos);

        if (player.onGround() || !isPlantable(state) || !isReachable(player.position(), blockPos)) {
            return InteractionResultHolder.fail(itemStack);
        }

        // setup player gravity and store parameter to restore on exit
        if (!level.isClientSide()) {
            player.setDeltaMovement(Vec3.ZERO);
        }
        isClimbing = true;
        holder = player;
        plantedBlockPos = blockPos;
        isNoGravity = player.isNoGravity();
        durationTicks = 0;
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
        if (entity instanceof Player player && player == holder) {
            endHang(player, itemStack);
        }
        return itemStack;
    }

    @Override
    public void releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int n) {
        if (entity instanceof Player player && player == holder) {
            endHang(player, itemStack);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (
            event.getEntity() instanceof Player player
            && player.isUsingItem() // doesn't work, always false need debug
            && player.getUseItem().getItem() instanceof IceAxeItem axe
            && player == axe.holder
        ) {
            axe.endHang(player,player.getItemInHand(player.getUsedItemHand()));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (
            !event.player.isUsingItem()
            || !(event.player.getUseItem().getItem() instanceof IceAxeItem axe)
            || event.player != axe.holder
        ) {
            return;
        }

        // check for jump activation
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) {
            if (mc.options.keyJump.isDown()) {
                axe.endHang(event.player, event.player.getUseItem());

                event.player.setDeltaMovement((new Vec3(0, JUMP_POWER * (1+event.player.getJumpBoostPower()) , 0)));

                event.player.hasImpulse = true;
                event.player.hurtMarked = true;
                return;
            }
        }

        // check that looked at block == base block
        BlockHitResult povHitResult = getPlayerPOVHitResult(event.player.level(), event.player, ClipContext.Fluid.ANY);
        if (
                povHitResult.getType() != HitResult.Type.BLOCK
                || !povHitResult.getBlockPos().equals(axe.plantedBlockPos)
                || !axe.isPlantable(event.player.level().getBlockState(axe.plantedBlockPos))
        ) {
            event.player.sendSystemMessage(Component.literal("looked away"));
            axe.endHang(event.player,event.player.getUseItem());
            return;
        }

        // check time since activation
        axe.durationTicks += 1;
        if (axe.durationTicks >= MAX_DURATION_TICKS) {
            axe.endHang(event.player,event.player.getUseItem());
        }

        event.player.setDeltaMovement(Vec3.ZERO);
        // glisser vers la fin du timer
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (
            (event.getEntity() instanceof Player player)
            && player.isUsingItem()
            && (player.getUseItem().getItem() instanceof IceAxeItem axe)
            && player == axe.holder
        )  {
            axe.endHang(player,player.getItemInHand(player.getUsedItemHand()));
        }
    }

    private void endHang(Player player, ItemStack itemStack) {
        // reset values
        holder = null;
        plantedBlockPos = null;
        isClimbing = false;
        player.setNoGravity(isNoGravity);

        // item reaction
        itemStack.hurtAndBreak(1, player, holder -> {
            holder.broadcastBreakEvent(player.getUsedItemHand());
        });
        player.getCooldowns().addCooldown(this, COOLDOWN_DURATION);
    }

    private boolean isReachable(Vec3 playerPos, BlockPos blockPos) {
        return blockPos.getCenter().distanceTo(playerPos) <= MAX_DISTANCE;
    }

    private boolean isPlantable(BlockState state) {
        return state.is(Blocks.ICE)
                ||  state.is(Blocks.BLUE_ICE)
                ||  state.is(Blocks.PACKED_ICE)
                ||  state.is(Blocks.FROSTED_ICE);
    }
}
