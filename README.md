# MareaSegura Perú

Aplicación Android (Kotlin + Jetpack Compose) para consultar **condiciones marítimas referenciales** en puertos del litoral peruano: oleaje, viento, ráfagas, período de ola y mareas estimadas, con explicaciones en lenguaje sencillo generadas por IA.

> **Aviso:** toda la información es referencial. La app no determina si el mar es seguro ni reemplaza los avisos oficiales de la **Capitanía de Puerto (DICAPI)** ni las tablas de marea de **DIHIDRONAV**. Revísalos siempre antes de navegar o ingresar al mar.

## Funciones

| Pestaña | Qué muestra |
|---|---|
| **Inicio** | Búsqueda y selector de puerto (ordenados del más cercano al más lejano de Arequipa), avisos del puerto (Firestore), mapa interno de los 8 puertos, favorito, alerta personal, veredicto con banderola (Mar tranquilo / Mar picado / Mar bravo), la ola como cifra protagonista con período y viento al lado; compartir el pronóstico y ver el puerto en el mapa. |
| **Pesca** | Veredicto para salir (Buen día para salir / Sal con precaución / Mejor no zarpar), tabla deslizable por días cada 3 horas (viento, ráfaga, dirección, ola, período), columna «Ahora», mareas estimadas por día, enlace a la tabla oficial de DIHIDRONAV, «Mejores ventanas para salir» con IA, chat «Pregúntale al puerto» y botón para compartir. |
| **Playa** | Pensada para turistas: veredicto con banderola, olas y viento en una palabra (Pequeñas / Medianas / Grandes, Suave / Moderado / Fuerte), hasta cuatro consejos numerados, próximas horas con su banderola, explicación con IA y chat. |
| **Favoritos** | Puertos guardados (Room + Firestore), orden de norte a sur o A–Z, quitar deslizando, estado de la sincronización y puertos con alerta personal. |
| **Ajustes** | «Mi cuenta» (iniciar sesión, crear cuenta o cerrar sesión), unidades de viento (km/h, nudos) y ola (metros, pies), puerto y perfil al abrir la app, tema claro/oscuro/según el sistema (DataStore) y «Acerca de» con versión y fuentes. |

Además:

- **Modo sin conexión:** el último pronóstico de cada puerto se guarda en Room y se muestra con el aviso «Datos guardados de las HH:mm (sin conexión)».
- **Errores claros** según la causa (sin red, servidor, consulta) y **deslizar hacia abajo** para actualizar.
- **Respuestas de IA copiables:** la explicación, las ventanas de salida y las respuestas del chat tienen botón «Copiar».
- **Cuenta opcional:** al abrir la app por primera vez se ofrece iniciar sesión o crear una cuenta con correo y contraseña o con Google (Firebase Authentication + Credential Manager), con «Continuar sin cuenta». Con sesión, los favoritos, las alertas y el perfil (nombre, público y puerto habitual) se guardan en la cuenta y vuelven en otro teléfono; al ingresar, lo que ya había en el equipo se copia a la cuenta. Incluye «¿Olvidaste tu contraseña?».
- **Avisos por puerto:** colección `avisos` de Firestore con estados cargando / sin avisos / error con reintento, fecha y fuente. Los avisos de demostración se marcan «Aviso de prueba» y se cargan desde Ajustes → Demostración (solo en compilaciones de depuración, con sesión iniciada).
- **Mapa interno:** litoral peruano dibujado con Canvas (sin servicios de mapas ni claves) con los 8 puertos tocables y una lista accesible; tocar un puerto abre sus condiciones en Inicio. Es esquemático, no apto para navegación.
- **Gemini con mensajes por causa:** sin conexión, IA sin configurar (falta la clave), límite de uso o servidor; con datos sin conexión la tarjeta avisa antes de intentar. Los prompts prohíben frases como «playa segura» o «puedes ingresar», y una prueba revisa que la app tampoco las use.
- **Alertas personales:** umbral de ola y/o viento por puerto, guardado en Firestore; si las próximas 24 h lo superan, se muestra un aviso en Inicio y Pesca y una insignia en la pestaña.
- **Accesibilidad:** descripciones para TalkBack en la tabla, mareas, chips y botones; encabezados de sección; mensajes de estado anunciados; textos escalables y contraste WCAG AA verificado por pruebas.

## Diseño: identidad «Banderola»

La interfaz no usa el azul ni las olas típicos de una app del mar. Se basa en tinta sobre papel y en un elemento propio, la **banderola**: un banderín de color que muestra el estado **referencial** del mar que ya calcula la app.

| Estado | Color | Playa | Pesca |
|---|---|---|---|
| Bajo | Verde `#2F8F4E` | Mar tranquilo | Buen día para salir |
| Moderado | Ámbar `#E0A100` | Mar picado | Sal con precaución |
| Alto | Rojo `#C8372D` | Mar bravo | Mejor no zarpar |

- **Siempre va con texto**, nunca solo color, y no es una bandera oficial: en Playa se aclara que no reemplaza la bandera del salvavidas.
- **Paleta:** papel `#F4EFE6` de fondo y tinta `#0E1B2B` para texto, botón principal y barra inferior. El modo oscuro invierte la paleta (papel sobre tinta) con los mismos colores de estado.
- **Tipografía:** Plus Jakarta Sans para títulos y cifras e Inter para el texto, ambas fuentes variables incluidas en `res/font`. Todo en `sp` para respetar el tamaño de letra del teléfono.
- **Jerarquía sin tarjetas iguales:** veredicto grande, la ola en 72 sp y los detalles más pequeños, separados por divisores.
- **Cifras coherentes con el estado:** la altura de ola no se redondea hasta cruzar un umbral (1.96 m se muestra «1.96», no «2.0»).
- **Íconos propios:** la barra inferior usa íconos dibujados en código (`NavIcons`): de contorno cuando la sección no está activa y rellenos cuando sí, con un pequeño gesto al tocarlos (el banderín ondea, el bote se mece, la sombrilla se abre, el corazón late, las perillas se deslizan). Si el teléfono tiene las animaciones desactivadas, no se mueven.
- El diseño, sus tres direcciones exploradas y los componentes están en Figma; la ficha para implementarlo en Compose está en [`design/FICHA_COMPOSE_BANDEROLA.md`](design/FICHA_COMPOSE_BANDEROLA.md).

## Arquitectura

Arquitectura por capas con un único `MarineViewModel` compartido por las pestañas (estado en `StateFlow`, UI en Compose).

```
app/src/main/java/com/example/mareaseguraperu/
├── domain/            Modelos y reglas puras (sin Android)
│   ├── model/         MarineForecast, evaluador de condiciones, mareas (TideExtremes),
│   │                  prompts de IA, unidades, alertas, textos de accesibilidad…
│   └── repository/    Interfaces: MarineRepository, FavoriteZoneRepository,
│                      MarineExplanationRepository, SettingsRepository, PortAlertRepository…
├── data/
│   ├── remote/        Retrofit: Open-Meteo (marine + forecast) y Gemini
│   ├── local/         Room (favoritos + caché de pronósticos, migración 1→2), DataStore, InstallationId
│   ├── cloud/         Firebase: cuentas (Auth), perfil, favoritos y alertas en Firestore
│   └── repository/    Implementaciones (caché sin conexión, favoritos sincronizados, Gemini)
├── di/AppContainer    Contenedor simple de dependencias (una instancia por app)
└── ui/
    ├── navigation/    NavHost, barra inferior e íconos animados
    ├── marine/        Pantallas Inicio, Pesca, Playa, Favoritos, tarjetas y ViewModel
    ├── map/           Mapa interno de puertos (Canvas)
    ├── account/       Pantalla de cuenta (ingresar, crear cuenta, recuperar contraseña)
    ├── settings/      Pantalla de ajustes y sección «Mi cuenta»
    ├── common/        Banderola, íconos de la barra, encabezado con foto, semántica
    └── theme/         Paleta Banderola (claro y oscuro), tipografía y formas (Material 3)
```

- **Offline-first en favoritos:** Room es la fuente que observa la UI; cada cambio se copia a Firestore y, si la nube falla, el cambio local se conserva.
- **Dueño de los datos en la nube:** con sesión iniciada, `usuarios/{uid}`; sin cuenta, la instalación con su identificador anónimo (`InstallationId`). `CloudOwnerPath` elige la ruta y el ViewModel vuelve a sincronizar al entrar o salir de la cuenta.

## APIs y servicios

| Servicio | Uso |
|---|---|
| [Open-Meteo Marine](https://open-meteo.com/en/docs/marine-weather-api) `v1/marine` | `wave_height`, `wave_direction`, `wave_period`, `sea_level_height_msl` (4 días, hora de Lima). |
| [Open-Meteo Forecast](https://open-meteo.com/en/docs) `v1/forecast` | `wind_speed_10m`, `wind_direction_10m`, `wind_gusts_10m`. |
| Gemini API (`generateContent`) | Explicación del pronóstico, ventanas de salida y chat. Modelo por defecto: `gemini-3.5-flash-lite`. |
| Firebase Authentication | Cuentas con correo y contraseña o Google (selector de cuentas de Credential Manager), recuperación de contraseña. |
| Firebase Firestore | Perfil en `usuarios/{uid}` (`nombre`, `publico`, `puertoHabitual`) con `favoritos/{puerto}` y `alertas/{puerto}`; sin cuenta, las mismas subcolecciones en `instalaciones/{id}`. Avisos por puerto en `avisos/{id}` (`puerto`, `titulo`, `detalle`, `fuente`, `fecha`, `prueba`). Reglas en [`firestore.rules`](firestore.rules). |
| DIHIDRONAV | Enlace a la tabla oficial de mareas (la app no la descarga). |

## Configuración

1. **Clave de Gemini.** En `local.properties` (no se sube a git):
   ```properties
   GEMINI_API_KEY=tu_clave
   ```
   Se expone como `BuildConfig.GEMINI_API_KEY`. Sin clave, la app funciona y solo las funciones de IA muestran error.
2. **Firebase.** Descarga `google-services.json` de tu proyecto (paquete `com.example.mareaseguraperu`) y cópialo en `app/google-services.json` (está en `.gitignore`). En la consola, crea la base **Firestore (default)**, publica las reglas de [`firestore.rules`](firestore.rules) y, en **Authentication → Sign-in method**, activa «Correo electrónico/contraseña» y «Google»; para Google, agrega la huella SHA-1 de tu clave en la configuración de la app Android y vuelve a descargar `google-services.json`.
3. **JDK.** Usa el JBR de Android Studio. Si Gradle elige otro JDK sin `jlink`, compila con:
   ```powershell
   .\gradlew.bat "-Porg.gradle.java.installations.auto-detect=false" "-Porg.gradle.java.installations.paths=C:\Program Files\Android\Android Studio\jbr" :app:assembleDebug
   ```

## Compilar y probar

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:installDebug
```

- **Pruebas unitarias (JVM):** dominio, repositorios con servicios falsos y `MarineViewModel` con `kotlinx-coroutines-test`.
- **Pruebas instrumentadas:** DAOs de Room, migración 1→2 y ajustes en DataStore (`app/src/androidTest`).

Requisitos: Android 7.0 (API 24) o superior; `compileSdk`/`targetSdk` 37.

## Capturas

Tomadas en un Samsung Galaxy S25 Ultra (Android 16) con datos reales de Mollendo, tema claro.

| Inicio | Pesca: tabla por días | Pesca: ventanas con IA |
|---|---|---|
| ![Inicio](docs/capturas/inicio.jpg) | ![Tabla de Pesca](docs/capturas/pesca_tabla.jpg) | ![Mejores ventanas para salir](docs/capturas/pesca_ventanas.jpg) |

| Pregúntale al puerto | Playa | Ajustes |
|---|---|---|
| ![Chat del puerto](docs/capturas/pesca_chat.jpg) | ![Playa](docs/capturas/playa.jpg) | ![Ajustes](docs/capturas/ajustes.jpg) |

Más: [Pesca (inicio de la pestaña)](docs/capturas/pesca.jpg) · [Favoritos](docs/capturas/favoritos.jpg) · [Tu cuenta (iniciar sesión o crear cuenta)](docs/capturas/cuenta.jpg).

## Créditos

Proyecto del curso de Programación en Móviles. Datos: Open-Meteo. IA: Google Gemini. Nube: Firebase.

Fotografías de [Unsplash](https://unsplash.com) (licencia de Unsplash): Ivan Bandura (océano desde arriba), Alex Voulgaris (bote pesquero), Aarom Ore (playa desde el aire), Mauricio Artieda (torre de salvavidas) y Silas Baisch (ola al atardecer).
