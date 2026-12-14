# Cómo crear la key de Google Maps (10 minutos)

La key sirve para dos cosas, igual que en el ejemplo del ingeniero (`Sample_Maps_Routes`):
**Maps SDK for Android** (ver el mapa) y **Routes API** (la "Ruta óptima" del itinerario).

**Sin la key la app funciona igual:** usa **OpenStreetMap** para el mapa y **OSRM** para la ruta,
gratis y sin key. Si tampoco hay internet, calcula el orden de la ruta en el teléfono. La key solo
cambia el proveedor a Google, como en el ejemplo del ingeniero.
Google pide registrar una tarjeta (cuenta de facturación), pero **el mapa en Android
(Maps SDK for Android) no cobra** por cargar el mapa en la app, y Routes API tiene un uso
gratis cada mes que alcanza de sobra para la demostración. Revisar los precios vigentes en
la consola antes de activar la facturación.

## Pasos

1. Entrar a **https://console.cloud.google.com** con una cuenta de Google.
2. Arriba, **Seleccionar proyecto → Proyecto nuevo** → nombre `Waya` → Crear.
3. Menú ☰ → **APIs y servicios → Biblioteca** → buscar **Maps SDK for Android** → **Habilitar**.
   (Si pide cuenta de facturación, crearla: es la tarjeta del paso anterior.)
   Luego buscar **Routes API** → **Habilitar**.
4. Menú ☰ → **APIs y servicios → Credenciales** → **+ Crear credenciales → Clave de API**.
   Copiar la clave (empieza con `AIza...`).
5. Proteger la clave (botón **Editar clave**):
   - Restricciones de aplicación: **Apps para Android** → **Agregar**:
     - Nombre del paquete: `com.waya.app`
     - Huella SHA-1 (de la laptop de Elfer, depuración):
       `91:1A:AA:0D:78:AA:E3:3B:95:54:33:F0:80:20:32:8E:C8:72:B3:BE`
   - Restricciones de API: **Restringir clave** → marcar **Maps SDK for Android** y **Routes API**
     (las dos de la captura del ingeniero) → Guardar.
   - La app envía su paquete y su huella SHA-1 a Google en cada ruta (`ClienteRoutes.kt`), así
     que la ruta óptima funciona aunque la key esté restringida a la app.
6. Abrir `app/local.properties` y agregar al final una línea:
   ```
   MAPS_API_KEY=AIza...tu_clave...
   ```
   Este archivo **no se sube a GitHub** (la clave es secreta).
7. En Android Studio: **Build → Rebuild Project** y volver a instalar la app.
   Los cambios de la key pueden tardar unos minutos en funcionar.

Si se usa otra laptop, hay que agregar su SHA-1 en el paso 5. Se obtiene en Android Studio con la
tarea Gradle **signingReport**, o con:
`keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -storepass android`
