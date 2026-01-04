package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.NuclearShellModel;
import com.techibuzz.blonk.entity.custom.NuclearShell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class NuclearShellRenderer extends AbstractShellRenderer<NuclearShell, EntityModel<NuclearShell>> {
    public NuclearShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/nuclear_shell.png"), new NuclearShellModel<>(context.bakeLayer(NuclearShellModel.NUCLEAR_SHELL)));
    }
}
