# Pruebas del MVP

## Pronóstico con Retrofit, 1 de diciembre de 2026

El pronóstico pasó a Retrofit y a PronosticoViewModel. Se agregaron MockK y
kotlinx-coroutines-test para probarlo sin internet:

- PronosticoRepositoryTest (4): un mock de OpenMeteoApiService entrega respuestas
  controladas. Se comprueba la conversión y el redondeo, los datos nulos, la respuesta
  sin fechas y que un error de red llegue al ViewModel. `coVerify` confirma que se
  consultan las coordenadas de la ciudad.
- PronosticoViewModelTest (4): un mock de PronosticoRepository permite probar la carga
  inicial, el error con reintento, el cambio de ciudad y que una respuesta tardía de la
  ciudad anterior no reemplace a la nueva. `Dispatchers.setMain` reemplaza el hilo
  principal de Android y `advanceUntilIdle` avanza las corrutinas sin esperar.

Resultados en Medium Phone API 36.0:

- Veintiocho pruebas unitarias aprobadas: las veinte anteriores y las ocho del pronóstico.
  Se comprobó que la prueba de cancelación falla si se quita `consulta?.cancel()`.
- Lint: sin errores; 39 avisos de recursos sin uso, iconos duplicados y sugerencias de estilo.
- En el emulador se probaron Santiago, Concepción y Puerto Montt; la rotación conserva
  los datos y, en modo avión, el error permite reintentar al recuperar la conexión.
- Diez pruebas instrumentadas aprobadas. Para lograrlo se restauró la dependencia
  `androidx.uiautomator`, quitada de app/build.gradle.kts el 23 de octubre, y FlujoAppTest
  se ajustó a la interfaz rediseñada: botones Galería y Cámara, categoría en menú
  desplegable, flecha Volver del encabezado y resumen con etiqueta y valor separados.

## Correcciones del 23 de octubre de 2026

Se corrigieron la carga excesiva del fondo, la orientación de fotos, el uso de fuentes
vacías y las confirmaciones de favoritos que aparecían en otra ficha.

Se añadieron dos pruebas unitarias de mensajes por ID y limpieza de confirmaciones,
y dos instrumentadas: límite de memoria del fondo y las ocho orientaciones EXIF.
Las pruebas EXIF crean fotografías JPEG temporales y comprueban dimensiones y colores
para detectar tanto giros como reflejos incorrectos.

Estas nuevas comprobaciones siguen pendientes de ejecución. El intento de compilación,
pruebas y lint se detuvo en la comunicación del daemon con
`Unable to establish loopback connection`, incluso usando una ruta temporal corta para
los sockets Java solo en ese proceso. No se modificó la configuración global del equipo.
Los resultados siguientes corresponden a la validación anterior a estas correcciones.

## Resultado anterior

- Compilación de depuración: correcta; APK en app/build/outputs/apk/debug/app-debug.apk.
- Veinte pruebas unitarias aprobadas: cinco de login, seis de catálogo/favoritos,
  ocho de consulta y el ejemplo inicial.
- Diez pruebas instrumentadas aprobadas en Medium Phone API 36.0 (Android 16).
- La suite instrumentada pasó en 1080 × 2400, 420 dpi, y en un tamaño compacto
  de 840 × 1680, 420 dpi (320 dp de ancho). También se comprobó orientación horizontal.
- Lint: sin errores. Sus avisos restantes son de versiones disponibles, recursos
  de colores de la plantilla sin uso, etiqueta redundante y ubicación del fondo bitmap.
- Se detuvo el proceso de la app y se volvió a abrir: recuperó sesión y favorito.
  Después se eliminó el favorito de prueba y se dejó la app en login.

## Qué se comprobó

| Flujo | Comprobación |
| --- | --- |
| Login | Campos vacíos, correo inválido, clave incorrecta y credenciales demo válidas |
| Sesión | Se guarda al entrar; al recrear o detener/reabrir se recupera el catálogo |
| Cerrar sesión | Vuelve al login y conserva los favoritos del dispositivo |
| Catálogo | Seis IDs únicos, búsqueda y categoría combinadas; recuperación tras limpiar filtros |
| Detalle | Selección por ID, ID inexistente y cambio de favorito |
| Favoritos | Guardar, quitar, listado reactivo, estado vacío y lectura desde DataStore |
| Consulta | Cuatro errores por campo, formato de correo, longitud mínima y corrección |
| Resumen | Mismos datos del formulario, regreso para editar y limpieza al finalizar |
| Cámara | Apertura de la cámara del emulador, captura, confirmación y vista previa |
| Galería | Selector del sistema, imagen de prueba y vista previa |
| Cancelar recursos | Regreso sin cerrar la app, datos conservados y estado de imagen anterior preservado |
| FileProvider | URI content privada, escritura y lectura de imagen en caché |
| Adaptación | Login y formulario en compacto, scroll, teclado y botones accesibles en horizontal |

La parte de almacenamiento y los contratos nativos se comprueba en RecursosNativosTest.
Los recorridos visuales están en FlujoAppTest. UI Automator se usa solo en esas pruebas
para operar la cámara y el selector externos; no forma parte del código de la app.
Los selectores de la prueba de captura corresponden a la cámara Camera2 del emulador.
En otros dispositivos, probar el recurso manualmente o adaptar esos selectores de test.

## Repetir

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Los informes se generan en:

- app/build/reports/tests/testDebugUnitTest/index.html
- app/build/reports/androidTests/connected/debug/index.html
- app/build/reports/lint-results-debug.html

## Capturas del emulador

- [Catálogo](capturas/catalogo.png)
- [Validación de consulta](capturas/consulta_errores.png)
- [Foto capturada con la cámara del emulador](capturas/foto_capturada.png)
- [Imagen de prueba seleccionada desde galería](capturas/foto_galeria.png)
- [Formulario horizontal](capturas/consulta_horizontal.png)

## Comprobación final en teléfono real

El equipo confirmó la instalación y ejecución manual en un POCO X5 Pro con
Xiaomi HyperOS. Los resultados automáticos anteriores corresponden al emulador;
no se registró una batería automática en ese teléfono. Las grabaciones de
demostración se mantienen fuera del repositorio y no son recursos de la app.

Para completar el registro por función en el teléfono:

1. Instalar y entrar con demo@disenamadera.cl / Demo1234.
2. Guardar un favorito, cerrar la app, volver a abrir y comprobarlo.
3. Cerrar sesión; pulsar Atrás y comprobar que no se recupera el catálogo.
4. Probar búsqueda, filtros, detalle y quitar el favorito.
5. Probar consulta vacía, datos incorrectos y luego datos válidos.
6. Seleccionar una imagen, cancelar otra selección y confirmar que conserva la anterior.
7. Capturar una foto, confirmarla y cancelar una segunda captura.
8. Revisar la imagen en Resumen y volver a editar.
9. Probar orientación, teclado y scroll; finalizar y comprobar una nueva consulta vacía.

La consulta y las URI son temporales. Si Android termina el proceso, no se promete
recuperación del formulario o de la imagen. Sesión y favoritos sí se persisten.
