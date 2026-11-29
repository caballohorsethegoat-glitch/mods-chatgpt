package com.dronmod.client;

import com.dronmod.DronMod;
import com.dronmod.entity.DronePetEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/** Usa el modelo Blockbench original y texturas tintadas para la mascota. */
public class DronePetRenderer extends MobEntityRenderer<DronePetEntity, DroneModel<DronePetEntity>> {
    private static final Identifier[] TEXTURES = new Identifier[] {
            DronMod.id("textures/entity/dron_pet_blue.png"),
            DronMod.id("textures/entity/dron_pet_green.png"),
            DronMod.id("textures/entity/dron_pet_red.png"),
            DronMod.id("textures/entity/dron_pet_purple.png"),
            DronMod.id("textures/entity/dron_pet_gold.png")
    };

    public DronePetRenderer(EntityRendererFactory.Context context) {
        super(context, new DroneModel<>(), 0.25f);
    }

    @Override
    public Identifier getTexture(DronePetEntity entity) {
        int index = Math.max(0, Math.min(TEXTURES.length - 1, entity.getColorIndex()));
        return TEXTURES[index];
    }
}
