package com.dronmod.mixin;

import com.dronmod.entity.DronePetEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Mueve las mascotas cargadas junto al jugador cuando usa /tp u otra teletransportación. */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerTeleportMixin {
    @Unique private ServerWorld dronmod$originWorld;
    @Unique private double dronmod$originX;
    @Unique private double dronmod$originY;
    @Unique private double dronmod$originZ;

    @Inject(method = "requestTeleport(DDD)V", at = @At("HEAD"))
    private void dronmod$captureRequestTeleport(double x, double y, double z, CallbackInfo ci) {
        dronmod$captureOrigin();
    }

    @Inject(method = "requestTeleport(DDD)V", at = @At("TAIL"))
    private void dronmod$followRequestTeleport(double x, double y, double z, CallbackInfo ci) {
        dronmod$movePetsAfterTeleport();
    }

    @Inject(method = "teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V", at = @At("HEAD"))
    private void dronmod$captureTeleport(ServerWorld targetWorld, double x, double y, double z,
                                          float yaw, float pitch, CallbackInfo ci) {
        dronmod$captureOrigin();
    }

    @Inject(method = "teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V", at = @At("TAIL"))
    private void dronmod$followTeleport(ServerWorld targetWorld, double x, double y, double z,
                                        float yaw, float pitch, CallbackInfo ci) {
        dronmod$movePetsAfterTeleport();
    }

    @Unique
    private void dronmod$captureOrigin() {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        dronmod$originWorld = player.getServerWorld();
        dronmod$originX = player.getX();
        dronmod$originY = player.getY();
        dronmod$originZ = player.getZ();
    }

    @Unique
    private void dronmod$movePetsAfterTeleport() {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        ServerWorld currentWorld = player.getServerWorld();
        // Los cambios de dimensión se gestionan con ServerEntityWorldChangeEvents.
        if (dronmod$originWorld == null || dronmod$originWorld != currentWorld) return;

        UUID ownerId = player.getUuid();
        Box oldArea = new Box(dronmod$originX - 96.0, dronmod$originY - 48.0, dronmod$originZ - 96.0,
                dronmod$originX + 96.0, dronmod$originY + 48.0, dronmod$originZ + 96.0);
        List<DronePetEntity> pets = new ArrayList<>(dronmod$originWorld.getEntitiesByClass(
                DronePetEntity.class, oldArea, pet -> ownerId.equals(pet.getOwnerUuid())));

        for (DronePetEntity pet : pets) {
            pet.refreshPositionAndAngles(player.getX() + 1.25, player.getY() + 1.2,
                    player.getZ() + 0.8, player.getYaw(), 0.0f);
            pet.setVelocity(Vec3d.ZERO);
            pet.getNavigation().stop();
        }
        dronmod$originWorld = null;
    }
}
