package me.imbanana.whatwemissed.screen.copperpipe;

import me.imbanana.whatwemissed.screen.ModMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class CopperPipeMenu extends AbstractContainerMenu {
    public static final int OUTPUT_MODE_BUTTON = 0;
    public static final int INPUT_MODE_BUTTON = 1;

    private final Container container;
    private final CopperPipeContainerData data;

    public CopperPipeMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(10), new CopperPipeContainerData());
    }

    public CopperPipeMenu(final int containerId, final Inventory inventory, final Container container, final CopperPipeContainerData containerData) {
        super(ModMenuTypes.COPPER_PIPE, containerId);
        checkContainerSize(container, 10);
        checkContainerDataCount(containerData, CopperPipeContainerData.DATA_SIZE);
        this.container = container;
        this.data = containerData;

        for (int i = 0; i < 10; i++) {
            this.addSlot(new FilterSlot(this.container, i, 44 + (i % 5) * 18, 20 + 18 * (i / 5)));
        }

        this.addStandardInventorySlots(inventory, 8, 69);
        this.addDataSlots(this.data);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        switch (buttonId) {
            case OUTPUT_MODE_BUTTON -> this.data.setOutputFilterMode(this.data.getOutputFilterMode().cycle());
            case INPUT_MODE_BUTTON -> this.data.setInputFilterMode(this.data.getInputFilterMode().cycle());
            default -> {
                return false;
            }
        }

        this.container.setChanged();
        return true;
    }

    public CopperPipeContainerData getContainerData() {
        return this.data;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        if (this.getSlot(slotIndex) instanceof FilterSlot filterSlot) {
            filterSlot.set(ItemStack.EMPTY);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    private class FilterSlot extends Slot {
        public FilterSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Section.CONTAINER);
        }

        @Override
        public boolean hasItem() {
            ItemStack carried = CopperPipeMenu.this.getCarried();
            return super.hasItem() && (carried.isEmpty() || ItemStack.isSameItemSameComponents(carried, this.getItem()));
        }

        @Override
        public ItemStack safeInsert(ItemStack inputStack, int inputAmount) {
            this.set(inputStack.copyWithCount(1));
            return inputStack;
        }

        @Override
        public Optional<ItemStack> tryRemove(int amount, int maxAmount, Player player) {
            if (CopperPipeMenu.this.getCarried().isEmpty()) {
                this.set(ItemStack.EMPTY);
            }

            return Optional.empty();
        }

        @Override
        public void setByPlayer(ItemStack itemStack, ItemStack previous) {
            if (!previous.isEmpty() && CopperPipeMenu.this.getCarried() == previous) {
                CopperPipeMenu.this.setCarried(itemStack);
            }

            if (itemStack != ItemStack.EMPTY && itemStack.isEmpty()) {
                itemStack.setCount(1);
            }

            super.setByPlayer(itemStack.copyWithCount(1), previous);
        }

        @Override
        public void onTake(Player player, ItemStack carried) {
            carried.setCount(0);
            super.onTake(player, carried);
        }

        @Override
        public boolean allowModification(Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack itemStack) {
            ItemStack carried = CopperPipeMenu.this.getCarried();

            if (carried.isEmpty() || this.getItem().isEmpty()) {
                return 0;
            }

            if (ItemStack.isSameItemSameComponents(itemStack, this.getItem())) {
                return 1;
            }

            return itemStack == carried ? itemStack.getCount() : 0;
        }
    }
}
