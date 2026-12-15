# Manual de usuario de Waya

**Waya** te ayuda a descubrir lugares turísticos de Puno, guardar tus favoritos, armar itinerarios
por día y opinar sobre los lugares que visitaste.

> Los datos de los lugares son **de referencia**: confirma precios y horarios en el lugar.

---

## 1. Pantallas principales

La barra inferior tiene 4 pestañas:

| Pestaña | Para qué sirve | ¿Necesita cuenta? |
|---|---|---|
| **Inicio** | Bienvenida, recomendados y la lista de lugares | No |
| **Mapa** | Ver los lugares en el mapa y tu ubicación | No |
| **Itinerarios** | Planificar tus visitas por día y en orden | Sí |
| **Perfil** | Iniciar sesión, crear cuenta, favoritos, cambiar contraseña y, según tu rol, tus negocios o la administración | — |

---

## 2. Inicio y recomendados

<img src="manual/01_inicio.jpg" width="240" align="right">

- Muestra cuántos lugares hay para descubrir.
- **Recomendados para ti**: desliza la fila hacia el costado.
  - Sin cuenta: los lugares **mejor valorados**.
  - Con cuenta y favoritos: lugares de las **mismas categorías** que tus favoritos
    ("Porque te gusta: Mirador").
- Toca **Explorar lugares** para ver la lista completa.

Si no hay conexión con el servidor, aparece el mensaje de error y el botón **Reintentar**.

<br clear="right">

## 3. Buscar y filtrar lugares

<img src="manual/02_lista.jpg" width="240" align="right">

1. Escribe en el buscador: nombre, categoría o distrito (no importan las tildes).
2. Toca **Atractivo** o **Negocio** para filtrar por tipo.
3. Toca una categoría: Gastronomía, Hospedaje, Mirador, Naturaleza, etc.
4. Arriba de la lista ves cuántos resultados hay.
5. Si nada coincide, toca **Limpiar filtros**.

Toca un lugar para abrir su ficha.

<br clear="right">

## 4. Ficha de un lugar

<img src="manual/03_detalle.jpg" width="240" align="right">

- Nombre, tipo, categoría, calificación de referencia, distrito y descripción.
- **Atractivos**: recomendaciones para la visita.
- **Negocios**: dirección, horario y teléfono.
- **♥ (corazón)**: guarda o quita el lugar de tus **favoritos**.
- **Agregar a itinerario**: elige uno de tus itinerarios y el lugar se agrega al final.
- **Volver**: regresa a la pantalla anterior.

<br clear="right">

## 5. Reseñas

<img src="manual/04_resenas.jpg" width="240" align="right">

- Arriba ves el **promedio** de los usuarios y cuántas reseñas hay.
- Para opinar (necesitas cuenta):
  1. Toca de **1 a 5 estrellas**.
  2. Escribe un comentario (mínimo 3 letras, máximo 500).
  3. Toca **Publicar reseña**.
- Solo puedes tener **una reseña por lugar**. Si vuelves a opinar, se **actualiza** la tuya.
- **Eliminar mi reseña** la borra.
- Si falta la puntuación o el comentario es muy corto, la app te dice qué corregir.
- El administrador puede ocultar reseñas inapropiadas; las ocultas no cuentan en el promedio.

<br clear="right">

## 6. Crear cuenta e iniciar sesión

<img src="manual/05_login.jpg" width="240" align="right">

1. Ve a **Perfil**.
2. Para una cuenta nueva toca **Crear cuenta** y llena nombre, correo, contraseña
   (mínimo 6 caracteres) y repítela.
3. Si ya tienes cuenta, deja **Iniciar sesión**, escribe correo y contraseña y toca **Entrar**.

La sesión **se recuerda**: al cerrar y volver a abrir la app sigues dentro.

Cuenta de prueba: `turista@waya.pe` / `Demo1234`.

<br clear="right">

<img src="manual/06_login_error.jpg" width="240" align="right">

Si el correo o la contraseña están mal, aparece **"Correo o contraseña incorrectos"** en rojo.
Corrige el dato y vuelve a tocar **Entrar**.

<br clear="right">

## 7. Perfil y favoritos

<img src="manual/07_perfil_favoritos.jpg" width="240" align="right">

- Muestra tu nombre, correo y tipo de usuario.
- **Mis favoritos**: los lugares que guardaste con el corazón. Toca uno para abrir su ficha.
- Los favoritos se guardan en el servidor: no se pierden al cerrar la app.
- **Cerrar sesión**: sale de tu cuenta en este teléfono.

<br clear="right">

## 8. Itinerarios

<img src="manual/08_itinerarios_sin_sesion.jpg" width="240" align="right">

Sin cuenta, la pestaña te invita a **Iniciar sesión**.

<br clear="right">

<img src="manual/09_mis_itinerarios.jpg" width="240" align="right">

**Crear un itinerario**

1. Toca **Nuevo itinerario**.
2. Escribe un título (por ejemplo "Día 1 en Puno").
3. La fecha es opcional, con el formato `AAAA-MM-DD` (por ejemplo `2026-12-20`).
4. Toca **Guardar**.

Para **eliminarlo**, toca el tacho 🗑 y confirma.

<br clear="right">

<img src="manual/10_itinerario_orden.jpg" width="240" align="right">

**Armar el recorrido**

1. Abre un lugar y toca **Agregar a itinerario** (sección 4).
2. En la pestaña Itinerarios, toca el itinerario para verlo.
3. Usa **▲** y **▼** para cambiar el orden de visita.
4. Usa 🗑 para quitar un lugar.
5. Usa ✏️ para cambiar el título o la fecha.
6. **Ruta óptima en el mapa** (con 2 lugares o más): Google calcula el mejor recorrido en auto y lo
   dibuja en el mapa con una línea azul (verde = salida, rojo = llegada), con la distancia y el tiempo.
   Si propone otro orden para las paradas del medio, toca **Usar este orden** para guardarlo.
7. **Ver ruta en Google Maps** abre la ruta en la app de Google Maps, pasando por los lugares en ese orden.

> La ruta se calcula con Google (si la app tiene key), con OpenStreetMap (sin key) o, si no hay
> internet, en el propio teléfono: en ese caso la línea es **punteada y recta** y solo indica el orden
> más corto. Debajo del mapa dice quién la calculó.

<img src="manual/20_ruta_optima.jpg" width="200"> <img src="manual/21_ruta_sin_internet.jpg" width="200">

<br clear="right">

## 9. Mapa y tu ubicación

- Cada lugar es un marcador. Toca un marcador para ver su nombre, y toca el nombre para abrir la ficha.
- **Mostrar mi ubicación**: Waya te explica para qué la usa y luego Android te pide el permiso.

<img src="manual/11_permiso_ubicacion.jpg" width="200"> <img src="manual/12_permiso_negado.jpg" width="200">

- Si **permites**: aparece tu punto azul y un botón para centrar el mapa en ti.
- Si **no permites**: verás un aviso, y el mapa sigue funcionando sin tu posición.
  Para activarla después: *Ajustes → Apps → Waya → Permisos → Ubicación*.
- Waya **no guarda ni envía** tu ubicación.
- Con el permiso dado, la ficha de cada lugar muestra **a qué distancia estás** ("A 19.1 km de ti").
  Se calcula en tu teléfono.

<img src="manual/15_distancia.jpg" width="200">

> Con key de Google Maps se ve el mapa de Google. Sin key se usa **OpenStreetMap**: toca un punto
> rojo para ver el nombre del lugar y **Ver ficha**; con permiso aparece **Centrar en mí**.

<img src="manual/19_mapa_openstreetmap.jpg" width="200">

---

## 10. Cambiar tu contraseña

En **Perfil → Cambiar contraseña** escribe la actual y dos veces la nueva (mínimo 6 caracteres).

**¿Olvidaste tu contraseña?** Pídesela al administrador: él te asigna una **contraseña temporal**
y luego tú la cambias aquí.

<img src="manual/18_cambiar_password.jpg" width="200">

---

## 11. Responsable de negocio

Si tu cuenta es de **responsable de negocio** (cuenta de prueba `negocio@waya.pe`):

1. En **Perfil** aparece **Mis negocios**. Toca tu negocio.
2. En su ficha aparece **Editar datos del lugar**. Puedes cambiar descripción, dirección, horario y
   teléfono, y luego tocar **Guardar**.
3. En los lugares que no son tuyos ese botón no aparece. Aunque alguien intentara hacerlo por la API,
   el servidor lo rechaza.

<img src="manual/13_mis_negocios.jpg" width="200"> <img src="manual/14_editar_negocio.jpg" width="200">

---

## 12. Administrador

Con la cuenta de **administrador** (`admin@waya.pe`):

- **Perfil → Administrar usuarios**: cambia el rol de cada cuenta (Turista, Responsable o Admin) o
  asígnale una **contraseña temporal** con **Restablecer contraseña**.
- En la ficha de **cualquier** lugar: **Editar datos del lugar**, que también permite cambiar el
  nombre y la categoría.
- En las reseñas: **Ocultar reseña** o **Volver a publicar**. Una reseña oculta no cuenta en el
  promedio y el público no la ve.

<img src="manual/16_admin_usuarios.jpg" width="200"> <img src="manual/17_moderar_resena.jpg" width="200">

---

## 13. Problemas frecuentes

| Problema | Solución |
|---|---|
| "Sin conexión con el servidor. Intenta de nuevo" | El servidor está apagado o no hay conexión. Enciende el backend (`npm start`), ejecuta `adb reverse tcp:3000 tcp:3000` y toca **Reintentar**. |
| "Tu sesión venció" | Vuelve a iniciar sesión en Perfil (la sesión dura 7 días). |
| El mapa no carga las calles | Sin internet solo se ven las zonas ya visitadas. Abre el mapa una vez con internet antes de usarlo sin red. |
| "Ese lugar ya está en el itinerario" | Cada lugar puede estar una sola vez por itinerario. |
