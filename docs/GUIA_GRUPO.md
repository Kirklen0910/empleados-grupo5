# Guía del Grupo 5: cómo sube cada quien su parte

El repositorio arranca solo con la **base del proyecto** (Parte 1). Cada integrante sube **los archivos de código de su parte** desde **su propia cuenta de GitHub**, en **su propia rama**, y abre un **Pull Request**. Carlos revisa y une los Pull Requests. Así en el historial de GitHub queda registrado el aporte de cada uno.

> Cada quien recibe de Carlos un ZIP con sus archivos ya ubicados en la ruta correcta. No hace falta instalar nada: se sube desde la página de GitHub.

---

## ¿Qué le toca a cada uno?

| # | Integrante | Parte | Archivos que sube | Rama |
|---|---|---|---|---|
| 1 | Carlos Roberto Cárdenas Martínez | **Base del proyecto**: Gradle, Firebase, modelo y conexión | Ya está en `main` | `main` |
| 2 | José Fernando Orellana Reyes | **Crear**: pantalla del formulario | `app/src/main/res/layout/activity_empleado_form.xml`<br>`app/src/main/res/drawable/ic_calendar.xml` | `parte-jose` |
| 3 | Jennifer Mariela Márquez Chacón | **Leer**: lista en tiempo real | `app/src/main/java/com/grupo5/empleados/MainActivity.java`<br>`app/src/main/res/layout/activity_main.xml`<br>`app/src/main/res/drawable/ic_add.xml`<br>`app/src/main/res/drawable/ic_search.xml` | `parte-jennifer` |
| 4 | Michael Abad Díaz Castro | **Actualizar**: guardar, validar y editar | `app/src/main/java/com/grupo5/empleados/EmpleadoFormActivity.java` | `parte-michael` |
| 5 | Fernando Abad Díaz Castro | **Eliminar y búsqueda**: tarjetas, papelera y filtro | `app/src/main/java/com/grupo5/empleados/adapter/EmpleadoAdapter.java`<br>`app/src/main/res/layout/item_empleado.xml`<br>`app/src/main/res/drawable/bg_circulo.xml`<br>`app/src/main/res/drawable/ic_delete.xml` | `parte-fernando` |
| 6 | Romel Donaldo Barahona Márquez | **Reglas de seguridad** y capturas | `database.rules.json`<br>`docs/capturas/` (capturas de la app y de la consola) | `parte-romel` |

### Qué hace cada parte

- **Parte 1 · Base (Carlos):** proyecto Android, plugin de Google Services, Firebase BoM con `firebase-database`, `Empleado.java` (modelo con los 9 campos) y `FirebaseRepo.java` (referencia al nodo `empleados`, estado de conexión con `.info/connected` y mensajes de error).
- **Parte 2 · Crear (José):** el diseño del formulario con los campos obligatorios, la lista de departamentos y el selector de fecha.
- **Parte 3 · Leer (Jennifer):** la pantalla principal; `addValueEventListener()` mantiene la lista actualizada en tiempo real, el aviso de sin conexión y el diálogo de confirmación para eliminar con `removeValue()`.
- **Parte 4 · Actualizar (Michael):** la lógica del formulario: validaciones, `push()` + `setValue()` para crear, carga de la ficha y `updateChildren()` para actualizar.
- **Parte 5 · Eliminar y búsqueda (Fernando):** el adaptador del RecyclerView, el botón de papelera de cada tarjeta y el filtro por nombre o departamento.
- **Parte 6 · Reglas (Romel):** las reglas que se publican en la consola (`.read`, `.write`, `.validate`) y las capturas de la entrega.

> **Importante:** la app compila completa cuando estén unidas las partes 2, 3, 4 y 5, porque cada una usa a las otras. Hasta entonces es normal que Android Studio marque errores.

---

## Paso a paso (desde el navegador)

### 1. Descomprime tu ZIP
Carlos te pasa `Parte_N_TuNombre.zip`. Al descomprimirlo verás las carpetas con la misma ruta que tendrán en el repositorio (por ejemplo `app/src/main/...`).

### 2. Sube tus archivos en tu rama
1. Entra a **https://github.com/Kirklen0910/empleados-grupo5** con **tu** cuenta de GitHub.
2. Clic en **Add file → Upload files**.
3. **Arrastra las carpetas** del ZIP (por ejemplo la carpeta `app`) a la página. GitHub respeta las subcarpetas.
4. Abajo, en **Commit changes**:
   - Mensaje: `feat: <tu parte> (<tu nombre>)`. Ejemplo: `feat: lista en tiempo real (Jennifer Marquez)`.
   - Marca **Create a new branch for this commit and start a pull request** y escribe tu rama (por ejemplo `parte-jennifer`).
   - Si no eres colaborador, GitHub te avisa que creará una **copia (fork)** en tu cuenta: acepta, es normal.
5. Clic en **Propose changes**.

### 3. Abre el Pull Request
1. Título: `Parte N: <tu parte> - <tu nombre>`.
2. Descripción: 2 líneas de lo que hace tu parte y, en otra línea, `Closes #<número de tu issue>`.
3. Clic en **Create pull request**.

### 4. Carlos revisa y une todo
Carlos entra a **Pull requests**, revisa cada uno y da **Merge pull request → Confirm merge**.

---

## Si prefieres hacerlo desde Android Studio o la terminal

```bash
git clone https://github.com/Kirklen0910/empleados-grupo5.git
cd empleados-grupo5
git checkout -b parte-jennifer
# copia aquí las carpetas de tu ZIP
git add .
git commit -m "feat: lista en tiempo real (Jennifer Marquez)"
git push -u origin parte-jennifer
```
Luego en GitHub aparece el botón **Compare & pull request**.

## Reglas del grupo
- **No subas** `app/google-services.json` ni contraseñas.
- Sube **solo** los archivos de tu parte, sin cambiar los de los demás.
- Si ves un error en otra parte, coméntalo en su Pull Request.
