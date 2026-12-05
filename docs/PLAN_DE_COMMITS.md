# Plan de commits (subir el proyecto por etapas)

Haz cada commit desde **tu** cuenta de GitHub, en este orden. Después de cada etapa,
abre el proyecto en Android Studio y comprueba que compile antes de hacer commit.

| # | Archivos que agregas | Mensaje de commit |
|---|---|---|
| 1 | `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/`, `gradlew*`, `app/build.gradle.kts`, `AndroidManifest.xml`, `res/`, `.gitignore`, `MainActivity.kt` (con un `Text("Hola")` temporal), `ui/theme/Theme.kt` | `Configuración inicial del proyecto con Jetpack Compose` |
| 2 | `model/Empleado.kt`, `data/DatosEjemplo.kt` | `Modelo Empleado y datos de ejemplo` |
| 3 | `domain/ValidadorEmpleado.kt`, `app/src/test/...` | `Validaciones del formulario y pruebas unitarias` |
| 4 | `viewmodel/EmpleadoViewModel.kt` | `ViewModel con lista en memoria y operaciones CRUD` |
| 5 | `ui/components/Componentes.kt`, `ui/screens/ListaEmpleadosScreen.kt` | `Pantalla de lista con búsqueda y filtro por departamento` |
| 6 | `ui/screens/FormularioEmpleadoScreen.kt` | `Pantalla de registro y edición con validaciones` |
| 7 | `ui/screens/DetalleEmpleadoScreen.kt` | `Pantalla de detalle del empleado` |
| 8 | `navigation/Rutas.kt`, `navigation/AppNavHost.kt`, `MainActivity.kt` final | `Navegación entre pantallas con NavHost` |
| 9 | `README.md` | `README con descripción, validaciones e instrucciones` |
| 10 | README con el enlace del video | `Agrega enlace del video demostrativo` |

Comandos para cada etapa:

```bash
git add <archivos>
git commit -m "<mensaje>"
git push
```

Primera vez:

```bash
git init
git branch -M main
git remote add origin https://github.com/TU_USUARIO/AppEmpleados.git
```
