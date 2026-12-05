# App de Empleados · Paisajes Vivos

Aplicación Android para gestionar al personal de una pequeña organización de turismo comunitario en Calacalí (Chocó Andino), vinculada al proyecto integrador **Paisajes Vivos**. Permite registrar, buscar, editar y eliminar empleados. Los datos se guardan en memoria.

**Asignatura:** Desarrollo de Aplicaciones Móviles · M1 · S6
**Docente:** Ing. Juan Pabón
**Autor:** Héctor Gavin Bueno (trabajo individual autorizado por el docente)
**Universidad Tecnológica Indoamérica** · 2026

## Funcionalidades

| Pantalla | Qué hace |
|---|---|
| Lista de empleados | `LazyColumn` con tarjetas, búsqueda por nombre, departamento o cédula, filtro por departamento con chips, resumen de la nómina mensual, editar y eliminar con confirmación y opción **Deshacer** |
| Registro / Edición | Formulario con los 9 campos, validaciones en tiempo real después del primer intento, selector de departamento y calendario (`DatePicker`) para la fecha de ingreso |
| Detalle | Todos los datos del empleado, antigüedad calculada y botones para editar o eliminar |

### Validaciones

| Campo | Regla |
|---|---|
| Nombres / Apellidos | Obligatorios, solo letras (con tildes y ñ), mínimo 2 caracteres |
| Cédula | Obligatoria, 10 dígitos, **dígito verificador ecuatoriano (módulo 10)** y no repetida |
| Cargo / Departamento | Obligatorios |
| Correo | Formato `usuario@dominio.ext` |
| Teléfono | Empieza con 0; 10 dígitos (celular) o 9 (fijo) |
| Salario | Numérico y mayor a 0 (acepta coma o punto decimal) |
| Fecha de ingreso | Obligatoria y no puede ser futura |

## Tecnologías

- Kotlin 2.0.21 · Jetpack Compose (BOM 2024.12.01) · Material 3
- Navigation Compose 2.8.5 (paso del `empleadoId` entre pantallas)
- `ViewModel` + `mutableStateListOf` / `mutableStateOf` para el estado
- JUnit 4 para las pruebas del validador
- minSdk 26 · targetSdk 35

## Estructura

```
app/src/main/java/ec/edu/indoamerica/appempleados/
├── MainActivity.kt
├── model/Empleado.kt              # data class Empleado + departamentos
├── data/DatosEjemplo.kt           # 6 empleados de prueba
├── domain/ValidadorEmpleado.kt    # reglas de validación (sin Android)
├── viewmodel/EmpleadoViewModel.kt # lista en memoria, búsqueda, CRUD
├── navigation/                    # Rutas.kt y AppNavHost.kt
└── ui/
    ├── screens/                   # Lista, Formulario y Detalle
    ├── components/                # avatar con iniciales y formatos
    └── theme/                     # colores Material 3
app/src/test/.../ValidadorEmpleadoTest.kt
```

## Cómo ejecutar

1. Clonar el repositorio y abrirlo en Android Studio (Ladybug o superior).
2. Esperar la sincronización de Gradle.
3. Elegir un emulador (API 26 o superior) y pulsar **Run ▶**.
4. Para las pruebas: clic derecho en `ValidadorEmpleadoTest` → **Run**, o `./gradlew test`.

## Casos de prueba sugeridos

| Caso | Entrada | Resultado esperado |
|---|---|---|
| Correcto | Datos completos y válidos | Se guarda y aparece en la lista |
| Cédula corta | `17290830` | "La cédula debe tener 10 dígitos" |
| Cédula inválida | `1729083013` | "Cédula no válida (dígito verificador incorrecto)" |
| Cédula repetida | `1722601810` | "Ya existe un empleado con esta cédula" |
| Correo | `luis.quishpe.com` | "Correo no válido" |
| Salario | `-5` / `abc` | "mayor a 0" / "numérico" |
| Vacío | Guardar sin datos | Todos los campos en rojo |

## Video demostrativo

[Ver video en YouTube](https://youtu.be/MRnfo8oVyb8)
