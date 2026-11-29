package com.dronmod.network;

import com.dronmod.DronMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** El servidor comunica al cliente si puede mostrar controles de operador. */
public record PetPermissionPayload(boolean operator) implements CustomPayload {
    public static final Id<PetPermissionPayload> ID = new Id<>(DronMod.id("pet_permission"));
    public static final PacketCodec<RegistryByteBuf, PetPermissionPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, PetPermissionPayload::operator,
            PetPermissionPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
