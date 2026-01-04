package com.techibuzz.blonk.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.custom.Shell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@Environment(EnvType.CLIENT)
public class ShellModel<E extends Shell> extends EntityModel<@NotNull E> {
    public static final ModelLayerLocation SHELL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "shell"), "main");

    private final ModelPart shell;

    public ShellModel(ModelPart root) {
        super();
        this.shell = root.getChild("shell");
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();

        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -3.5F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0,0,-1.5F,0, (float) -Math.PI, 0));

        return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(@NotNull E entity, float f, float g, float h, float i, float j) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        this.shell.render(poseStack, vertexConsumer, i, j, k);
    }
}