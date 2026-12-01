# ANALISIS.md — Parte 6: Experimentos y pruebas de robustez

> **Instrucciones (borra este bloque al entregar):**
> - Reemplaza cada `[OBSERVED: ...]` con lo que **realmente** viste (texto en pantalla, líneas de Logcat copiadas tal cual, tiempos medidos).
> - Reemplaza cada `[SCREENSHOT: ...]` por la imagen guardada en `screenshots/` con la sintaxis `![descripción](screenshots/archivo.png)`.
> - En **(a)** escribe con tus palabras qué esperabas *antes* de probar.
> - Si algo no salió como esperabas, eso **también es un hallazgo**: documéntalo en (b) y (c). No ajustes los datos para que "cuadren".

**Entorno de prueba:** [OBSERVED: emulador/dispositivo, versión de Android, tipo de red (Wi-Fi/EDGE/...), API usada: swapi.dev o espejo]

---

## E1 — Sin internet desde el inicio

**Cómo lo provoqué:** activé el modo avión **antes** de abrir la app y entré a Personajes; luego desactivé el modo avión y pulsé "Reintentar".

**(a) Qué esperaba:** [Escribe tu expectativa con tus palabras]

**(b) Qué pasó:**
- Mensaje en pantalla: [OBSERVED: texto exacto del ErrorView]
- Logcat (`tag:Holocron`): [OBSERVED: línea "Fallo de red: ..." con el nombre de la excepción]
- Tras reactivar la red y pulsar "Reintentar": [OBSERVED: ¿cargó la lista? líneas GET de Logcat]

[SCREENSHOT: e1_error_sin_conexion.png]
[SCREENSHOT: e1_reintentar_ok.png]

**(c) ¿Bug? ¿Cómo lo corregí?:** [OBSERVED: "Sin bug" o descripción del bug + archivo/función que cambiaste]

---

## E2 — Se cae la red al paginar

**Cómo lo provoqué:** cargué la lista, activé el modo avión y pulsé "Cargar más"; luego reactivé la red y pulsé "Reintentar" del pie.

**(a) Qué esperaba:** [Escribe tu expectativa]

**(b) Qué pasó:**
- ¿La lista ya cargada se conservó?: [OBSERVED: sí/no, cuántas filas seguían visibles]
- Mensaje de `errorPaginacion`: [OBSERVED: texto exacto]
- Logcat: [OBSERVED: qué página se pidió al fallar y qué página se pidió al reintentar]
- ¿Hubo personajes duplicados tras reintentar?: [OBSERVED]

[SCREENSHOT: e2_error_paginacion.png]

**(c) ¿Bug? ¿Cómo lo corregí?:** [OBSERVED]

---

## E3 — Búsqueda sin resultados

**Cómo lo provoqué:** busqué `xyz`.

**(a) Qué esperaba:** [Escribe tu expectativa]

**(b) Qué pasó:**
- Pantalla: [OBSERVED: texto exacto del EmptyView; ¿la barra de búsqueda seguía visible?]
- Logcat: [OBSERVED: línea GET people/?search=xyz&page=1]

[SCREENSHOT: e3_vacio_xyz.png]

**(c) ¿Bug? ¿Cómo lo corregí?:** [OBSERVED]

---

## E4 — Recurso inexistente (`detalle/17`)

**Cómo lo provoqué:** botón **temporal** "[E4] Abrir detalle/17" en Home (ya retirado del código entregado).

**(a) Qué esperaba:** [Escribe tu expectativa]

**(b) Qué pasó:**
- Pantalla: [OBSERVED: texto exacto del ErrorView]
- Logcat: [OBSERVED: línea "Fallo de red: ..." y el código HTTP que aparece en el stacktrace]

[SCREENSHOT: e4_detalle_17.png]

**(c) ¿Bug? ¿Cómo lo corregí?:** [OBSERVED]

**Retirado:** [OBSERVED: confirma que eliminaste el botón y onPruebaE4 (hash del commit si usas Git)]

---

## E5 — Rotación durante la carga

**Cómo lo provoqué:** abrí el detalle de [OBSERVED: personaje] y roté el teléfono mientras se veía el spinner. (Para ver el spinner con calma: Extended Controls → Cellular → Network type: EDGE.)

**(a) Qué esperaba:** [Escribe tu expectativa]

**(b) Qué pasó:**
- ¿Se perdió el estado?: [OBSERVED]
- Logcat completo de esa apertura (copia las líneas): 
  ```
  [OBSERVED: pega aquí las líneas de tag:Holocron, p. ej. GET people/N/, "cargar(N) ignorado: ...", "Detalle N en ... ms"]
  ```
- ¿Cuántas veces aparece `Detalle N en ... ms`?: [OBSERVED]

[SCREENSHOT: e5_logcat_rotacion.png]

**(c) ¿Bug? ¿Cómo lo corregí?:** [OBSERVED]

---

## E6 — Secuencial vs. paralelo

**Cómo lo medí:** función **temporal** `obtenerDetalleSecuencial(id)` en `StarWarsRepository` (ya retirada) y bandera `E6_SECUENCIAL` en `DetalleViewModel`. Abrí el detalle de **Luke Skywalker (id 1)** 3 veces con cada versión y anoté el valor de las líneas `Detalle SECUENCIAL 1 en ... ms` / `Detalle 1 en ... ms`.

Procedimiento exacto que seguí: [OBSERVED: p. ej. "abrí la app, entré a Personajes (calienta la conexión), abrí Luke, Volver, x3"; orden en que corrí los modos]

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | [OBSERVED] | [OBSERVED] |
| 2 | [OBSERVED] | [OBSERVED] |
| 3 | [OBSERVED] | [OBSERVED] |
| **Promedio** | [OBSERVED: calculado de las 3 filas] | [OBSERVED: calculado de las 3 filas] |

[SCREENSHOT: e6_logcat_secuencial.png]
[SCREENSHOT: e6_logcat_paralelo.png]

**Comparación con mi estimación del Tema 5:**
- Mi estimación: secuencial ≈ [tu cálculo del Tema 5] ms; paralelo ≈ [tu cálculo del Tema 5] ms.
- Medido: [OBSERVED: promedios]
- ¿Se acercó? ¿Por qué podría no coincidir? [Tu explicación con tus palabras: handshake TLS de la primera llamada, límite de 5 peticiones simultáneas por host de OkHttp, variación de latencia; relaciona cada causa con lo que viste en TUS números]

**Retirado:** [OBSERVED: confirma que eliminaste obtenerDetalleSecuencial y E6_SECUENCIAL]

---

## Bonus (Parte 7 — Opción D: `SavedStateHandle`)

**Qué cambié:** [Describe con tus palabras: qué se quitó de `DetalleScreen`, qué recibe ahora `DetalleViewModel`, qué hace `createSavedStateHandle()` en la `Factory`, de dónde sale la clave `"id"`]

**Antes (versión con `LaunchedEffect`, medida en E5):**
```
[OBSERVED: pega las líneas de tag:Holocron al rotar con la versión LaunchedEffect — referencia a E5]
```

**Después (versión con `SavedStateHandle`), mismo procedimiento que E5 (red EDGE, rotar con el spinner):**
```
[OBSERVED: pega las líneas de tag:Holocron; cuenta cuántas veces aparece "DetalleViewModel creado para id=..." y "Detalle N en ... ms"]
```

[SCREENSHOT: bonus_logcat_savedstatehandle.png]

**¿Por qué esta solución elimina el problema por diseño y no por una guarda?**
[Explícalo con tus palabras. Pistas para estructurarlo: ¿cuántas veces corre `init` y cuándo? ¿qué se re-ejecutaba al rotar en la versión anterior y existe todavía? ¿qué tenía que "recordar" el ViewModel antes (`idActual`) y por qué ya no hace falta?]

**Prueba extra (opcional):** [OBSERVED: ¿qué pasa al abrir dos personajes distintos seguidos? ¿y con "No mantener actividades" activado en Opciones de desarrollador?]
