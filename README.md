# Empleados · CRUD con Firebase Realtime Database

Tarea 3.1 de Programación Móvil I (UTH). App Android en Java con un CRUD de empleados conectado a Firebase Realtime Database, con actualización en tiempo real.

Video Explicativo de Tarea 3.1: https://drive.google.com/file/d/1XMxA3fkH0MKCbAXojrZC6CjWeNtsVchm/view?usp=sharing

**Grupo 5:**
- Jennifer Mariela Márquez Chacón (202330010411)
- Michael Abad Díaz Castro (202310040165)
- Fernando Abad Díaz Castro (202410040257)
- José Fernando Orellana Reyes (202210010352)
- Romel Donaldo Barahona Márquez (202410010359)
- Carlos Roberto Cárdenas Martínez (202430010599)

Proyecto de Firebase: `empleados-grupo5`

## Trabajo en equipo

El repositorio arranca con la base del proyecto y cada integrante sube el código de su parte desde su cuenta, en su propia rama, con un Pull Request. Lo que le toca a cada uno y el paso a paso están en **[docs/GUIA_GRUPO.md](docs/GUIA_GRUPO.md)**.

## Qué hace

| Operación | Método de Firebase | En la app |
|---|---|---|
| Crear | `push()` + `setValue()` | Formulario con validación de campos obligatorios, correo, teléfono, salario y fecha |
| Leer | `addValueEventListener()` | Lista (RecyclerView) que se actualiza sola, también cuando se cambia un dato en la consola |
| Actualizar | `updateChildren()` | Al tocar un empleado se abre su ficha para editarla |
| Eliminar | `removeValue()` | Con diálogo de confirmación, desde la lista o desde la ficha |
| Buscar | filtro local | Por nombre, apellido o departamento |
| Conexión | `.info/connected` | Aviso rojo sin conexión y mensajes claros de éxito o error |

Campos de cada empleado: `id`, `nombre`, `apellido`, `puesto`, `departamento`, `correo`, `telefono`, `salario`, `fechaIngreso`. Nodo raíz: `empleados`.

## Cómo ejecutarlo

1. Crear un proyecto en la [consola de Firebase](https://console.firebase.google.com).
2. En la consola: **Compilación → Realtime Database → Crear base de datos** (modo bloqueado).
3. En la pestaña **Reglas**, pegar el contenido de [`database.rules.json`](database.rules.json) y publicar.
4. Registrar una app Android con el paquete `com.grupo5.empleados`, descargar `google-services.json` y copiarlo en la carpeta `app/` (no se sube al repositorio; ver `app/google-services.json.example`).
5. Abrir el proyecto en Android Studio y ejecutar.

## Tecnologías

- Android (Java 11), minSdk 26, Material Design 3
- Firebase BoM 35.2.0 + `firebase-database`
- Plugin `com.google.gms.google-services` 4.6.0
