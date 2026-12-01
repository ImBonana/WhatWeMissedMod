package me.imbanana.whatwemissed.util;

import me.imbanana.whatwemissed.block.blockentity.CopperPipeBlockEntity;
import me.imbanana.whatwemissed.block.custom.CopperPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.stream.IntStream;

public record CopperPipeConnection(BlockPos containerPos, BlockPos pipePos) {
    public boolean canAccept(final Level level, final ItemStack stack) {
        if (!level.isLoaded(containerPos) || !level.isLoaded(pipePos)) return false;

        BlockState state = level.getBlockState(pipePos);
        if (!(state.getBlock() instanceof CopperPipeBlock pipe)) return false;

        return pipe.isConnectTo(state, pipePos, containerPos) && (!(level.getBlockEntity(pipePos) instanceof CopperPipeBlockEntity pipeEntity) || pipeEntity.canInputAccept(stack));
    }

    public void transfer(ItemStack stack, Container dest) {
        BlockPos rel = pipePos.subtract(containerPos);
        Direction face = Direction.getApproximateNearest(rel.getX(), rel.getY(), rel.getZ());
        int[] slots = dest instanceof WorldlyContainer worldly
                ? worldly.getSlotsForFace(face)
                : IntStream.range(0, dest.getContainerSize()).toArray();

        int lastSlot = -1;

        while (!stack.isEmpty()) {
            int slot = findSlot(stack, dest, slots, face);
            if (slot == -1) break;

            insert(stack, dest, slot, slot == lastSlot ? stack.getCount() : 1);
            lastSlot = slot;
        }

        if (lastSlot != -1) dest.setChanged();
    }

    private static int findSlot(ItemStack stack, Container dest, int[] slots, Direction face) {
        for (int slot : slots) {
            if (!dest.canPlaceItem(slot, stack)) continue;
            if (dest instanceof WorldlyContainer worldly && !worldly.canPlaceItemThroughFace(slot, stack, face)) continue;

            ItemStack current = dest.getItem(slot);
            if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack)) continue;
            if (current.getCount() < dest.getMaxStackSize(stack)) return slot;
        }

        return -1;
    }

    private static void insert(ItemStack stack, Container dest, int slot, int amount) {
        int current = dest.getItem(slot).getCount();
        int count = Math.min(amount, dest.getMaxStackSize(stack) - current);

        dest.setItem(slot, stack.copyWithCount(current + count));
        stack.shrink(count);
    }
}
