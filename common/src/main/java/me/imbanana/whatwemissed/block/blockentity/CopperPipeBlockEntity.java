package me.imbanana.whatwemissed.block.blockentity;

import me.imbanana.whatwemissed.block.ModBlockEntityTypes;
import me.imbanana.whatwemissed.block.custom.CopperPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class CopperPipeBlockEntity extends BlockEntity {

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
}
