package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.HeatShellModel;
import com.techibuzz.blonk.entity.custom.HeatShell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class HeatShellRenderer extends AbstractShellRenderer<HeatShell, EntityModel<HeatShell>> {
    public HeatShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/heat_shell.png"), new HeatShellModel<>(context.bakeLayer(HeatShellModel.HEAT_SHELL)));
    }
}
