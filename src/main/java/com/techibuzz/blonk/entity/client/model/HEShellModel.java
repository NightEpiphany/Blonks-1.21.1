package com.techibuzz.blonk.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.custom.HEShell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HEShellModel<E extends HEShell> extends EntityModel<@NotNull E> {
    public static final ModelLayerLocation HE_SHELL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "he_shell"), "main");

	private final ModelPart he_shell;

    public HEShellModel(ModelPart root) {
        super();
		this.he_shell = root.getChild("he_shell");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();

		PartDefinition he_shell = modelPartData.addOrReplaceChild("he_shell", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0,0,-3,0.0F, (float) -Math.PI, 0.0F));
		PartDefinition fins = he_shell.addOrReplaceChild("fins", CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, 2.0F, 0.0F, 8.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.rotation(0.0F, 0.0F, 0.0F));
		fins.addOrReplaceChild("vertical_fins_r1", CubeListBuilder.create().texOffs(0, 19).addBox(-8.0F, 0.0F, -2.5F, 8.0F, 0.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.0F, 2.5F, 0.0F, 0.0F, -1.5708F));
		
        return LayerDefinition.create(modelData, 32, 32);
	}

	@Override
	public void setupAnim(@NotNull E entity, float f, float g, float h, float i, float j) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
		this.he_shell.render(poseStack, vertexConsumer, i, j, k);
	}
}