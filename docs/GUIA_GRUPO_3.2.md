# Guía del Grupo 5 · Tarea 3.2: cómo sube cada quien su parte

La Tarea 3.2 sigue en este mismo repositorio, encima de la Tarea 3.1. Carlos ya subió la **base de la 3.2** (Parte 1). Cada integrante sube **los archivos de código de su parte** desde **su propia cuenta de GitHub**, en **su propia rama**, y abre un **Pull Request**. Carlos revisa y une los Pull Requests.

> Cada quien recibe de Carlos un ZIP con sus archivos ya ubicados en la ruta correcta. Algunos archivos ya existen de la 3.1: al subirlos, GitHub los **reemplaza** con la versión nueva, y eso es lo correcto.

---

## ¿Qué le toca a cada uno?

| # | Integrante | Parte de la 3.2 | Archivos que sube | Rama |
|---|---|---|---|---|
| 1 | Carlos Roberto Cárdenas Martínez | **Base**: Gradle con Auth, Messaging y Crashlytics; manifiesto; modelo con `uid` | Ya está en `main` | `main` |
| 2 | José Fernando Orellana Reyes | **Inicio de sesión y registro** | `LoginActivity.java`, `RegistroActivity.java`, `data/AuthErrores.java`, `activity_login.xml`, `activity_registro.xml`, `ic_correo.xml`, `ic_candado.xml` | `parte-jose-3.2` |
| 3 | Jennifer Mariela Márquez Chacón | **Lista con sesión y menú** (cerrar sesión, pruebas de Crashlytics, permiso de notificaciones) | `MainActivity.java`, `activity_main.xml`, `menu/menu_main.xml` | `parte-jennifer-3.2` |
| 4 | Michael Abad Díaz Castro | **Dueño en el formulario y Crashlytics** | `EmpleadoFormActivity.java`, `data/Monitoreo.java` | `parte-michael-3.2` |
| 5 | Fernando Abad Díaz Castro | **Etiqueta de dueño y Cloud Messaging** | `adapter/EmpleadoAdapter.java`, `item_empleado.xml`, `bg_etiqueta.xml`, `EmpleadosMessagingService.java`, `data/Notificaciones.java`, `ic_notificacion.xml` | `parte-fernando-3.2` |
| 6 | Romel Donaldo Barahona Márquez | **Reglas de seguridad, pruebas y capturas** | `database.rules.json`, carpeta `pruebas-reglas/`, carpeta `docs/capturas/3.2/` | `parte-romel-3.2` |

### Qué hace cada parte

- **Parte 1 · Base (Carlos):** agrega `firebase-auth`, `firebase-messaging`, `firebase-crashlytics` y el plugin de Crashlytics; el manifiesto con la pantalla de inicio, el servicio de notificaciones y el permiso `POST_NOTIFICATIONS`; el campo `uid` en `Empleado.java`; y el mensaje de permiso denegado en `FirebaseRepo.java`.
- **Parte 2 · Inicio de sesión (José):** pantallas de inicio y registro con correo y contraseña (`signInWithEmailAndPassword`, `createUserWithEmailAndPassword`) y mensajes de error claros.
- **Parte 3 · Lista con sesión (Jennifer):** la lista solo abre con sesión; menú con cerrar sesión (`signOut`), registrar error no fatal y provocar fallo de prueba; pide el permiso de notificaciones y guarda el token.
- **Parte 4 · Dueño y Crashlytics (Michael):** el formulario guarda el `uid` de quien crea el empleado y lo conserva al editar; muestra «Acceso denegado» si Firebase rechaza; `Monitoreo.java` envía `uid`, logs y errores a Crashlytics.
- **Parte 5 · Etiqueta y notificaciones (Fernando):** cada tarjeta muestra «Registrado por ti» o «Registrado por otro usuario»; `EmpleadosMessagingService` recibe y muestra la notificación; `Notificaciones.java` guarda el token en `usuarios/{uid}`.
- **Parte 6 · Reglas (Romel):** reglas con `auth != null`, regla de dueño y validaciones; 25 pruebas con el emulador; capturas del Rules Playground, la notificación y Crashlytics.

> **Importante:** la app compila completa cuando estén unidas las partes 2, 3, 4 y 5, porque cada una usa a las otras.

---

## Paso a paso (desde el navegador)

1. Descomprime `Parte_N_TuNombre_3.2.zip`. Verás carpetas con la misma ruta que en el repositorio (por ejemplo `app`).
2. Entra a **https://github.com/Kirklen0910/empleados-grupo5** con **tu** cuenta.
3. **Add file → Upload files** y **arrastra las carpetas** del ZIP. GitHub respeta las subcarpetas y reemplaza los archivos que ya existían.
4. En **Commit changes**:
   - Mensaje: `feat: <tu parte> 3.2 (<tu nombre>)`.
   - Marca **Create a new branch for this commit and start a pull request** con tu rama (por ejemplo `parte-jennifer-3.2`).
5. **Propose changes** → **Create pull request**. En la descripción escribe `Closes #<número de tu issue>`.
6. Avisa a Carlos para que lo una.

## Reglas del grupo
- **No subas** `app/google-services.json` ni contraseñas.
- Sube **solo** los archivos de tu parte.
- Si ves un error en otra parte, coméntalo en su Pull Request.
