## Cómo usarla

1. Escribe parte de un nombre, correo o teléfono en el buscador. El contador indica cuántos contactos coinciden.
2. Pulsa una fila para seleccionarla. La estrella cambia su estado de preferido y actualiza el orden. El menú ⋮ permite abrir, editar o eliminar ese contacto.
3. Pulsa **Nuevo contacto**, rellena los tres campos y guarda. La ficha muestra los datos normalizados. Desde la ficha también puedes editar o eliminar. Cancelar el formulario descarta el borrador.
4. Al eliminar, la agenda muestra el nombre antes de pedir confirmación. Si confirmas, vuelve a la lista y muestra un aviso.

| Atajo    | Acción                        |
| -------- | ----------------------------- |
| Ctrl + N | Nuevo contacto                |
| Esc      | Volver a la pantalla anterior |
| Ctrl + L | Lista de contactos            |
| Ctrl + W | Cerrar la ventana             |

## Cómo está organizada y por qué

El módulo `desktopApp` abre la ventana y registra los atajos del sistema. El módulo `shared` contiene las pantallas, los datos, las reglas y la navegación. El menú y la interfaz comparten un navegador para que ambos representen la misma pantalla. El formulario trabaja sobre una copia para que escribir y cancelar nunca modifique por accidente un contacto guardado.

### Contacto.kt · Modelo y búsqueda

| Clase, función o dato  | Qué hace                                                                                                                          |
| ---------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| `Contacto`             | Representa una ficha guardada con ID, nombre, correo, teléfono y preferencia. El teléfono es texto para conservar el prefijo +34. |
| `Contacto.coincideCon` | Busca una parte del texto en nombre, correo o teléfono sin distinguir mayúsculas. Un filtro vacío coincide con todos.             |
| `contactosVisibles`    | Filtra la lista y ordena cada grupo alfabéticamente, empezando por los preferidos.                                                |
| `contactosDeEjemplo`   | Proporciona los cinco registros iniciales.                                                                                        |

### GestorContactos.kt · Borrador y agenda

| Clase o función              | Qué hace                                                                                                                                                                                                       |
| ---------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `DatosContacto`              | Contiene los tres textos editables del formulario. Empiezan vacíos al crear un contacto.                                                                                                                       |
| `DatosContacto.normalizados` | Limpia los espacios del nombre, recorta el correo y lo pasa a minúsculas, y limpia el teléfono. Devuelve una copia.                                                                                            |
| `Campo`                      | Identifica Nombre, Correo y Telefono para asociar cada error con su control.                                                                                                                                   |
| `ValidadorContacto.errores`  | El objeto adapta las reglas generales a un borrador normalizado. Devuelve un mapa con los campos que deben corregirse.                                                                                         |
| `GestorContactos`            | Mantiene los contactos, el filtro y el ID seleccionado como estado observable. La interfaz lee los cambios y se actualiza. La propiedad calculada `visibles` devuelve el resultado del filtro y la ordenación. |
| `busca`                      | Encuentra por ID o devuelve `null`.                                                                                                                                                                            |
| `selecciona`                 | Selecciona un ID existente. Un ID desconocido o nulo limpia la selección.                                                                                                                                      |
| `cambiaFiltro`               | Guarda como máximo 60 caracteres del buscador.                                                                                                                                                                 |
| `agrega`                     | Valida y normaliza, asigna el máximo ID existente más uno y devuelve el nuevo contacto. Con datos inválidos devuelve `null`.                                                                                   |
| `modifica`                   | Reemplaza los datos de un contacto existente conservando su ID y preferencia. Devuelve la ficha actualizada o `null` si falla.                                                                                 |
| `cambiaPreferido`            | Invierte la preferencia del contacto indicado.                                                                                                                                                                 |
| `elimina`                    | Borra por ID y limpia la selección si corresponde. Devuelve si se borró algo.                                                                                                                                  |

### Validacion.kt · Reglas reutilizables

| Clase o función       | Qué hace                                                                                                                |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------- |
| `ResultadoValidacion` | Representa los dos resultados posibles. `Valido` indica éxito e `Invalido(mensaje)` lleva el texto que verá el usuario. |
| `ValidadorDatos`      | Agrupa las reglas de texto para poder utilizarlas tanto al editar como al guardar.                                      |
| `nombre`              | Exige entre 2 y 60 caracteres, letras en los extremos y solo letras, espacios, guiones o apóstrofos.                    |
| `correo`              | Comprueba que sea obligatorio, tenga hasta 254 caracteres y siga el formato de dirección.                               |
| `telefono`            | Comprueba que haya nueve cifras empezando por 6, 7, 8 o 9, con prefijo +34 opcional.                                    |
| `limpiaTelefono`      | Quita espacios, puntos y guiones. Lo comparten la validación y el guardado.                                             |
| `recogeErrores`       | Aplica el validador recibido a cada campo y devuelve únicamente las claves inválidas con sus mensajes.                  |

### Navegador.kt · Historial

| Clase o función  | Qué hace                                                                                                                                                                 |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `Destino`        | Describe las tres pantallas posibles. `Lista` es la inicial, `Detalle(idContacto)` abre una ficha y `Edicion(idContacto)` abre el formulario. Un ID nulo indica un alta. |
| `Navegador`      | Guarda una pila observable de destinos. `actual` lee la cima y `puedeVolver` indica si hay una pantalla debajo.                                                          |
| `navega`         | Apila la pantalla solicitada si es distinta de la actual.                                                                                                                |
| `vuelve`         | Retira la cima cuando hay historial y devuelve si ha podido volver.                                                                                                      |
| `sustituye`      | Reemplaza el destino actual. Si solo queda la lista inicial, conserva la raíz y apila el destino.                                                                        |
| `vuelveAlInicio` | Retira pantallas hasta dejar la lista inicial.                                                                                                                           |

### main.kt y App.kt · Ventana e interfaz

| Función           | Qué hace                                                                                                                                                |
| ----------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `main`            | Abre la ventana, crea el navegador y conecta los menús Archivo y Navegación con sus atajos.                                                             |
| `App`             | Mantiene el gestor durante la sesión y muestra la pantalla correspondiente. Coordina el guardado, la selección, los avisos y el diálogo de eliminación. |
| `avisa`           | Función local de App que muestra un mensaje en el Snackbar sin bloquear la ventana.                                                                     |
| `ListaContactos`  | Dibuja el buscador, el botón de alta, el contador, los resultados y el estado vacío. Conecta las acciones de las filas con el gestor y el navegador.    |
| `FilaContacto`    | Muestra los datos resumidos, resalta la selección y ofrece la estrella y el menú contextual.                                                            |
| `DetalleContacto` | Presenta los datos completos y los botones de navegación y edición. Si falta el contacto, permite volver.                                               |
| `DatoContacto`    | Coloca una etiqueta sobre su valor y se reutiliza para los tres campos del detalle.                                                                     |
| `Formulario`      | Crea el borrador de alta o edición, calcula errores y permite guardar cuando los tres campos son válidos.                                               |
| `CampoTexto`      | Limita cada entrada del formulario a 80 caracteres y muestra su error cuando tiene contenido o ya se intentó guardar.                                   |

### Pruebas

`ContactosDeEjemploTest` comprueba la lista inicial. `muestraPrimeroLosPreferidosYLuegoOrdenaPorNombre` verifica el orden de los cinco IDs. `buscaPorNombreCorreoOTelefono` cubre los tres criterios y una búsqueda sin resultados.

`AgendaTest` comprueba los cambios de estado. `altaEdicionYBaja` sigue un contacto desde el alta hasta su eliminación, incluyendo normalización, preferencia y selección. `limitesYCamposIncorrectos` comprueba el límite del buscador, la selección inválida y los errores por campo. `historialDePantallas` comprueba la raíz, los destinos consecutivos, la sustitución y el regreso al inicio.
