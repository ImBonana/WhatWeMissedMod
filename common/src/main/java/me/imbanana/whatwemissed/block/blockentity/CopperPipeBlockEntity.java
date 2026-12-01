package me.imbanana.whatwemissed.block.blockentity;

import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.custom.CopperPipeBlock;
import me.imbanana.whatwemissed.screen.copperpipe.CopperPipeContainerData;
import me.imbanana.whatwemissed.screen.copperpipe.CopperPipeMenu;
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

public class CopperPipeBlockEntity extends BlockEntity implements ImplementedContainer, WorldlyContainer, MenuProvider {
    private final NonNullList<ItemStack> items = NonNullList.withSize(10, ItemStack.EMPTY);

    private final CopperPipeContainerData containerData = new CopperPipeContainerData();

    public CopperPipeBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntityTypes.COPPER_PIPE, worldPosition, blockState);
    }

    public void tickServer() {

    }

    public boolean shouldStay() {
        return this.getBlockState().getValue(CopperPipeBlock.OPENING) != CopperPipeBlock.PipeOpening.NONE;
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
        this.containerData.setInputFilterMode(FilterMode.fromId(input.getIntOr("input_filter_mode", 0)));
        this.containerData.setOutputFilterMode(FilterMode.fromId(input.getIntOr("output_filter_mode", 0)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("input_filter_mode", this.containerData.getInputFilterMode().getId());
        output.putInt("output_filter_mode", this.containerData.getOutputFilterMode().getId());
    }

    @Override
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CopperPipeMenu(containerId, inventory, this, this.containerData);
    }
}
