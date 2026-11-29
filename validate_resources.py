#!/usr/bin/env python3
"""Quick validation of Dron Mod data/resource files before the Gradle build."""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RESOURCES = ROOT / "src" / "main" / "resources"
errors: list[str] = []
json_files = sorted(RESOURCES.rglob("*.json"))
parsed: dict[Path, object] = {}

for path in json_files:
    try:
        parsed[path] = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        errors.append(f"JSON inválido: {path.relative_to(ROOT)} ({exc})")

required_files = [
    "fabric.mod.json",
    "dronmod.mixins.json",
    "dronmod.client.mixins.json",
    "assets/dronmod/sounds.json",
    "assets/dronmod/models/dron_quads.json",
    "assets/dronmod/textures/entity/dron.png",
    "assets/dronmod/textures/entity/dron_pet_blue.png",
    "assets/dronmod/textures/entity/dron_pet_green.png",
    "assets/dronmod/textures/entity/dron_pet_red.png",
    "assets/dronmod/textures/entity/dron_pet_purple.png",
    "assets/dronmod/textures/entity/dron_pet_gold.png",
    "data/dronmod/recipe/drone_battery.json",
    "data/dronmod/recipe/drone_core.json",
    "data/dronmod/recipe/hacked_drone_brain.json",
    "data/dronmod/recipe/hacked_drone_casing.json",
    "data/dronmod/recipe/malignant_drone_casing.json",
]
for relative in required_files:
    if not (RESOURCES / relative).is_file():
        errors.append(f"Falta recurso obligatorio: src/main/resources/{relative}")

for path in RESOURCES.rglob("*.png"):
    try:
        if path.read_bytes()[:8] != b"\x89PNG\r\n\x1a\n":
            errors.append(f"PNG inválido: {path.relative_to(ROOT)}")
    except OSError as exc:
        errors.append(f"No se pudo leer {path.relative_to(ROOT)}: {exc}")

for path in RESOURCES.rglob("*.ogg"):
    try:
        if path.read_bytes()[:4] != b"OggS":
            errors.append(f"OGG inválido: {path.relative_to(ROOT)}")
    except OSError as exc:
        errors.append(f"No se pudo leer {path.relative_to(ROOT)}: {exc}")

# Check texture and model-parent references used by the vanilla JSON models.
for model_path in (RESOURCES / "assets/dronmod/models").rglob("*.json"):
    model = parsed.get(model_path)
    if not isinstance(model, dict):
        continue
    textures = model.get("textures", {})
    if isinstance(textures, dict):
        for texture in textures.values():
            if not isinstance(texture, str) or texture.startswith("#"):
                continue
            if ":" in texture:
                namespace, resource = texture.split(":", 1)
            else:
                namespace, resource = "minecraft", texture
            if namespace == "dronmod":
                texture_file = RESOURCES / f"assets/dronmod/textures/{resource}.png"
                if not texture_file.is_file():
                    errors.append(f"Textura referenciada inexistente en {model_path.relative_to(ROOT)}: {texture}")
    parent = model.get("parent")
    if isinstance(parent, str) and parent.startswith("dronmod:"):
        namespace, resource = parent.split(":", 1)
        parent_file = RESOURCES / f"assets/{namespace}/models/{resource}.json"
        if not parent_file.is_file():
            errors.append(f"Modelo padre inexistente en {model_path.relative_to(ROOT)}: {parent}")

# Ensure every sound event points to an OGG present in this mod's sound folder.
sounds_path = RESOURCES / "assets/dronmod/sounds.json"
sounds = parsed.get(sounds_path)
if isinstance(sounds, dict):
    for event, definition in sounds.items():
        for entry in definition.get("sounds", []) if isinstance(definition, dict) else []:
            name = entry.get("name") if isinstance(entry, dict) else None
            if isinstance(name, str) and name.startswith("dronmod:"):
                sound_file = RESOURCES / f"assets/dronmod/sounds/{name.split(':', 1)[1]}.ogg"
                if not sound_file.is_file():
                    errors.append(f"Audio inexistente para el evento {event}: {name}")

if errors:
    print("Validación de recursos: ERROR")
    for error in errors:
        print(f" - {error}")
    sys.exit(1)

print(f"Validación correcta: {len(json_files)} JSON; texturas, sonidos y recursos obligatorios verificados.")
