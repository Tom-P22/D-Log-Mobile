# D-Log-Mobile · Diseña Madera

Aplicación Android para explorar un catálogo de ejemplo de soluciones constructivas
en madera. Proyecto académico DSY1105, basado en el contexto Diseña Madera – CIM UC.

## Equipo

- Tomás Peña
- Marcelo Salas
- Fernando Villalobos
- Número de grupo: 2
## Funciones

- Inicio de sesión local con errores por campo y cuenta de demostración.
- Sesión y favoritos guardados con DataStore Preferences.
- Seis soluciones con búsqueda por nombre o descripción y filtro por categoría.
- Ficha de detalle con imagen de referencia y recurso técnico de ejemplo.
- Pronóstico de tres días por ciudad en la ficha, con datos de Open-Meteo.
- Listado de favoritos, mensaje de lista vacía y acceso al detalle.
- Consulta con nombre, correo, categoría y descripción de al menos diez caracteres.
- Imagen opcional seleccionada desde galería o capturada con la cámara del dispositivo.
- Resumen que conserva los datos al volver a editar.
- Animación de favoritos y mensajes; indicadores durante lectura o escritura.
- Scroll, ajuste al teclado y distribución según Window Size Classes.

## Ejecutar

1. Abrir la carpeta del repositorio en Android Studio.
2. Sincronizar Gradle. Se necesita internet para descargar las dependencias.
3. Seleccionar un emulador o teléfono Android API 24 o superior.
4. Ejecutar el módulo app.

Cuenta de prueba:

```text
Correo: demo@disenamadera.cl
Contraseña: Demo1234
```

## Tecnología y estructura

Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Navigation Compose,
DataStore Preferences, Retrofit con Gson y contratos de cámara/galería.
Un solo módulo app.

```text
com.duoc.d_log_mobile/
  MainActivity.kt
  model/          Datos y estados
  remote/         ApiService, RetrofitInstance y respuesta de Open-Meteo
  repository/     Catálogo local, preferencias y pronóstico
  viewmodel/      Validaciones y acciones
  navigation/     Rutas y conexión de pantallas
  ui/screens/     Pantallas
  ui/components/  Contenedor e imagen de consulta
  ui/utils/       Tamaño de ventana y URI temporal
  ui/theme/       Colores y tipografía
```

Las pantallas muestran datos y llaman funciones. Los ViewModels cambian el estado,
y los repositorios entregan las fichas, guardan preferencias o consultan la API.
La única interfaz propia es el ApiService que Retrofit implementa. No hay inyección
de dependencias: cada repositorio y ViewModel recibe su dependencia por constructor
con un valor por defecto, lo que permite reemplazarla en las pruebas.

Se conserva la configuración base: AGP 9.4.1, Gradle 9.6.0, Java 25 para el daemon,
Compose BOM 2026.02.01 y SDK de compilación/destino 37.

## Dónde se aplica cada función

| Funcionalidad | Archivos principales |
| --- | --- |
| Login y sesión | LoginScreen, LoginUiState, LoginViewModel y PreferenciasRepository |
| Catálogo y favoritos | HomeScreen, DetalleScreen, FavoritosScreen, SolucionViewModel y PreferenciasRepository |
| Consulta y resumen | ConsultaScreen, ResumenScreen, ConsultaUiState y ConsultaViewModel |
| Cámara y galería | ConsultaScreen, ImagenUtils, ImagenConsulta, FileProvider y file_paths.xml |
| Pronóstico (API externa) | PronosticoDialog, PronosticoViewModel, PronosticoRepository, OpenMeteoApiService y RetrofitInstance |
| Animaciones y carga | LoginScreen, ConsultaScreen, DetalleScreen y sus estados de ViewModel |
| Adaptación y teclado | WindowSizeUtils, PantallaBase, HomeScreen, LoginScreen y MainActivity |

Consultar [funciones de cada archivo](docs/GUIA_DE_ARCHIVOS.md) y
[recorridos entre pantallas y capas](docs/ESTRUCTURA_MVVM.md).

## API externa

Abre una ficha del catálogo y selecciona **Ver pronóstico para mi obra**.
Puedes cambiar de ciudad para consultar la máxima, la probabilidad de
precipitación y el viento de los próximos tres días. La consulta usa HTTPS
y requiere conexión a internet. Si falla, el diálogo permite reintentar o
volver a la ficha. [Datos de Open-Meteo](https://open-meteo.com/).

La consulta se realiza con Retrofit:

```text
PronosticoDialog → PronosticoViewModel → PronosticoRepository → OpenMeteoApiService → Open-Meteo
```

| Archivo | Responsabilidad |
| --- | --- |
| remote/OpenMeteoApiService.kt | Declara `GET v1/forecast` y sus parámetros `@Query` |
| remote/RetrofitInstance.kt | Crea Retrofit una vez, con URL base, Gson y espera de 8 segundos |
| remote/PronosticoResponse.kt | Forma del JSON; `@SerializedName` conecta cada campo con su propiedad |
| repository/PronosticoRepository.kt | Llama al servicio y convierte la respuesta en `DiaPronostico` |
| viewmodel/PronosticoViewModel.kt | Expone ciudad, días, carga y error; cancela la consulta anterior al cambiar de ciudad |
| ui/components/PronosticoDialog.kt | Muestra el estado y envía la ciudad elegida o el reintento |

## APK firmado

La forma más simple es el script del proyecto. Busca el keystore `dlog-release`
en el Escritorio (o recibe otra ruta con `-Keystore`), pide la contraseña sin
mostrarla, lee el alias con `keytool`, compila el release y verifica la firma
con `apksigner`:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\generar-apk-firmado.ps1
```

`-ExecutionPolicy Bypass` solo aplica a esa ejecución; no cambia la configuración
del equipo.

Paso a paso, el script hace lo mismo que estos comandos. `build.gradle.kts` lee
las variables de entorno; si no se define `DLOG_RELEASE_KEY_ALIAS`, usa el alias
`dlog-release`:

```powershell
$env:DLOG_RELEASE_KEYSTORE = "C:\ruta\al\keystore"
$env:DLOG_RELEASE_STORE_PASSWORD = "<contraseña>"
$env:DLOG_RELEASE_KEY_PASSWORD = "<contraseña>"
$env:DLOG_RELEASE_KEY_ALIAS = "<alias>"
.\gradlew.bat :app:assembleRelease
apksigner verify --print-certs app\build\outputs\apk\release\app-release.apk
```

El APK firmado se genera en `app/build/outputs/apk/release/app-release.apk`.
Guarda el keystore y su contraseña fuera del repositorio para poder firmar
actualizaciones. Las contraseñas solo existen en la terminal mientras se compila.

## Pruebas

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

El segundo comando requiere emulador o teléfono conectado. Las pruebas del pronóstico
usan MockK para reemplazar el servicio y el repositorio, de modo que no requieren
internet. Ver los resultados y el recorrido de comprobación en [PRUEBAS.md](docs/PRUEBAS.md).

## Límites

- El login es una simulación local. No es autenticación para producción.
- Solo se guarda el indicador de sesión y los IDs favoritos; no se guarda la contraseña.
- Los favoritos son del dispositivo y se mantienen al cerrar sesión.
- La consulta no se envía. Los campos y la imagen son temporales y se pueden perder
  si Android termina el proceso; los ViewModels los conservan durante cambios de orientación.
- Las fotos capturadas se guardan en la caché privada. La selección de galería usa
  acceso temporal. No se crea un archivo permanente ni se carga a un servidor.
- La app usa cámara y selector externos. Solo comparte la carpeta temporal mediante
  FileProvider; no solicita acceso general al almacenamiento ni permiso directo de cámara.
- Las fichas e imágenes son ejemplos, no prestaciones certificadas ni documentación oficial.
- El equipo confirmó ejecución manual en un POCO X5 Pro con HyperOS. Antes de
  entregar, completar el grupo, las evidencias y el registro por función en teléfono
  real, además de revisar el acceso del docente.

El trabajo se integra en dev. Main recibe la versión verificada mediante PR.
Los commits y el push los realiza cada integrante con su cuenta.

[Plan de trabajo](docs/PLAN_DE_TRABAJO.md) · [Acuerdos de colaboración](CONTRIBUTING.md)
