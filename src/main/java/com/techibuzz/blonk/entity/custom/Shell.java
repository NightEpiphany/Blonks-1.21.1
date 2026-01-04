package com.techibuzz.blonk.entity.custom;

import com.techibuzz.blonk.block.ModBlocks;
import com.techibuzz.blonk.block.entity.BlonkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class Shell extends AbstractHurtingProjectile {
    protected float explosionPower = 2f;
    protected float blonkExplosionScalingFactor = 2f;
    protected float entityDamage = 16.0f;
    protected float gravity = 0.005f;
    private float prevYaw;
    private float prevPitch;
    private float currentYaw;
    private float currentPitch;
    private boolean firstTick = true;

    public Shell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public Shell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level) {
        super(entityType, position.x(), position.y(), position.z(), level);
    }

    public Shell(EntityType<? extends @NotNull AbstractHurtingProjectile> entityType, Position position, Level level, Direction direction) {
        super(entityType, position.x(), position.y(), position.z(), level);

        initializeRotationFromDirection(direction);
    }

    void initializeRotationFromDirection(Direction direction) {

        Vec3 dirVec = new Vec3(
                direction.getStepX(),
                direction.getStepY(),
                direction.getStepZ()
        ).normalize();


        updateRotationFromDirection(dirVec);


        this.firstTick = true;
    }

    private void updateRotationFromDirection(Vec3 direction) {
        double horizontalDistance = Math.sqrt(direction.x * direction.x + direction.z * direction.z);

        float yaw = (float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F;

        float pitch = (float) Math.toDegrees(Math.atan2(direction.y, horizontalDistance));

        this.currentYaw = yaw;
        this.currentPitch = pitch;

        if (this.firstTick) {
            this.prevYaw = this.currentYaw;
            this.prevPitch = this.currentPitch;
            this.firstTick = false;
        }

        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    @Override
    public void tick() {
        super.tick();

        this.prevYaw = this.currentYaw;
        this.prevPitch = this.currentPitch;


        Vec3 deltaMovement = this.getDeltaMovement();
        if (deltaMovement.lengthSqr() > 0.001) {
            updateRotationFromDirection(deltaMovement.normalize());
        }

        this.applyGravity();
    }

    public float getRenderYaw(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevYaw, this.currentYaw);
    }

    public float getRenderPitch(float partialTicks) {
        return Mth.lerp(partialTicks, this.prevPitch, this.currentPitch);
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity, inaccuracy);

        Vec3 direction = new Vec3(x, y, z).normalize();
        updateRotationFromDirection(direction);
    }

    @Override
    public void setDeltaMovement(Vec3 deltaMovement) {
        super.setDeltaMovement(deltaMovement);

        if (deltaMovement.lengthSqr() > 0.001) {
            updateRotationFromDirection(deltaMovement.normalize());
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity hitEntity = result.getEntity();
            Entity owner = this.getOwner();

            DamageSource damageSource = this.damageSources().explosion(owner, hitEntity);
            hitEntity.hurt(damageSource, this.entityDamage);
            EnchantmentHelper.doPostAttackEffects(serverLevel, hitEntity, damageSource);

            this.explode(hitEntity.getOnPos(), false);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.explode(blockHitResult.getBlockPos(), false);
    }

    public void explode(BlockPos pos, boolean createFire) {
        if (this.level() instanceof ServerLevel serverLevel) {
            // Bigger explosion if shell directly hits a blonk
            if (serverLevel.getBlockEntity(pos) instanceof BlonkBlockEntity) {
                serverLevel.explode(this, this.getX(), this.getY(), this.getZ(), this.explosionPower * this.blonkExplosionScalingFactor, true, Level.ExplosionInteraction.MOB);

                serverLevel.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                serverLevel.addFreshEntity(new ItemEntity(serverLevel, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(ModBlocks.BROKEN_BLONK.asItem())));
            } else {
                serverLevel.explode(this, this.getX(), this.getY(), this.getZ(), this.explosionPower, createFire, Level.ExplosionInteraction.MOB);
            }
            // Replace any blonks with the broken one if in a 3x3 region around explosion
            for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                BlockState originalBlockState = serverLevel.getBlockState(blockPos);
                if (originalBlockState.hasProperty(BlockStateProperties.FACING) &&
                        serverLevel.getBlockEntity(blockPos) instanceof BlonkBlockEntity) {
                    serverLevel.setBlockAndUpdate(blockPos, ModBlocks.BROKEN_BLONK.defaultBlockState()
                            .setValue(BlockStateProperties.FACING,
                                    originalBlockState.getValue(BlockStateProperties.FACING)));
                    serverLevel.playSound(null, blockPos, SoundEvents.BIG_DRIPLEAF_BREAK, SoundSource.BLOCKS);
                    serverLevel.gameEvent(this, GameEvent.BLOCK_CHANGE, blockPos);
                } else if (serverLevel.getBlockEntity(blockPos) instanceof BlonkBlockEntity) {
                    serverLevel.setBlockAndUpdate(blockPos, ModBlocks.BROKEN_BLONK.defaultBlockState());
                    serverLevel.playSound(null, blockPos, SoundEvents.BIG_DRIPLEAF_BREAK, SoundSource.BLOCKS);
                    serverLevel.gameEvent(this, GameEvent.BLOCK_CHANGE, blockPos);
                }
            }
        }
        this.discard();
    }

    @Override
    protected void applyGravity() {
        this.setDeltaMovement(this.getDeltaMovement().subtract(0.0F, this.gravity, 0.0F));
    }

    @Override
    public boolean isOnFire() {
        return false;
    }
}
