package com.dronmod.entity;

import com.dronmod.network.PetHealPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.EnumSet;

/** Dron amistoso: sigue a su dueño, se teletransporta si queda atrás y lo cura. */
public class DronePetEntity extends TameableEntity {
    private static final DustParticleEffect HEAL_PARTICLE =
            new DustParticleEffect(new Vector3f(0.18f, 0.95f, 0.38f), 1.25f);
    private static final String COLOR_KEY = "DronePetColor";
    private static final int HEAL_INTERVAL = 100; // 5 segundos

    /** Estado local del cliente para iniciar una sola vez el sonido de aspas. */
    public boolean soundStarted = false;

    public DronePetEntity(EntityType<? extends TameableEntity> type, World world) {
        super(type, world);
        this.moveControl = new FlightMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createDronePetAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_FLYING_SPEED, 0.75)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        return new BirdNavigation(this, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new FollowOwnerHoverGoal(this));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // La mascota puede recibir daño normal, pero nunca transmite daño a su dueño.
        return super.damage(source, amount);
    }

    public int getColorIndex() {
        return this.getDataTracker().get(DronePetData.COLOR);
    }

    public void setColorIndex(int value) {
        this.getDataTracker().set(DronePetData.COLOR, MathHelper.clamp(value, 0, 4));
    }

    @Override
    protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(DronePetData.COLOR, 0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt(COLOR_KEY, getColorIndex());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains(COLOR_KEY)) setColorIndex(nbt.getInt(COLOR_KEY));
    }

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    public boolean isBreedingItem(net.minecraft.item.ItemStack stack) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || isInSittingPose() || age % HEAL_INTERVAL != 0) return;
        if (!(getOwner() instanceof PlayerEntity owner) || !owner.isAlive() || owner.isSpectator()) return;
        if (distanceTo(owner) > 16.0 || owner.getHealth() >= owner.getMaxHealth()) return;

        // 1 punto de vida = medio corazón. Solo se cura al dueño registrado.
        owner.heal(1.0f);
        if (getWorld() instanceof ServerWorld serverWorld) {
            Vec3d start = getPos().add(0, getHeight() * 0.55, 0);
            Vec3d end = owner.getPos().add(0, owner.getHeight() * 0.75, 0);
            for (int i = 0; i <= 18; i++) {
                double f = i / 18.0;
                serverWorld.spawnParticles(HEAL_PARTICLE,
                        start.x + (end.x - start.x) * f,
                        start.y + (end.y - start.y) * f,
                        start.z + (end.z - start.z) * f,
                        1, 0.015, 0.015, 0.015, 0.0);
            }
            serverWorld.spawnParticles(HEAL_PARTICLE, owner.getX(), (owner.getY() + owner.getHeight() * 0.55), owner.getZ(),
                    14, 0.45, 0.55, 0.45, 0.03);
            serverWorld.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                    SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.75f, 1.45f);
            if (owner instanceof ServerPlayerEntity serverPlayer) {
                ServerPlayNetworking.send(serverPlayer, new PetHealPayload());
            }
        }
    }

    private static final class DronePetData {
        private static final net.minecraft.entity.data.TrackedData<Integer> COLOR =
                net.minecraft.entity.data.DataTracker.registerData(
                        DronePetEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.INTEGER);
    }

    private static final class FollowOwnerHoverGoal extends Goal {
        private final DronePetEntity pet;

        private FollowOwnerHoverGoal(DronePetEntity pet) {
            this.pet = pet;
            setControls(EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return !pet.isInSittingPose() && pet.getOwner() instanceof PlayerEntity owner && owner.isAlive();
        }

        @Override
        public boolean shouldContinue() {
            return canStart();
        }

        @Override
        public void tick() {
            if (!(pet.getOwner() instanceof PlayerEntity owner)) return;
            double distanceSquared = pet.squaredDistanceTo(owner);
            if (distanceSquared > 28.0 * 28.0) {
                double angle = pet.random.nextDouble() * Math.PI * 2.0;
                double x = owner.getX() + Math.cos(angle) * 1.6;
                double z = owner.getZ() + Math.sin(angle) * 1.6;
                pet.refreshPositionAndAngles(x, owner.getY() + 1.4, z, owner.getYaw(), 0.0f);
                pet.getNavigation().stop();
                pet.setVelocity(Vec3d.ZERO);
                return;
            }

            double angle = pet.age * 0.035 + pet.getId();
            double x = owner.getX() + Math.cos(angle) * 1.45;
            double z = owner.getZ() + Math.sin(angle) * 1.45;
            double y = owner.getY() + 1.25 + Math.sin(pet.age * 0.12) * 0.16;
            if (distanceSquared > 2.25) pet.getMoveControl().moveTo(x, y, z, 1.15);
            else pet.setVelocity(pet.getVelocity().multiply(0.72));

            double dx = owner.getX() - pet.getX();
            double dz = owner.getZ() - pet.getZ();
            pet.setYaw((float) (-MathHelper.atan2(dx, dz) * 180.0 / Math.PI));
            pet.setBodyYaw(pet.getYaw());
        }
    }
}
