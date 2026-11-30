package me.imbanana.whatwemissed.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FaceAttachedHorizontalDirectionalBlock.class)
public abstract class FaceAttachedHorizontalDirectionalBlockMixin extends Block {
    @Shadow
    @Final
    public static EnumProperty<AttachFace> FACE;

    public FaceAttachedHorizontalDirectionalBlockMixin(Properties properties) {
        super(properties);
    }

    @WrapMethod(method = "canSurvive")
    private boolean canPlaceOnCenterFaces(BlockState state, LevelReader level, BlockPos pos, Operation<Boolean> original) {
        return (state.getValue(FACE) == AttachFace.FLOOR && canSupportCenter(level, pos.below(), Direction.UP))
                || (state.getValue(FACE) == AttachFace.CEILING && canSupportCenter(level, pos.above(), Direction.DOWN))
                || original.call(state, level, pos);
    }
}
