package com.dronmod.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.List;

/**
 * Efecto de impacto violeta: dibuja particulas propias y aplica debilidad en el area.
 * La logica de efectos se ejecuta en el servidor.
 */
public class DronFireZone extends AreaEffectCloudEntity {
    public DronFireZone(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (getWorld() instanceof ServerWorld sw && age % 3 == 0) {
            // Polvo violeta denso para que el efecto se distinga del fuego vanilla.
            sw.spawnParticles(DronFireballEntity.PURPLE, getX(), getY() + 0.2, getZ(),
                    12, getRadius() * 0.5, 0.25, getRadius() * 0.5, 0.012);
        }
        if (age % 10 != 0) return;
        double r = getRadius();
        List<LivingEntity> list = getWorld().getEntitiesByClass(LivingEntity.class,
                getBoundingBox().expand(0.0, 1.0, 0.0), e -> e.isAlive() && !(e instanceof DroneEntity));
        for (LivingEntity e : list) {
            double dx = e.getX() - getX(), dz = e.getZ() - getZ();
            if (dx * dx + dz * dz > r * r) continue;
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 200, 0));
        }
    }
}
