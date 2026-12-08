package me.imbanana.whatwemissed.mixin;

import me.imbanana.whatwemissed.util.ITransportItemTarget;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TransportItemsBetweenContainers.TransportItemTarget.class)
public abstract class TransportItemTargetMixin implements ITransportItemTarget {
    @Unique
    private @Nullable Container what_we_missed$container;

    @Override
    public void what_we_missed$setContainer(Container container) {
        this.what_we_missed$container = container;
    }

    @Inject(
            method = "getBlockEntityContainer(Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/Container;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void useAttachedContainer(Level level, CallbackInfoReturnable<Container> cir) {
        if (this.what_we_missed$container != null) {
            cir.setReturnValue(this.what_we_missed$container);
        }
    }
}
