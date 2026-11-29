package com.dronmod.network;

import com.dronmod.DronMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

/** Servidor -> cliente: activa por unos instantes el borde verde de curación. */
public record PetHealPayload() implements CustomPayload {
    public static final Id<PetHealPayload> ID = new Id<>(DronMod.id("pet_heal"));
    public static final PacketCodec<RegistryByteBuf, PetHealPayload> CODEC = PacketCodec.unit(new PetHealPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
