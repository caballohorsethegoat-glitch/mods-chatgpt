# Estado de la revisión fuente

Versión del proyecto: 1.2.0  
Minecraft: 1.21.1  
Fabric Loader: 0.16.9  
Yarn: 1.21.1+build.3  
Fabric API: 0.115.0+1.21.1  
Java: 21  
Gradle: 8.10.2

## Funciones presentes en el código

- Entidad separada de dron mascota, con dueño, seguimiento en vuelo, persistencia y selección de cinco texturas.
- Teletransporte de la mascota junto al dueño cuando queda lejos y sigue cargada; evento para cambios de dimensión y mixins para llamadas de teletransporte de `ServerPlayerEntity`.
- Curación al dueño cada 100 ticks: un punto de vida (medio corazón), partículas verdes, sonido y aviso visual en el HUD.
- Menú de mascotas con apertura animada, tecla configurable U, renombrar, cambiar color, activar/pausar y quitar.
- Sincronización S2C del permiso OP y validación de permisos/propiedad en el servidor.
- Opción para operadores para añadir mascotas desde el menú.
- Carcasa hackeada activada con batería y carcasa maligna colocable para despertar al enemigo.
- Chatarra, núcleo, cerebro, cerebro hackeado y batería con modelos, texturas, traducciones, recetas y drops.
- Resistencia alta a explosiones para las carcasas y protección de materiales contra fuego/lava/explosiones.
- Probabilidad del 50% de romper aspas tras dos golpes de jugador; si ocurre, se ocultan y el dron desciende mientras conserva su lógica de ataque.
- Se conserva sin cambios el comportamiento de combate que venía en el código fuente original.
- Mezcla de sonido de aspas y estática reajustada; las aspas destacan y la estática queda reducida.
- Workflow de GitHub Actions para validar recursos, compilar con Java 21/Gradle 8.10.2 y subir el JAR como artefacto.

## Validaciones hechas en este entorno

- Sintaxis de JSON de los recursos.
- Presencia de texturas PNG y audios OGG y sus firmas de archivo.
- Comprobación de los recursos esenciales del mod.

## Pendiente de validar en GitHub / Minecraft

- Compilación real del proyecto con Gradle y Loom.
- Arranque de un cliente Minecraft 1.21.1 Fabric y pruebas en un mundo.
- Prueba de carga/descarga de chunks, múltiples mascotas, operadores y cambio de dimensión en un servidor real.

La máquina de edición no tenía Gradle instalado ni acceso de red para descargar sus dependencias. Por ese motivo, esta entrega es un proyecto fuente listo para GitHub, no un JAR compilado y validado localmente.
