package com.techibuzz.blonk.utils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Objects;
import java.util.function.Consumer;

public class ProjectileUtils {

    public static <T extends Projectile> void spawnProjectileUsingShoot(ProjectileFactory<T> factory, ServerLevel level, ItemStack spawnedFrom, LivingEntity owner, double x, double y, double z, float velocity, float inaccuracy) {
        T t = factory.create(level, owner, spawnedFrom);
        spawnProjectile(t, level, spawnedFrom, (projectile) -> projectile.shoot(x, y, z, velocity, inaccuracy));
    }
    public static <T extends Projectile> void spawnProjectile(T projectile, ServerLevel level, ItemStack stack, Consumer<T> adapter) {
        adapter.accept(projectile);
        level.addFreshEntity(projectile);
        applyOnProjectileSpawned(level, stack, projectile);
    }

    public static <T extends Projectile> void applyOnProjectileSpawned(ServerLevel level, ItemStack spawnedFrom, T p) {
        if (p instanceof AbstractArrow abstractArrow) {
            EnchantmentHelper.onProjectileSpawned(level, spawnedFrom, abstractArrow, (item) -> {
            });
            ItemStack itemStack = abstractArrow.getWeaponItem();
            if (!itemStack.isEmpty() && !spawnedFrom.getItem().equals(itemStack.getItem())) {
                Objects.requireNonNull(abstractArrow);
                EnchantmentHelper.onProjectileSpawned(level, itemStack, abstractArrow, i -> abstractArrow.firedFromWeapon = null);
            }
        }

    }

    public static <T extends Projectile> void spawnProjectileFromRotation(
            ProjectileFactory<T> factory, ServerLevel level, ItemStack spawnedFrom, LivingEntity owner, float z, float velocity, float inaccuracy
    ) {
        spawnProjectile(
                factory.create(level, owner, spawnedFrom),
                level,
                spawnedFrom,
                projectile -> projectile.shootFromRotation(owner, owner.getXRot(), owner.getYRot(), z, velocity, inaccuracy)
        );
    }

    @FunctionalInterface
    public interface ProjectileFactory<T extends Projectile> {
        T create(ServerLevel serverLevel, LivingEntity livingEntity, ItemStack itemStack);
    }
}
