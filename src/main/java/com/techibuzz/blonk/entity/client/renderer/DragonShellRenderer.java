package com.techibuzz.blonk.entity.client.renderer;

import com.techibuzz.blonk.Blonk;
import com.techibuzz.blonk.entity.client.model.DragonShellModel;
import com.techibuzz.blonk.entity.custom.DragonShell;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class DragonShellRenderer extends AbstractShellRenderer<DragonShell, EntityModel<DragonShell>> {
    public DragonShellRenderer(EntityRendererProvider.Context context) {
        super(context, ResourceLocation.fromNamespaceAndPath(Blonk.MOD_ID, "textures/entity/shell/dragon_shell.png"), new DragonShellModel<>(context.bakeLayer(DragonShellModel.DRAGON_SHELL)));
    }
}
