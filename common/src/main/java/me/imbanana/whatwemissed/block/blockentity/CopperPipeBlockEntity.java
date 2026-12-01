package me.imbanana.whatwemissed.block.blockentity;

import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.custom.CopperPipeBlock;
import me.imbanana.whatwemissed.screen.copperpipe.CopperPipeContainerData;
import me.imbanana.whatwemissed.screen.copperpipe.CopperPipeMenu;
import me.imbanana.whatwemissed.util.CopperPipeConnection;
import me.imbanana.whatwemissed.util.FilterMode;
import me.imbanana.whatwemissed.util.ImplementedContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.stream.IntStream;

public class CopperPipeBlockEntity extends BlockEntity implements ImplementedContainer, WorldlyContainer, MenuProvider {
    private static final int TRANSFER_AMOUNT = 8;
    private static final int FILTER_SIZE = 5;
    private static final int OUTPUT_FILTER_START = 0;
    private static final int INPUT_FILTER_START = 5;

    private final NonNullList<ItemStack> items = NonNullList.withSize(10, ItemStack.EMPTY);

    private final CopperPipeContainerData data = new CopperPipeContainerData();

    private List<CopperPipeConnection> cachedConnections = null;
    private int currentConnectionIndex = 0;

    public CopperPipeBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntityTypes.COPPER_PIPE, worldPosition, blockState);
    }

    public void tickServer() {
        if (level.getGameTime() % 20 != 0) return;
        if (!this.shouldStay()) {
            level.removeBlockEntity(this.getBlockPos());
            return;
        }

        if (!(this.getBlockState().getBlock() instanceof CopperPipeBlock pipe)) return;

        BlockPos containerPos = pipe.getConnectedContainerPos(this.getBlockState(), this.getBlockPos());
        if (containerPos == null) return;

        Container container = CopperPipeBlock.getContainer(level, containerPos);
        if (container == null || !pipe.isValidContainer(level, containerPos)) return;

        if (cachedConnections == null) {
            buildCache();
        }

        Direction face = this.getBlockState().getValue(CopperPipeBlock.OPENING).getDirection().getOpposite();

        for (int i = 0; i < cachedConnections.size(); i++) {
            CopperPipeConnection connection = cachedConnections.get(currentConnectionIndex);
            cycleConnectionIndex();

            if (transferTo(connection, container, face)) return;
        }
    }

    private boolean isSameContainer(Container source, BlockPos destPos) {
        return level.getBlockEntity(destPos) instanceof Container dest
                && (dest == source || source instanceof CompoundContainer compound && compound.contains(dest));
    }

    private boolean transferTo(CopperPipeConnection connection, Container source, Direction face) {
        Container dest = CopperPipeBlock.getContainer(level, connection.containerPos());
        if (dest == null || isSameContainer(source, connection.containerPos())) return false;

        int[] slots = source instanceof WorldlyContainer worldly
                ? worldly.getSlotsForFace(face)
                : IntStream.range(0, source.getContainerSize()).toArray();

        for (int slot : slots) {
            ItemStack stack = source.getItem(slot);
            if (stack.isEmpty() || !this.canOutputAccept(stack) || !connection.canAccept(level, stack)) continue;

            if (!source.canTakeItem(dest, slot, stack)) continue;
            if (source instanceof WorldlyContainer worldly && !worldly.canTakeItemThroughFace(slot, stack, face)) continue;

            int amount = Math.min(stack.getCount(), TRANSFER_AMOUNT);
            ItemStack moving = stack.copyWithCount(amount);
            connection.transfer(moving, dest);

            int moved = amount - moving.getCount();
            if (moved == 0) continue;

            source.removeItem(slot, moved);
            source.setChanged();
            return true;
        }

        return false;
    }

    private void cycleConnectionIndex() {
        if (cachedConnections == null) return;
        this.currentConnectionIndex = (this.currentConnectionIndex + 1) % this.cachedConnections.size();
    }

    public boolean canInputAccept(ItemStack stack) {
        return passesFilter(stack, INPUT_FILTER_START, this.data.getInputFilterMode());
    }

    public boolean canOutputAccept(ItemStack stack) {
        return passesFilter(stack, OUTPUT_FILTER_START, this.data.getOutputFilterMode());
    }

    private boolean passesFilter(ItemStack stack, int firstSlot, FilterMode mode) {
        for (int i = firstSlot; i < firstSlot + FILTER_SIZE; i++) {
            ItemStack filter = this.getItem(i);
            if (filter.isEmpty()) continue;
            if (filter.is(stack.getItem())) return mode == FilterMode.WHITELIST;
        }

        return mode == FilterMode.BLACKLIST;
    }

    public void clearConnectionCache() {
        this.cachedConnections = null;
        this.currentConnectionIndex = 0;
    }

    public boolean shouldStay() {
        return this.getBlockState().getValue(CopperPipeBlock.OPENING) != CopperPipeBlock.PipeOpening.NONE;
    }

    private void buildCache() {
        List<CopperPipeConnection> result = new ArrayList<>();

        CopperPipeBlock.forEachOpeningInTheNetwork(level, this.getBlockPos(), pos -> {
            if (pos.equals(this.getBlockPos())) return;

            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CopperPipeBlock pipe)) return;

            BlockPos openingPos = pipe.getConnectedContainerPos(state, pos);
            if (openingPos != null) {
                result.add(new CopperPipeConnection(openingPos, pos));
            } else {
                for (Direction direction : CopperPipeBlock.PIPE_BY_DIRECTION.keySet()) {
                    BlockPos containerPos = pos.relative(direction);
                    if (pipe.isConnected(state, direction) && pipe.isValidContainer(level, containerPos)) {
                        result.add(new CopperPipeConnection(containerPos, pos));
                    }
                }
            }
        });

        this.cachedConnections = result;
    }



    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack itemStack, @Nullable Direction direction) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction) {
        return false;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.data.setInputFilterMode(FilterMode.fromId(input.getIntOr("input_filter_mode", 0)));
        this.data.setOutputFilterMode(FilterMode.fromId(input.getIntOr("output_filter_mode", 0)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("input_filter_mode", this.data.getInputFilterMode().getId());
        output.putInt("output_filter_mode", this.data.getOutputFilterMode().getId());
    }

    @Override
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CopperPipeMenu(containerId, inventory, this, this.data);
    }
}
