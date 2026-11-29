package com.dronmod.client;

import com.dronmod.entity.DronePetEntity;
import com.dronmod.network.PetActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Menú de mascotas. El servidor decide permisos y valida que la mascota pertenezca al jugador. */
public class DronePetsScreen extends Screen {
    private static final int PANEL_WIDTH = 270;
    private static final int PANEL_HEIGHT = 220;

    private final List<DronePetEntity> pets = new ArrayList<>();
    private final List<UUID> petIds = new ArrayList<>();
    private UUID selectedPet;
    private int selectedColor;
    private TextFieldWidget nameField;
    private long openedAt;

    public DronePetsScreen() {
        super(Text.translatable("screen.dronmod.pets"));
        this.openedAt = System.currentTimeMillis();
    }

    @Override
    protected void init() {
        pets.clear();
        petIds.clear();
        PlayerEntity player = client.player;
        boolean operator = player != null && DronePetClientState.isOperator();
        if (client.world != null && player != null) {
            pets.addAll(client.world.getEntitiesByClass(DronePetEntity.class,
                    player.getBoundingBox().expand(64.0), pet -> {
                        UUID owner = pet.getOwnerUuid();
                        return operator || (owner != null && owner.equals(player.getUuid()));
                    }));
            pets.sort(Comparator.comparingDouble(p -> p.squaredDistanceTo(player)));
        }
        for (DronePetEntity pet : pets) petIds.add(pet.getUuid());
        if (selectedPet == null || !petIds.contains(selectedPet)) {
            selectedPet = petIds.isEmpty() ? null : petIds.get(0);
        }
        DronePetEntity selected = selectedPet == null ? null : findSelected();
        if (selected != null) {
            selectedColor = selected.getColorIndex();
        }

        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        for (int i = 0; i < pets.size() && i < 5; i++) {
            DronePetEntity pet = pets.get(i);
            UUID id = pet.getUuid();
            String petName = pet.getCustomName() == null ? "Dron" : pet.getCustomName().getString();
            String state = pet.isInSittingPose() ? " · pausado" : " · activo";
            ButtonWidget row = ButtonWidget.builder(Text.literal(petName + state), button -> {
                selectedPet = id;
                DronePetEntity current = findSelected();
                if (current != null) {
                    selectedColor = current.getColorIndex();
                    if (nameField != null) nameField.setText(current.getCustomName() == null
                            ? "Dron" : current.getCustomName().getString());
                }
            }).dimensions(left + 12, top + 34 + i * 22, 246, 20).build();
            addDrawableChild(row);
        }

        nameField = new TextFieldWidget(textRenderer, left + 12, top + 166, 150, 20, Text.literal("Nombre"));
        nameField.setMaxLength(24);
        if (selected != null && selected.getCustomName() != null) {
            nameField.setText(selected.getCustomName().getString());
        }
        addDrawableChild(nameField);

        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.dronmod.rename"), button -> send("rename"))
                .dimensions(left + 168, top + 166, 90, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.dronmod.toggle"), button -> send("toggle"))
                .dimensions(left + 12, top + 191, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.dronmod.color"), button -> {
                    selectedColor = (selectedColor + 1) % 5;
                    send("color");
                }).dimensions(left + 96, top + 191, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.dronmod.remove"), button -> send("remove"))
                .dimensions(left + 180, top + 191, 78, 20).build());

        if (operator) {
            addDrawableChild(ButtonWidget.builder(Text.translatable("screen.dronmod.add"), button -> {
                ClientPlayNetworking.send(new PetActionPayload("create", "", "", 0));
            }).dimensions(left + PANEL_WIDTH - 92, top + 8, 80, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                .dimensions(left + 12, top + 8, 70, 20).build());
    }

    private DronePetEntity findSelected() {
        if (selectedPet == null || client.world == null) return null;
        for (DronePetEntity pet : pets) if (pet.getUuid().equals(selectedPet)) return pet;
        return null;
    }

    private void send(String action) {
        if (selectedPet == null) return;
        String value = nameField == null ? "" : nameField.getText();
        ClientPlayNetworking.send(new PetActionPayload(action, selectedPet.toString(), value, selectedColor));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        float progress = Math.min(1.0f, (System.currentTimeMillis() - openedAt) / 210.0f);
        progress = 1.0f - (1.0f - progress) * (1.0f - progress);
        float scale = 0.84f + 0.16f * progress;
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(width / 2.0, height / 2.0, 0.0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-width / 2.0, -height / 2.0, 0.0);

        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE9161D2B);
        context.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFF8D6BFF);
        context.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + PANEL_HEIGHT - 1, 0x442D3950);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 13, 0xFFFFFF);
        if (pets.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("screen.dronmod.empty"), width / 2, top + 74, 0xD7DCE8);
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("screen.dronmod.empty_hint"), width / 2, top + 89, 0xAAB4C4);
        } else {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.dronmod.choose"),
                    left + 12, top + 23, 0xBFCBE0);
            DronePetEntity selected = findSelected();
            if (selected != null) {
                context.drawTextWithShadow(textRenderer,
                        Text.translatable("screen.dronmod.selected", selected.getColorIndex() + 1),
                        left + 12, top + 147, 0xD4DCEC);
            }
        }
        super.render(context, mouseX, mouseY, delta);
        matrices.pop();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
