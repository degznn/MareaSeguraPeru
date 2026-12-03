# Ficha Compose · Dirección A "Banderola"

Fuente: Figma `l4KVuKKAksTyDXjYhKAQ3v`, página "Rediseño · Direcciones y pantallas", frames A · Inicio (1013:5), A · Pesca (1013:67), A · Playa (1013:159).

## Colores
| Token | Hex | Uso |
|---|---|---|
| Papel | `#F4EFE6` | Fondo de pantallas (`background`, `surface`) |
| Tinta | `#0E1B2B` | Texto principal, barras de viento, botón primario, barra de navegación |
| Gris texto | `#5B6470` | Etiquetas, unidades, notas, mástil de la banderola |
| Gris nav inactivo | `#8C95A1` | Íconos y textos no seleccionados |
| Verde | `#2F8F4E` | Estado Tranquilo (`SeaIntensityLow`) |
| Ámbar | `#E0A100` | Estado Movido (`SeaIntensityModerate`), píldora activa de la nav, números de consejos |
| Rojo | `#C8372D` | Estado Bravo (`SeaIntensityHigh`), corazón de favorito |

Divisor: Tinta al 15 % de opacidad, 1.5 dp.

## Fuentes
- **Archivo** (añadir `res/font/archivo.ttf`): Black para cifras y veredictos, ExtraBold para subtítulos y datos secundarios.
- **Inter** (ya está en el proyecto): todo el texto de lectura.

| Estilo | Fuente | Tamaño / interlineado |
|---|---|---|
| Cifra principal | Archivo Black | 72 sp / 76 |
| Veredicto | Archivo Black | 36 sp / 38 |
| Palabra Olas/Viento (Playa) | Archivo Black | 30 sp |
| Valor por hora (Pesca) | Archivo Black | 22 sp |
| Dato secundario | Archivo ExtraBold | 22 sp |
| Subtítulo de sección | Archivo ExtraBold | 18 sp |
| Cuerpo / frase del veredicto | Inter Regular | 15 sp / 21 |
| Consejos | Inter Medium | 16 sp |
| Eyebrow (zona) | Inter SemiBold | 12 sp, espaciado 10 %, MAYÚSCULAS |
| Notas y etiquetas | Inter Regular | 12–13 sp |
| Nav | Inter Bold (activo) / Medium | 11 sp |

Usar siempre `sp`: se comprobó en Figma que con texto al 130 % ninguna cifra desborda. Para que no se corte nada, la fila de datos y la de estadísticas deben hacer salto de línea (`FlowRow`), y el contenido debe ir en un scroll con `padding` inferior igual a la altura de la nav más 24 dp.

## Espaciado
- Márgenes laterales de 24 dp, 52 dp arriba y 20 dp entre bloques.
- Botones en píldora: radio 28 dp, padding de 14 × 16 dp. El primario es Tinta sobre Papel; el secundario tiene contorno Tinta de 1.5 dp.
- No usar tarjetas: la jerarquía se marca con el tamaño de letra y los divisores.

## Componentes
1. **`Banderola(mood, showLabel = true)`**. Es un `Canvas` de 44 × 40 dp: un mástil gris de 3 dp con extremos redondeados y un banderín curvo hecho con `Path` (las curvas `quadraticBezierTo` del SVG en Figma). El color viene de `BeachGuide.Mood` o `FishingGuide.Verdict`, sin lógica nueva. Siempre va acompañada de texto: el título del veredicto, la palabra de la hora o su etiqueta (TRANQUILO / MOVIDO / BRAVO). Su `contentDescription` debe ser el estado en palabras. No se debe usar como bandera oficial.
2. **`VerdictHeader(mood, title, line)`**. Una fila con la Banderola sin etiqueta (el título ya dice el estado) y una columna con el título y la frase. Reemplaza el círculo con ícono de `SeaVerdictCard`.
3. **`BigStat(value, unit)`**: una cifra de 72 sp y la unidad debajo en 14 sp. **`SmallStat(value, label)`**: una cifra de 22 sp y la etiqueta en 13 sp.
4. **`WindBars(points)`**. Las columnas muestran el valor, una barra de 14 dp de ancho (8 dp por km/h, con extremos redondeados), la hora, la dirección y "ráf N". **Todas las barras van en Tinta.** No hay un umbral nuevo de color; el estado del mar lo comunica la banderola. Si más adelante se quiere color por barra, se usarán los umbrales existentes `MODERATE_WIND_SPEED = 15` y `HIGH_WIND_SPEED = 25`.
5. **`HourFlag(hour, mood)`**: la hora en 13 sp SemiBold, la Banderola a la mitad de su tamaño y la palabra del estado.
6. **`TipList`**: los consejos numerados 01–04 en Archivo Black ámbar, con el texto en Inter Medium 16.
7. **`BanderolaNavBar`**: fondo Tinta, padding inferior de 22 dp. La sección activa lleva una píldora ámbar (radio 14 dp, padding 14 × 4 dp) con el ícono en Tinta y la etiqueta en Papel Bold.

## Textos de precaución que se mantienen
- En las tres pantallas: "Referencial · revisa los avisos de DICAPI y DIHIDRONAV".
- En Playa, debajo del veredicto: "Indicador de la app, no reemplaza la bandera del salvavidas."
- En Pesca, debajo del gráfico: "Todas las horas están por debajo de 15 km/h, el umbral de viento moderado que ya usa la app." Esta frase debe generarse según los datos, o eliminarse si una hora supera los 15 km/h.

## Pendiente en Figma (límite de llamadas MCP alcanzado)
- En A · Pesca, la nota del gráfico se superpone con la fila 1.9 m / 13.3 s / 26 km/h. Hay que dejar la nota con altura automática y debajo del divisor, o dar espacio a la fila.
- Falta exportar la captura final de A · Playa.
