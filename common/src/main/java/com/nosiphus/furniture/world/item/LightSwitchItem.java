package com.nosiphus.furniture.world.item;

import com.nosiphus.furniture.world.level.block.LightSwitchControllableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class LightSwitchItem extends BlockItem {

    private static final String BLOCK_ENTITY_TAG = "BlockEntityTag";
    private static final String LINKED_DEVICES_TAG = "LinkedDevices";

    public LightSwitchItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(clickedPos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (clickedState.getBlock() instanceof LightSwitchControllableBlock && player != null) {
            if (!level.isClientSide()) {
                ListTag list = getOrCreateLinkedList(stack);
                BlockPos targetPos = clickedPos.immutable();
                int existingIndex = findPosIndex(list, targetPos);

                if (player.isShiftKeyDown()) {
                    if (existingIndex != -1) {
                        list.remove(existingIndex);
                        saveLinkedList(stack, list);
                        player.displayClientMessage(Component.translatable("message.nfm.light_switch.unlinked", targetPos.toShortString()), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.nfm.light_switch.not_linked", targetPos.toShortString()),  true);
                    }
                } else {
                    if (existingIndex != -1) {
                        player.displayClientMessage(Component.translatable("message.nfm.light_switch.already_linked", targetPos.toShortString()), true);
                    } else {
                        list.add(NbtUtils.writeBlockPos(targetPos));
                        saveLinkedList(stack, list);
                        player.displayClientMessage(Component.translatable("message.nfm.light_switch.linked", targetPos.toShortString()), true);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (player != null && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                clearLinkedDevices(stack, player);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                clearLinkedDevices(stack, player);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    private void clearLinkedDevices(ItemStack stack, Player player) {
        CompoundTag beTag = stack.getTagElement(BLOCK_ENTITY_TAG);
        if (beTag != null && beTag.contains(LINKED_DEVICES_TAG, Tag.TAG_LIST)) {
            ListTag list = beTag.getList(LINKED_DEVICES_TAG, Tag.TAG_COMPOUND);
            if (!list.isEmpty()) {
                beTag.remove(LINKED_DEVICES_TAG);
                if (beTag.isEmpty()) {
                    stack.removeTagKey(BLOCK_ENTITY_TAG);
                }
                player.displayClientMessage(Component.translatable("message.nfm.light_switch.cleared"), true);
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.nfm.light_switch.none_to_clear"), true);
    }

    private ListTag getOrCreateLinkedList(ItemStack stack) {
        CompoundTag beTag = stack.getOrCreateTagElement(BLOCK_ENTITY_TAG);
        if (beTag.contains(LINKED_DEVICES_TAG, Tag.TAG_LIST)) {
            return beTag.getList(LINKED_DEVICES_TAG, Tag.TAG_COMPOUND);
        }
        return new ListTag();
    }

    private void saveLinkedList(ItemStack stack, ListTag list) {
        CompoundTag beTag = stack.getOrCreateTagElement(BLOCK_ENTITY_TAG);
        if (list.isEmpty()) {
            beTag.remove(LINKED_DEVICES_TAG);
            if (beTag.isEmpty()) {
                stack.removeTagKey(BLOCK_ENTITY_TAG);
            }
        } else {
            beTag.put(LINKED_DEVICES_TAG, list);
        }
    }

    private int findPosIndex(ListTag list, BlockPos target) {
        for (int i = 0; i < list.size(); i++) {
            if (NbtUtils.readBlockPos(list.getCompound(i)).equals(target)) {
                return i;
            }
        }
        return -1;
    }

}