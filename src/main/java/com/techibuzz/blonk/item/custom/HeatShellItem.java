package com.techibuzz.blonk.item.custom;

import com.techibuzz.blonk.entity.ModEntities;
import com.techibuzz.blonk.entity.custom.HeatShell;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class HeatShellItem extends ShellItem {
    public HeatShellItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new HeatShell(ModEntities.HEAT_SHELL, pos, level, direction);
    }

    @Override
    public float getDragFactor() {
        return 0.6f;
    }
}
