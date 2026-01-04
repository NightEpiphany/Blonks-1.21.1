package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.SmokeShellModel;
import com.techibuzz.blonk.entity.custom.SmokeShell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class SmokeShellRenderer extends AbstractShellRenderer<SmokeShell, EntityModel<SmokeShell>> {
    public SmokeShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/smoke_shell.png"), new SmokeShellModel<>(context.bakeLayer(SmokeShellModel.SMOKE_SHELL)));
    }
}
