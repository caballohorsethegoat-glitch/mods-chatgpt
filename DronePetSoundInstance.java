package com.dronmod.client;

import com.dronmod.ModSounds;
import com.dronmod.entity.DronePetEntity;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

/** Sonido de rotor suave que acompaña a la mascota. */
public class DronePetSoundInstance extends MovingSoundInstance {
    private final DronePetEntity pet;

    public DronePetSoundInstance(DronePetEntity pet) {
        super(ModSounds.DRONE_LOOP, SoundCategory.NEUTRAL, SoundInstance.createRandom());
        this.pet = pet;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.78f;
        this.pitch = 0.92f;
        this.x = pet.getX();
        this.y = pet.getY();
        this.z = pet.getZ();
    }

    @Override
    public void tick() {
        if (pet.isRemoved() || !pet.isAlive()) {
            setDone();
            return;
        }
        this.x = pet.getX();
        this.y = pet.getY();
        this.z = pet.getZ();
    }
}
