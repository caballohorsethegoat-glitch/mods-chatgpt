package com.dronmod;

import com.dronmod.block.HackedDroneBlock;
import com.dronmod.block.MalignantDroneBlock;
import com.dronmod.entity.DroneEntity;
import com.dronmod.entity.DronePetEntity;
import com.dronmod.entity.DronFireballEntity;
import com.dronmod.network.EscapePayload;
import com.dronmod.network.LockPayload;
import com.dronmod.network.PetActionPayload;
import com.dronmod.network.PetHealPayload;
import com.dronmod.network.PetPermissionPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSoundGroup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

public class DronMod implements ModInitializer {
    public static final String MOD_ID = "dronmod";

    public static final EntityType<DroneEntity> DRON = Registry.register(
            Registries.ENTITY_TYPE,
            id("dron"),
            EntityType.Builder.create(DroneEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.0f, 0.7f)
                    .maxTrackingRange(10)
                    .build("dron"));

    public static final EntityType<DronePetEntity> DRONE_PET = Registry.register(
            Registries.ENTITY_TYPE,
            id("drone_pet"),
            EntityType.Builder.create(DronePetEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.72f, 0.48f)
                    .maxTrackingRange(12)
                    .trackingTickInterval(2)
                    .build("drone_pet"));

    public static final EntityType<DronFireballEntity> DRON_FIREBALL = Registry.register(
            Registries.ENTITY_TYPE,
            id("dron_fireball"),
            EntityType.Builder.<DronFireballEntity>create(DronFireballEntity::new, SpawnGroup.MISC)
                    .dimensions(0.3f, 0.3f)
                    .maxTrackingRange(4)
                    .trackingTickInterval(10)
                    .build("dron_fireball"));

    public static final Item PURPLE_FIRE_CHARGE = Registry.register(
            Registries.ITEM,
            id("purple_fire_charge"),
            new Item(new Item.Settings()));

    // Materiales del sistema de drones. Son ignífugos; el mixin también bloquea daño por explosión.
    public static final Item DRONE_SCRAP = registerProtectedItem("drone_scrap");
    public static final Item DRONE_CORE = registerProtectedItem("drone_core");
    public static final Item DRONE_BRAIN = registerProtectedItem("drone_brain");
    public static final Item HACKED_DRONE_BRAIN = registerProtectedItem("hacked_drone_brain");
    public static final Item DRONE_BATTERY = registerProtectedItem("drone_battery");

    public static final Block MALIGNANT_DRONE_BLOCK = Registry.register(
            Registries.BLOCK, id("malignant_drone_casing"),
            new MalignantDroneBlock(AbstractBlock.Settings.create()
                    .strength(2.0f, 1200.0f).requiresTool().sounds(BlockSoundGroup.METAL)));
    public static final Item MALIGNANT_DRONE_ITEM = Registry.register(
            Registries.ITEM, id("malignant_drone_casing"),
            new BlockItem(MALIGNANT_DRONE_BLOCK, new Item.Settings().fireproof()));

    public static final Block HACKED_DRONE_BLOCK = Registry.register(
            Registries.BLOCK, id("hacked_drone_casing"),
            new HackedDroneBlock(AbstractBlock.Settings.create()
                    .strength(2.0f, 1200.0f).requiresTool().sounds(BlockSoundGroup.METAL)));
    public static final Item HACKED_DRONE_ITEM = Registry.register(
            Registries.ITEM, id("hacked_drone_casing"),
            new BlockItem(HACKED_DRONE_BLOCK, new Item.Settings().fireproof()));

    private static Item registerProtectedItem(String path) {
        return Registry.register(Registries.ITEM, id(path), new Item(new Item.Settings().fireproof()));
    }

    public static boolean isProtectedItem(Item item) {
        return item == DRONE_SCRAP || item == DRONE_CORE || item == DRONE_BRAIN
                || item == HACKED_DRONE_BRAIN || item == DRONE_BATTERY
                || item == MALIGNANT_DRONE_ITEM || item == HACKED_DRONE_ITEM;
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.init();
        PayloadTypeRegistry.playS2C().register(LockPayload.ID, LockPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(EscapePayload.ID, EscapePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PetActionPayload.ID, PetActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PetHealPayload.ID, PetHealPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PetPermissionPayload.ID, PetPermissionPayload.CODEC);

        FabricDefaultAttributeRegistry.register(DRON, DroneEntity.createDroneAttributes());
        FabricDefaultAttributeRegistry.register(DRONE_PET, DronePetEntity.createDronePetAttributes());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerPlayNetworking.send(handler.getPlayer(),
                        new PetPermissionPayload(handler.getPlayer().hasPermissionLevel(2))));

        // Traslada las mascotas cargadas junto al dueño cuando cruza a otra dimensión.
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            List<DronePetEntity> ownedPets = new ArrayList<>();
            for (Entity entity : origin.iterateEntities()) {
                if (entity instanceof DronePetEntity pet
                        && player.getUuid().equals(pet.getOwnerUuid())) {
                    ownedPets.add(pet);
                }
            }
            for (DronePetEntity pet : ownedPets) {
                Entity moved = pet.moveToWorld(destination);
                if (moved instanceof DronePetEntity newPet) {
                    newPet.refreshPositionAndAngles(player.getX() + 1.25, player.getY() + 1.2,
                            player.getZ() + 0.8, player.getYaw(), 0.0f);
                    newPet.setVelocity(Vec3d.ZERO);
                }
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(EscapePayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            player.getServer().execute(() -> {
                Box box = player.getBoundingBox().expand(40.0);
                for (DroneEntity d : player.getServerWorld().getEntitiesByClass(
                        DroneEntity.class, box, e -> e.isGrabbing(player))) {
                    d.releasePlayer(true);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(PetActionPayload.ID, (payload, context) ->
                context.player().getServer().execute(() -> handlePetAction(context.player(), payload)));

        // Mientras el dron enemigo te agarra no puedes atacar, romper/poner bloques ni usar items.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
                DroneEntity.isLocked(player) ? ActionResult.FAIL : ActionResult.PASS);
        AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) ->
                DroneEntity.isLocked(player) ? ActionResult.FAIL : ActionResult.PASS);
        UseBlockCallback.EVENT.register((player, world, hand, hit) ->
                DroneEntity.isLocked(player) ? ActionResult.FAIL : ActionResult.PASS);
        UseItemCallback.EVENT.register((player, world, hand) ->
                DroneEntity.isLocked(player) ? TypedActionResult.fail(player.getStackInHand(hand))
                        : TypedActionResult.pass(ItemStack.EMPTY));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> DroneEntity.GRABBED.clear());

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(DRONE_SCRAP);
            entries.add(DRONE_CORE);
            entries.add(DRONE_BRAIN);
            entries.add(HACKED_DRONE_BRAIN);
            entries.add(DRONE_BATTERY);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(MALIGNANT_DRONE_ITEM);
            entries.add(HACKED_DRONE_ITEM);
        });
    }

    private static void handlePetAction(ServerPlayerEntity player, PetActionPayload payload) {
        String action = payload.action();
        if ("create".equals(action)) {
            if (!player.hasPermissionLevel(2)) {
                player.sendMessage(Text.translatable("message.dronmod.op_only"), true);
                return;
            }
            DronePetEntity pet = DRONE_PET.create(player.getServerWorld());
            if (pet == null) return;
            pet.refreshPositionAndAngles(player.getX() + 1.0, player.getY() + 1.0, player.getZ(),
                    player.getYaw(), 0.0f);
            pet.setOwner(player);
            pet.setTamed(true, true);
            pet.setCustomName(Text.literal("Dron de " + player.getName().getString()));
            pet.setCustomNameVisible(true);
            player.getServerWorld().spawnEntity(pet);
            player.sendMessage(Text.translatable("message.dronmod.admin_added"), true);
            return;
        }

        UUID uuid;
        try {
            uuid = UUID.fromString(payload.petUuid());
        } catch (IllegalArgumentException ex) {
            return;
        }
        DronePetEntity pet = player.getServerWorld().getEntitiesByClass(
                        DronePetEntity.class, player.getBoundingBox().expand(128.0), entity -> entity.getUuid().equals(uuid))
                .stream().findFirst().orElse(null);
        if (pet == null) return;

        boolean operator = player.hasPermissionLevel(2);
        if (!operator && !pet.isOwner(player)) {
            player.sendMessage(Text.translatable("message.dronmod.not_owner"), true);
            return;
        }

        switch (action) {
            case "toggle" -> {
                pet.setInSittingPose(!pet.isInSittingPose());
                player.sendMessage(Text.translatable(pet.isInSittingPose()
                        ? "message.dronmod.pet_paused" : "message.dronmod.pet_active"), true);
            }
            case "rename" -> {
                String name = payload.value() == null ? "" : payload.value().trim();
                if (name.isEmpty()) name = "Dron";
                if (name.length() > 24) name = name.substring(0, 24);
                pet.setCustomName(Text.literal(name));
                pet.setCustomNameVisible(true);
            }
            case "color" -> pet.setColorIndex(MathHelper.clamp(payload.color(), 0, 4));
            case "remove" -> {
                pet.discard();
                player.sendMessage(Text.translatable("message.dronmod.pet_removed"), true);
            }
        }
    }
}
