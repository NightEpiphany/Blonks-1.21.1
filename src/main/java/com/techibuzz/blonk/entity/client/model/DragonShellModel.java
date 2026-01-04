package com.techibuzz.blonk.entity.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.custom.DragonShell;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class DragonShellModel<E extends DragonShell> extends EntityModel<@NotNull E> {
    public static final ModelLayerLocation DRAGON_SHELL = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "dragon_shell"), "main");

    private final ModelPart dragon_shell;

    public DragonShellModel(ModelPart root) {
        super();
        this.dragon_shell = root.getChild("dragon_shell");
	}

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition dragon_shell = partdefinition.addOrReplaceChild("dragon_shell", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -7.0F, 4.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0,4,-5.0F,0.0F, (float) -Math.PI, (float) (Math.PI)));
        PartDefinition bone2 = dragon_shell.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(0, 18).addBox(-5.0F, 2.0F, -4.0F, 10.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        bone2.addOrReplaceChild("vertical_fins_r1", CubeListBuilder.create().texOffs(0, 29).addBox(-5.0F, 0.0F, -5.5F, 10.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 1.5F, 0.0F, 0.0F, -1.5708F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull E entity, float f, float g, float h, float i, float j) {

    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, int k) {
        this.dragon_shell.render(poseStack, vertexConsumer, i, j, k);
    }
}