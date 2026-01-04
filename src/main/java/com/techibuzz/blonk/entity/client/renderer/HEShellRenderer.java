package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.HEShellModel;
import com.techibuzz.blonk.entity.custom.HEShell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class HEShellRenderer extends AbstractShellRenderer<HEShell, EntityModel<HEShell>> {
    public HEShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/he_shell.png"), new HEShellModel<>(context.bakeLayer(HEShellModel.HE_SHELL)));
    }
}
