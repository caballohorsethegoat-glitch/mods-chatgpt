# Dron Mod — Fabric 1.21.1

Proyecto fuente de un mod para **Minecraft Java 1.21.1**, Fabric Loader, Fabric API y Java 21.

## Subir este proyecto a GitHub

1. Crea un repositorio vacío en GitHub.
2. Descomprime este ZIP y sube **todo el contenido de esta carpeta** a la raíz del repositorio. Asegúrate de incluir la carpeta oculta `.github`.
3. Confirma los cambios en la rama `main`.
4. Abre la pestaña **Actions**. El flujo **Build Dron Mod** se ejecuta automáticamente al subir cambios.
5. Cuando termine correctamente, abre la ejecución más reciente y descarga el artefacto `dronmod-fabric-1.21.1`. Dentro estará el `.jar` compilado.

También puedes subirlo desde la terminal:

```bash
git init
git add .
git commit -m "Subir Dron Mod"
git branch -M main
git remote add origin https://github.com/TU-USUARIO/TU-REPOSITORIO.git
git push -u origin main
```

Cambia `TU-USUARIO/TU-REPOSITORIO` por la dirección de tu repositorio.

## Requisitos

- Minecraft Java Edition 1.21.1
- Fabric Loader 0.16.9 o superior compatible
- Fabric API para Minecraft 1.21.1
- Java 21
- Gradle 8.10.2

La compilación automática de GitHub usa Java 21 y Gradle 8.10.2. El proyecto no incluye `gradlew` porque el ZIP de entrada no contenía el JAR del wrapper; el workflow instala Gradle directamente antes de compilar.

## Funciones incluidas en el código fuente

### Dron enemigo

- Entidad enemiga independiente que persigue al jugador, lo agarra y conserva el comportamiento de vuelo del mod.
- Conserva sin cambios el comportamiento de combate que ya estaba presente en el proyecto fuente original.
- El efecto persistente del impacto utiliza partículas violetas; no recolorea las llamas vanilla naranjas.
- Se obtiene mediante una carcasa fabricable y colocable; no se registra un huevo generador.
- Suelta chatarra y tiene probabilidades separadas de soltar núcleo, cerebro y batería.
- Después de dos golpes de jugador puede perder las aspas; si ocurre, desciende lentamente y conserva su lógica de ataque.

### Dron mascota

- La carcasa hackeada requiere un cerebro hackeado para fabricarse.
- Se coloca como bloque y se despierta haciendo clic derecho con una batería de dron.
- La mascota queda vinculada al jugador que la activa y se guarda como entidad persistente.
- Sigue al dueño a corta distancia; si queda lejos y la entidad continúa cargada, se teletransporta cerca.
- Se traslada con el dueño cuando cambia de dimensión y cuando el servidor ejecuta teletransportes del jugador.
- Cura únicamente al dueño: medio corazón cada cinco segundos, cuando está herido y dentro del alcance configurado.
- La curación usa partículas verdes, sonido y un efecto verde difuminado en los bordes de la pantalla.
- Incluye cinco colores, nombre personalizado y estado activo/pausado.

### Menú

- Tecla inicial **U**, configurable desde **Opciones → Controles**.
- Animación de acercamiento al abrir.
- Jugadores normales administran sus propias mascotas: nombre, color, activar/pausar y quitar.
- Los operadores pueden añadir mascotas y administrar las mascotas que estén cargadas cerca.
- El servidor valida permisos y propiedad antes de ejecutar las acciones.

### Objetos, bloques y recetas

- Chatarra de dron: drop del enemigo.
- Núcleo de dron: drop y receta de fabricación.
- Cerebro de dron: drop del enemigo.
- Cerebro hackeado: receta con cerebro, lapislázuli y redstone.
- Batería de dron: receta y drop del enemigo.
- Carcasa maligna: necesita chatarra, núcleo y cerebro normal.
- Carcasa hackeada: necesita chatarra, núcleo y cerebro hackeado.
- Las carcasas se rompen con pico y tienen resistencia alta a explosiones.
- Los objetos principales son ignífugos; el mixin también evita que los objetos tirados reciban daño de fuego, lava y explosiones.

### Audio y apariencia

- Bucle de aspas más presente que la estática.
- Estática reducida y sonido de carga atenuado.
- Modelo Blockbench del dron original y textura distinta para cada color de mascota.

## Estado de la compilación

El proyecto incluye un workflow para compilarlo en GitHub Actions. La validación local de recursos comprueba los JSON, PNG, OGG y archivos esenciales. **No afirmo que el `.jar` ya esté compilado o probado dentro del juego desde este entorno**: la ejecución real de Gradle se realiza al subir el repositorio a GitHub y revisar el resultado de Actions.

## Compilar localmente

Desde la raíz del repositorio, con Java 21 y Gradle 8.10.2 instalados:

```bash
python3 tools/validate_resources.py
gradle --no-daemon clean build
```

El resultado se genera en `build/libs/`.

## Alcance del comportamiento enemigo

Esta revisión no cambia el comportamiento de combate que ya venía en el código fuente. Los cambios de esta entrega se concentran en el sistema de mascotas, los objetos, las recetas, el menú, la protección de materiales, el audio y el seguimiento del jugador.
