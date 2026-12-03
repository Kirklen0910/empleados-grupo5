# Guía del Grupo 5 · Tarea 3.3: mapa de empleados con Google Maps

La Tarea 3.3 sigue en este mismo repositorio, encima de la 3.2. Carlos ya subió la **base de la 3.3** (Parte 1). Cada integrante sube **los archivos de su parte** desde **su propia cuenta**, en **su propia rama**, con un **Pull Request**.

> **Ojo con la ruta:** al subir, arrastra la carpeta **`app`** completa del ZIP (no `main` ni `java`). Así los archivos quedan en `app/src/main/...`. Si quedan en otra carpeta, la app no compila.

---

## ¿Qué le toca a cada uno?

| # | Integrante | Parte de la 3.3 | Archivos que sube | Rama |
|---|---|---|---|---|
| 1 | Carlos Roberto Cárdenas Martínez | **Base**: Maps SDK, plugin de secretos, permisos de ubicación, `latitud`/`longitud` en el modelo | Ya está en `main` | `main` |
| 2 | José Fernando Orellana Reyes | **Permisos y ubicación** (FusedLocationProviderClient) | `data/Ubicacion.java`, `ic_ubicacion.xml`, `ic_mi_ubicacion.xml` | `parte-jose-3.3` |
| 3 | Jennifer Mariela Márquez Chacón | **Mapa de empleados** (marcadores, ficha, distancia) | `MapaActivity.java`, `activity_mapa.xml`, `ic_mapa.xml`, `menu/menu_main.xml`, `MainActivity.java` | `parte-jennifer-3.3` |
| 4 | Michael Abad Díaz Castro | **Registro con ubicación** en el formulario | `EmpleadoFormActivity.java`, `activity_empleado_form.xml` | `parte-michael-3.3` |
| 5 | Fernando Abad Díaz Castro | **Elegir el lugar en el mapa** y etiqueta en la lista | `ElegirUbicacionActivity.java`, `activity_elegir_ubicacion.xml`, `adapter/EmpleadoAdapter.java` | `parte-fernando-3.3` |
| 6 | Romel Donaldo Barahona Márquez | **Reglas de latitud/longitud, pruebas y capturas** | `database.rules.json`, `pruebas-reglas/test.js`, `docs/capturas/3.3/` | `parte-romel-3.3` |

### Qué hace cada parte

- **Parte 1 · Base (Carlos):** `play-services-maps` y `play-services-location`; el plugin `secrets-gradle-plugin` lee `MAPS_API_KEY` de `local.properties` (que no se sube) y `local.defaults.properties` trae un valor de relleno; permisos `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION`; campos `latitud` y `longitud` en `Empleado.java`.
- **Parte 2 · Ubicación (José):** pide los permisos solo al tocar un botón y explica para qué; usa `FusedLocationProviderClient.getCurrentLocation()` una sola vez (cuida la batería); funciona con permiso negado, ubicación aproximada o GPS apagado.
- **Parte 3 · Mapa (Jennifer):** un marcador por empleado (título: nombre, descripción: puesto); al tocar la ventana del marcador se abre la ficha; botón para centrar en la ubicación actual y mostrar la distancia al empleado seleccionado.
- **Parte 4 · Registro con ubicación (Michael):** el formulario guarda `latitud` y `longitud` al crear o editar, con el botón «Mi ubicación» o eligiendo el punto en el mapa.
- **Parte 5 · Elegir en el mapa (Fernando):** pantalla para tocar el mapa y marcar el lugar de trabajo; la lista indica si el empleado tiene ubicación.
- **Parte 6 · Reglas (Romel):** valida latitud entre -90 y 90 y longitud entre -180 y 180; 32 pruebas con el emulador; capturas de la restricción de la clave y de la base con latitud y longitud.

> La app compila completa cuando estén unidas las partes 2, 3, 4 y 5.

## La clave de Google Maps (todos)

La clave **nunca** se sube a GitHub. Para probar la app, cada quien agrega en su archivo `local.properties` (en la raíz del proyecto) la línea:

```
MAPS_API_KEY=la_clave_que_pasa_Carlos
```

La clave está restringida al paquete `com.grupo5.empleados` y a la huella SHA-1 de la compu de Carlos; para usarla en otra compu hay que agregar su SHA-1 en Google Cloud.

## Paso a paso (desde el navegador)

1. Descomprime `Parte_N_TuNombre_3.3.zip`.
2. Entra a **https://github.com/Kirklen0910/empleados-grupo5** con tu cuenta.
3. **Add file → Upload files** y **arrastra la carpeta `app`** (o `docs` / `pruebas-reglas`, según tu ZIP).
4. En **Commit changes**: mensaje `feat: <tu parte> 3.3 (<tu nombre>)`, marca **Create a new branch** con tu rama y dale **Propose changes**.
5. **Create pull request** con `Closes #<número de tu issue>` en la descripción.
6. Avisa a Carlos para que lo una.
