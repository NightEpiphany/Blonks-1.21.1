package com.techibuzz.blonk;

import com.techibuzz.blonk.block.ModBlocks;
import com.techibuzz.blonk.entity.ModEntities;
import com.techibuzz.blonk.entity.client.model.*;
import com.techibuzz.blonk.entity.client.renderer.*;
import com.techibuzz.blonk.screen.ModScreens;
import com.techibuzz.blonk.screen.custom.BlonkScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;

public class BlonkClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        EntityModelLayerRegistry.registerModelLayer(ShellModel.SHELL, ShellModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SmokeShellModel.SMOKE_SHELL, SmokeShellModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HEShellModel.HE_SHELL, HEShellModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(HeatShellModel.HEAT_SHELL, HeatShellModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(DragonShellModel.DRAGON_SHELL, DragonShellModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(NuclearShellModel.NUCLEAR_SHELL, NuclearShellModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.DRAGON_SHELL, DragonShellRenderer::new);
        EntityRendererRegistry.register(ModEntities.SMOKE_SHELL, SmokeShellRenderer::new);
        EntityRendererRegistry.register(ModEntities.HE_SHELL, HEShellRenderer::new);
        EntityRendererRegistry.register(ModEntities.HEAT_SHELL, HeatShellRenderer::new);
        EntityRendererRegistry.register(ModEntities.NUCLEAR_SHELL, NuclearShellRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHELL, ShellRenderer::new);

        MenuScreens.register(ModScreens.BLONK_SCREEN_HANDLER, BlonkScreen::new);

        BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), ModBlocks.HE_SHELL_BLOCK, ModBlocks.NUCLEAR_SHELL_BLOCK, ModBlocks.DRAGON_SHELL_BLOCK, ModBlocks.HEAT_SHELL_BLOCK);
    }

}
