package com.techibuzz.blonk.item.custom;

import com.techibuzz.blonk.entity.ModEntities;
import com.techibuzz.blonk.entity.custom.Shell;
import com.techibuzz.blonk.item.ModItems;
import com.techibuzz.blonk.utils.ProjectileUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ShellTestingItem extends Item {
    public ShellTestingItem(Properties settings) {
        super(settings);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        if (!level.isClientSide()) {
            ProjectileUtils.spawnProjectileFromRotation(
                    (serverLevel, livingEntity, itemStack) -> new Shell(ModEntities.SHELL, user.getEyePosition(), level),
                    (ServerLevel) level,
                    new ItemStack(ModItems.SHELL_TESTING_ITEM),
                    user,
                    0.0F,
                    1.25F,
                    0.0F
            );
        }
        return InteractionResultHolder.success(user.getItemInHand(hand));
    }
}
