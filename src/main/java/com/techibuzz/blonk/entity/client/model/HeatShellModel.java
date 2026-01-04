package com.techibuzz.blonk.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.custom.HeatShell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HeatShellModel<E extends HeatShell> extends EntityModel<@NotNull E> {
    public static final ModelLayerLocation HEAT_SHELL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "heat_shell"), "main");

    private final ModelPart heat_shell;

    public HeatShellModel(ModelPart root) {
		super();
        this.heat_shell = root.getChild("heat_shell");
	}
    
	public static LayerDefinition getTexturedModelData() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition heat_shell = partdefinition.addOrReplaceChild("heat_shell", CubeListBuilder.create().texOffs(0, 12).addBox(-8.75F, -3.0F, -3.0F, 12.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -5.8F, 0.0F, (float) Math.PI/2, 0.0F));

        PartDefinition fins = heat_shell.addOrReplaceChild("fins", CubeListBuilder.create(), PartPose.offset(2.75F, 0.0F, 0.0F));
        fins.addOrReplaceChild("fin2_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -6.0F, 0.0F, 9.0F, 12.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
        fins.addOrReplaceChild("fin1_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -6.0F, 0.0F, 9.0F, 12.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull E entity, float f, float g, float h, float i, float j) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        this.heat_shell.render(poseStack, vertexConsumer, i, j, k);
    }
}