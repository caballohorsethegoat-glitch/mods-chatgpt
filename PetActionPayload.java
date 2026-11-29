package com.dronmod.network;

import com.dronmod.DronMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Solicitudes de menú; el servidor valida dueño/permisos antes de aplicar cambios. */
public record PetActionPayload(String action, String petUuid, String value, int color) implements CustomPayload {
    public static final Id<PetActionPayload> ID = new Id<>(DronMod.id("pet_action"));
    public static final PacketCodec<RegistryByteBuf, PetActionPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, PetActionPayload::action,
            PacketCodecs.STRING, PetActionPayload::petUuid,
            PacketCodecs.STRING, PetActionPayload::value,
            PacketCodecs.VAR_INT, PetActionPayload::color,
            PetActionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
