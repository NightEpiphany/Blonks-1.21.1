package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.ShellModel;
import com.techibuzz.blonk.entity.custom.Shell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ShellRenderer extends AbstractShellRenderer<Shell, EntityModel<Shell>>{
    public ShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/shell.png"), new ShellModel<>(context.bakeLayer(ShellModel.SHELL)));
    }
}
