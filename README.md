# Empleados · Firebase (Grupo 5)

App Android en Java con un CRUD de empleados conectado a Firebase Realtime Database.

- **Tarea 3.1:** CRUD de empleados con actualización en tiempo real. Video explicativo: https://drive.google.com/file/d/1XMxA3fkH0MKCbAXojrZC6CjWeNtsVchm/view?usp=sharing
- **Tarea 3.2:** Video explicativo tarea 3.2 https://drive.google.com/file/d/1jjTOR6dvmSLn-j5JCrHgjDd-gomliYu1/view?usp=sharing
- **Tarea 3.2:** Video explicativo tarea 3.3 https://uthhn-my.sharepoint.com/:v:/g/personal/crcardenas_uth_hn/IQAc8qJPaCOfQKKZ5I1J1gagAc_jevinqlYqZXO4vXnfKGE?nav=eyJyZWZlcnJhbEluZm8iOnsicmVmZXJyYWxBcHAiOiJPbmVEcml2ZUZvckJ1c2luZXNzIiwicmVmZXJyYWxBcHBQbGF0Zm9ybSI6IldlYiIsInJlZmVycmFsTW9kZSI6InZpZXciLCJyZWZlcnJhbFZpZXciOiJNeUZpbGVzTGlua0NvcHkifX0&e=eIa7tn
- **Tarea 3.2:** la misma app convertida en una app segura con Firebase Authentication, reglas de seguridad, Cloud Messaging y Crashlytics.
- **Tarea 3.3:** Google Maps y ubicación: cada empleado guarda la latitud y longitud de su lugar de trabajo y se muestra en un mapa.

**Grupo 5:**
- Jennifer Mariela Márquez Chacón (202330010411)
- Michael Abad Díaz Castro (202310040165)
- Fernando Abad Díaz Castro (202410040257)
- José Fernando Orellana Reyes (202210010352)
- Romel Donaldo Barahona Márquez (202410010359)
- Carlos Roberto Cárdenas Martínez (202430010599)

Proyecto de Firebase: `empleados-grupo5`

## Trabajo en equipo

Cada integrante sube el código de su parte desde su cuenta, en su propia rama, con un Pull Request.

- Tarea 3.1: [docs/GUIA_GRUPO.md](docs/GUIA_GRUPO.md)
- Tarea 3.2: [docs/GUIA_GRUPO_3.2.md](docs/GUIA_GRUPO_3.2.md)
- Tarea 3.3: [docs/GUIA_GRUPO_3.3.md](docs/GUIA_GRUPO_3.3.md)

## Tarea 3.3 · Mapa y ubicación

| Requerimiento | Implementación |
|---|---|
| Clave de Maps | `secrets-gradle-plugin` lee `MAPS_API_KEY` de `local.properties`, que no se sube a GitHub. La clave está restringida al paquete y a la huella SHA-1. |
| Permisos | `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION` se piden al tocar un botón, con una explicación. La app sigue funcionando con permiso negado, ubicación aproximada o GPS apagado. |
| Ubicación | `FusedLocationProviderClient.getCurrentLocation()` una sola vez por toque, sin rastreo en segundo plano. |
| Registro | Al crear o editar un empleado se guardan `latitud` y `longitud` (con «Mi ubicación» o eligiendo el punto en el mapa). Las reglas validan -90 ≤ latitud ≤ 90 y -180 ≤ longitud ≤ 180. |
| Mapa | Un marcador por empleado (título: nombre, descripción: puesto); la ventana del marcador abre la ficha; botón para centrar en la ubicación actual y ver la distancia al empleado seleccionado. |

Para ejecutar, agrega en `local.properties` la línea `MAPS_API_KEY=tu_clave`.

## Tarea 3.2 · Qué se agregó

| Requerimiento | Implementación |
|---|---|
| Authentication | Correo y contraseña. `LoginActivity` (inicio), `RegistroActivity` (registro) y cierre de sesión en el menú. Sin sesión no se entra al CRUD. |
| Dueño del registro | Cada empleado guarda el `uid` de quien lo creó. La lista indica «Registrado por ti» o «Registrado por otro usuario». |
| Reglas | [`database.rules.json`](database.rules.json): nada abierto en la raíz, leer solo con `auth != null`, modificar o eliminar solo el dueño y validación de nombre, correo y salario. |
| Cloud Messaging | El token del dispositivo se guarda en `usuarios/{uid}`. `EmpleadosMessagingService` muestra la notificación; en Android 13+ se pide `POST_NOTIFICATIONS`. |
| Crashlytics | Se registra el `uid` (nunca el correo), logs y errores no fatales con `recordException()`. El menú permite provocar un fallo de prueba. |

La carpeta `pruebas-reglas` prueba las reglas con el emulador de Firebase (25 casos permitidos y denegados).

## Tarea 3.1 · CRUD

| Operación | Método de Firebase | En la app |
|---|---|---|
| Crear | `push()` + `setValue()` | Formulario con validación de campos obligatorios, correo, teléfono, salario y fecha |
| Leer | `addValueEventListener()` | Lista (RecyclerView) que se actualiza sola, también cuando se cambia un dato en la consola |
| Actualizar | `updateChildren()` | Al tocar un empleado se abre su ficha para editarla |
| Eliminar | `removeValue()` | Con diálogo de confirmación, desde la lista o desde la ficha |
| Buscar | filtro local | Por nombre, apellido o departamento |
| Conexión | `.info/connected` | Aviso rojo sin conexión y mensajes claros de éxito o error |

Campos de cada empleado: `id`, `uid`, `nombre`, `apellido`, `puesto`, `departamento`, `correo`, `telefono`, `salario`, `fechaIngreso`. Nodos: `empleados` y `usuarios`.

## Cómo ejecutarlo

1. En la [consola de Firebase](https://console.firebase.google.com): **Authentication → Método de acceso → Correo electrónico/contraseña → Habilitar**.
2. **Realtime Database → Crear base de datos** (modo bloqueado) y, en **Reglas**, pegar el contenido de [`database.rules.json`](database.rules.json) y publicar.
3. Registrar una app Android con el paquete `com.grupo5.empleados`, descargar `google-services.json` y copiarlo en `app/` (no se sube al repositorio; ver `app/google-services.json.example`).
4. Abrir el proyecto en Android Studio y ejecutar.

## Tecnologías

- Android (Java 11), minSdk 26, Material Design 3
- Firebase BoM 35.2.0: `firebase-database`, `firebase-auth`, `firebase-messaging`, `firebase-crashlytics`
- Google Play services: `play-services-maps` 20.1.0 y `play-services-location` 21.4.0
- Plugins `com.google.gms.google-services` 4.6.0, `com.google.firebase.crashlytics` 3.0.8 y `secrets-gradle-plugin` 2.0.1
