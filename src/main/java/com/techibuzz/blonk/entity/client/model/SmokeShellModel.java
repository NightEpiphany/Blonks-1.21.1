package com.techibuzz.blonk.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.custom.SmokeShell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class SmokeShellModel<E extends SmokeShell> extends EntityModel<@NotNull E> {
    public static final ModelLayerLocation SMOKE_SHELL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "smoke_shell"), "main");

    private final ModelPart smoke_shell;

    public SmokeShellModel(ModelPart root) {
        super();
        this.smoke_shell = root.getChild("smoke_shell");
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();

        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("smoke_shell", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0,0,-2F,0.0F,0, 0.0F));

        return LayerDefinition.create(modelData, 32, 32);
    }

    @Override
    public void setupAnim(@NotNull E entity, float f, float g, float h, float i, float j) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        this.smoke_shell.render(poseStack, vertexConsumer, i, j, k);
    }
}