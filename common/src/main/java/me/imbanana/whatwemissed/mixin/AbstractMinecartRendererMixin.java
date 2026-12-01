package me.imbanana.whatwemissed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.WhatWeMissedClient;
import me.imbanana.whatwemissed.entity.ModEntityModelLayers;
import me.imbanana.whatwemissed.entity.model.ModAbstractMinecartModel;
import me.imbanana.whatwemissed.util.ChainedCartLinkSide;
import me.imbanana.whatwemissed.util.ChestLidRenderContext;
import me.imbanana.whatwemissed.util.IMinecartRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecartRenderer.class)
public abstract class AbstractMinecartRendererMixin<T extends AbstractMinecart, S extends MinecartRenderState> extends EntityRenderer<T, S> {
    @Shadow
    @Final
    private static Identifier MINECART_LOCATION;

    @Unique
    private static final double CART_END_OFFSET = 0.55;
    @Unique
    private static final double HITCH_HEIGHT = 0.45;
    @Unique
    private static final float HALF_WIDTH = 1.5f / 16f;

    @Unique
    private ModAbstractMinecartModel newModel;

    protected AbstractMinecartRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    private void createModel(EntityRendererProvider.Context context, ModelLayerLocation model, CallbackInfo ci) {
        this.newModel = new ModAbstractMinecartModel(context.bakeLayer(ModEntityModelLayers.MINECART));
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/vehicle/minecart/AbstractMinecart;Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;F)V",
            at = @At("TAIL")
    )
    private void extractChestLidRenderState(T entity, S state, float partialTicks, CallbackInfo ci) {
        float openness = entity instanceof MinecartChest chestMinecart ? chestMinecart.what_we_missed$getLidOpenness(partialTicks) : 0.0F;
        state.what_we_missed$setChestLidOpenness(openness);
    }

    @WrapOperation(
            method = "submitMinecartContents",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/block/BlockModelRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            )
    )
    private void submitWithChestLid(BlockModelRenderState blockModel, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original, @Local(argsOnly = true) S state) {
        float open = 1.0F - state.what_we_missed$getChestLidOpenness();
        ChestLidRenderContext.setOpenness(1.0F - open * open * open);
        original.call(blockModel, poseStack, collector, lightCoords, overlayCoords, outlineColor);
        ChestLidRenderContext.setOpenness(0.0F);
    }

    @WrapOperation(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"
            )
    )
    private void changeMinecartModel(SubmitNodeCollector instance, Model model, Object o, PoseStack poseStack, Identifier identifier, int i, int j, int k, Operation<Void> original, @Local(argsOnly = true) S state) {
        if (WhatWeMissedClient.isResourcePackLoaded()) {
            poseStack.translate(0, -1.211, 0);
            instance.submitModel(this.newModel, state, poseStack, MINECART_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            return;
        }
        original.call(instance, model, o, poseStack, identifier, i, j, k);
    }

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL")
    )
    private void renderLinkConnection(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        IMinecartRenderState.LinkRender link = state.what_we_missed$getLinkRender();
        if (link != null) this.renderChain(link, state, poseStack, collector);
    }

    @Unique
    private void renderChain(IMinecartRenderState.LinkRender link, S state, PoseStack poseStack, SubmitNodeCollector collector) {
        Vec3 start = link.start();
        Vec3 delta = link.end().subtract(start);
        double length = delta.length();
        if (length <= 0.05) return;

        Vec3 dir = delta.scale(1.0 / length);
        Vec3 ref = Math.abs(dir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 base1 = dir.cross(ref).normalize();
        Vec3 base2 = dir.cross(base1).normalize();
        double r = Math.sqrt(0.5);
        Vec3 side1 = base1.add(base2).scale(r * HALF_WIDTH);
        Vec3 side2 = base2.subtract(base1).scale(r * HALF_WIDTH);

        int tiles = (int) Math.ceil(length);
        int light = state.lightCoords;
        Identifier texture = Identifier.withDefaultNamespace("textures/block/%s_chain.png".formatted(link.chainType().getSerializedName()));

        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (pose, buffer) -> {
            for (int i = 0; i < tiles; i++) {
                double to = Math.min(i + 1, length);
                Vec3 a = start.add(dir.scale(i));
                Vec3 b = start.add(dir.scale(to));
                float vB = 1f - (float) (to - i);

                quad(pose, buffer, a, b, side1, dir, 0f, 3f / 16f, 1f, vB, light);
                quad(pose, buffer, a, b, side2, dir, 3f / 16f, 6f / 16f, 1f, vB, light);
            }
        });
    }

    @Unique
    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, Vec3 a, Vec3 b, Vec3 side, Vec3 dir, float u0, float u1, float vA, float vB, int light) {
        Vec3 push = dir.cross(side).normalize().scale(0.0001);

        Vec3 a1 = a.add(push), b1 = b.add(push);
        vertex(pose, buffer, a1.subtract(side), u0, vA, light);
        vertex(pose, buffer, a1.add(side),      u1, vA, light);
        vertex(pose, buffer, b1.add(side),      u1, vB, light);
        vertex(pose, buffer, b1.subtract(side), u0, vB, light);

        Vec3 a2 = a.subtract(push), b2 = b.subtract(push);
        vertex(pose, buffer, b2.subtract(side), u0, vB, light);
        vertex(pose, buffer, b2.add(side),      u1, vB, light);
        vertex(pose, buffer, a2.add(side),      u1, vA, light);
        vertex(pose, buffer, a2.subtract(side), u0, vA, light);
    }

    @Unique
    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vec3 p, float u, float v, int light) {
        buffer.addVertex(pose, (float) p.x, (float) p.y, (float) p.z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0f, -1f, 0f);
    }

    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/vehicle/minecart/AbstractMinecart;Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;F)V",
            at = @At("TAIL")
    )
    private void extractLinkRenderState(T entity, S state, float partialTicks, CallbackInfo ci) {
        AbstractMinecart parent = entity.what_we_missed$getParent();
        if (parent == null) {
            state.what_we_missed$setLinkRender(null);
            return;
        }

        Vec3 cartPos = entity.getPosition(partialTicks);
        Vec3 cartAnchor = calculateAnchor(entity, entity.what_we_missed$getParentSide(), partialTicks, CART_END_OFFSET);
        Vec3 parentAnchor = calculateAnchor(parent, parent.what_we_missed$getChildSide(), partialTicks, CART_END_OFFSET);
        state.what_we_missed$setLinkRender(new IMinecartRenderState.LinkRender(cartAnchor.subtract(cartPos), parentAnchor.subtract(cartPos), entity.what_we_missed$getParentChainType()));
    }

    @Unique
    private Vec3 calculateAnchor(AbstractMinecart minecart, ChainedCartLinkSide side, float partialTick, double endOffset) {
        float yRot = minecart.getYRot(partialTick);
        double rads = Math.toRadians(yRot);
        Vec3 forward = new Vec3(-Math.cos(rads), 0f, Math.sin(rads));

        double sign = side == ChainedCartLinkSide.FRONT ? 1 : -1;

        return minecart.getPosition(partialTick)
                .add(forward.scale(sign * endOffset))
                .add(0, HITCH_HEIGHT, 0);
    }
}
