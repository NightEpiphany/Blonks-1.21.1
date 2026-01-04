package com.techibuzz.blonk.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.techibuzz.blonk.entity.custom.Shell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public abstract class AbstractShellRenderer<T extends Shell, M extends EntityModel<T>> extends EntityRenderer<@NotNull T> {
    private final ResourceLocation texture;
    private final M model;

    public AbstractShellRenderer(EntityRendererProvider.Context context, ResourceLocation texture, M model) {
        super(context);
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void render(@NotNull T entity, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        poseStack.pushPose();

        float yaw = entity.getRenderYaw(g);
        float pitch = entity.getRenderPitch(g);

        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));

        this.model.renderToBuffer(poseStack, multiBufferSource.getBuffer(this.model.renderType(this.texture)), i, OverlayTexture.NO_OVERLAY, -1);

        poseStack.popPose();

        super.render(entity, f, g, poseStack, multiBufferSource, i);
    }

    public ResourceLocation getTexture() {
        return texture;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull T entity) {
        return getTexture();
    }
}

