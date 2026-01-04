package com.techibuzz.blonk.item.custom;

import com.techibuzz.blonk.entity.ModEntities;
import com.techibuzz.blonk.entity.custom.DragonShell;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class DragonShellItem extends ShellItem {
    public DragonShellItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new DragonShell(ModEntities.DRAGON_SHELL, pos, level, direction);
    }

    @Override
    public float getDragFactor() {
        return 0.9f;
    }
}
