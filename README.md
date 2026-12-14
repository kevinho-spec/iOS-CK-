# iOS CK

Cámara Android con una interfaz original inspirada en los controles de cámaras móviles contemporáneas. El objetivo de dispositivo de referencia es el Xiaomi Redmi Note 13 Pro+ 5G (23090RA98G), con compatibilidad razonable con otros teléfonos que expongan Camera2.

> **Estado de esta fase:** fundación del proyecto. La app solicita permiso y presenta una vista previa Camera2 en vivo, la cuadrícula de composición y la interfaz oscura de cámara. Los botones de captura, zoom, flash, HDR/noche, Live Photo, estilos y galería son marcadores de interfaz: todavía no envían solicitudes de captura ni guardan medios. No se anuncian como funciones ya implementadas.

## Tecnologías

- Kotlin 2.1.20, Jetpack Compose y Material 3.
- Camera2 para descubrimiento de cámaras y vista previa.
- Coroutines para operaciones de datos asíncronas.
- Android Gradle Plugin 8.10.1, Gradle Wrapper 8.11.1 y JDK 21.
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`.
- `applicationId`: `com.kevinho.iosck`.

## Requisitos del entorno

1. JDK 21 (`JAVA_HOME` configurado).
2. Android SDK con la plataforma Android 36 y herramientas de compilación; aceptar las licencias del SDK.
3. Conexión para descargar Gradle y dependencias la primera vez.

## Compilar, probar e instalar

En Linux/macOS:

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

En Windows:

```bat
gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

APK de depuración generado:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para instalar con un dispositivo conectado y `adb` habilitado:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

La compilación de depuración usa el sufijo de paquete `.debug`; una compilación release usa el `applicationId` especificado. La versión inicial no está firmada para distribución en Play Store. La infraestructura AndroidX para pruebas instrumentadas queda preparada; la compilación automática ejecuta las pruebas unitarias y Lint. No se ejecutan pruebas instrumentadas en Actions todavía: los emuladores Android 35/36 no completaron el arranque en esta sesión.

## Estructura

```text
app/src/main/java/com/kevinho/iosck/
├── camera/        # vista previa Camera2 y gestión del ciclo de vida
├── capabilities/ # lectura de metadatos Camera2
├── capture/       # contratos de captura (pendiente)
├── data/          # implementaciones de acceso a datos
├── domain/        # modelos y límites de dominio
├── gallery/       # modelo base de galería
├── permissions/   # permisos de cámara
├── processing/   # límite para el procesador fotográfico (pendiente)
├── settings/      # preferencias de cámara
└── ui/            # Compose, pantalla y tema
```

`Camera2PreviewController` selecciona la cámara posterior (o frontal al alternar), configura un `TextureView`, inicia una solicitud `TEMPLATE_PREVIEW` y libera sesión/dispositivo al pausar. No se presupone un nivel de hardware concreto: cada dispositivo y lente se descubre mediante Camera2. La compatibilidad real con el Redmi, HyperOS y su nivel de hardware debe verificarse en el teléfono físico.

## Interfaz

La pantalla implementa un visor inmersivo oscuro, barra superior de formato/controles, cuadrícula 3×3, selector visual de zoom, disparador, modos Photo/Video/Portrait y panel expandido con controles dispuestos según la referencia adjunta. Los recursos gráficos son originales; no se incluyen imágenes ni recursos de Apple. La interfaz conserva el idioma y jerarquía visual de la referencia, pero no pretende ser una reproducción de software de Apple.

## Automatización GitHub Actions

`.github/workflows/android-build.yml` ejecuta unit tests, Android Lint y `assembleDebug` con JDK 21; renombra una copia a `iOS-CK.apk`, verifica que el archivo no esté vacío y lo publica como artefacto `iOS-CK-APK` durante 14 días. Se ejecuta con push a `main`, pull requests y manualmente desde Actions. No crea Releases ni requiere secretos para compilar.

## Próximas fases sugeridas

1. Captura JPEG y persistencia mediante MediaStore con estados y errores explícitos.
2. Control Camera2 de flash, AF/AE, exposición y zoom basado en capacidades detectadas.
3. Grabación de vídeo, selección de tamaño/aspecto y galería.
4. RAW/DNG, HDR/nocturno y procesamiento computacional cuando existan implementaciones y pruebas por dispositivo.

No se deben exponer controles como operativos hasta que cada solicitud Camera2, manejo de errores y guardado se haya implementado y probado.

## GitHub

El usuario confirmó conservar el repositorio existente `kevinho-spec/iOS-CK-` en vez de crear `kevinho-spec/iOS-CK`, que no existía al comprobarlo. Mantener el trabajo en la rama de trabajo asignada por Arena; la rama predeterminada remota existente es `main`.
