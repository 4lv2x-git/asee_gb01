# Subsonic Festival 2027

Aplicación web para consultar festivales, artistas y noticias, comprar productos y gestionar pedidos, entradas y espacios para proveedores. El proyecto utiliza una arquitectura de microservicios: cada servicio tiene responsabilidades y almacenamiento propios, y el frontend coordina las llamadas mediante un gateway.

> **Ejecución local:** Docker Compose levanta el frontend, el backend y las bases de datos como un stack llamado `subsonic`. El frontend también puede ejecutarse por separado con Maven durante el desarrollo.

## Integrantes del grupo

- Jaime Arias Rodriguez
- Manuel Carvajal Tarifa
- Justo Cilleros Rodriguez
- Javier García Espina
- Álvaro Martín Rodríguez

## Arquitectura

| Componente | Tecnología | Responsabilidad | Almacenamiento |
| --- | --- | --- | --- |
| `frontend` | Java, Spring Boot, Spring MVC, Thymeleaf, HTML/CSS/JavaScript | Web, sesiones, vistas y gateway hacia las APIs | No tiene base de datos propia |
| `subsonic-users-auth` (`auth`) | Python, FastAPI | Registro, autenticación, perfiles, roles y administración de usuarios | MongoDB `subsonic_users` |
| `service-festivals` (`festivals`) | Python, FastAPI | Festivales, eventos, estados, ubicaciones y pases | PostgreSQL `festivals_db` |
| `service-artists-blog` (`artists-blog`) | Python, FastAPI | Catálogos y administración de artistas y artículos del blog | MongoDB `subsonic_festival` |
| `subsonic-inventory-manager` (`inventory-manager`) | Java, Spring Boot | Merchandising, inventario, pedidos, entradas y cancelaciones | PostgreSQL `inventory_db` |
| `subsonic-grounds` (`grounds`) | Python, FastAPI | Espacios de los eventos, disponibilidad y reservas | SQLite `espacios.db` |

Los servicios se comunican mediante HTTP; no comparten tablas ni bases de datos. MongoDB y PostgreSQL se usan en contenedores distintos y cada base de datos tiene su propio volumen. El gateway del frontend centraliza las llamadas del navegador a los servicios.

## Tipos de usuario y permisos

| Perfil | Como se obtiene | Permisos principales |
| --- | --- | --- |
| **Visitante** | Navegar sin iniciar sesión. No es una cuenta almacenada. | Consultar la página principal y los catálogos públicos. Para comprar, ver pedidos o reservar espacios debe iniciar sesión con el perfil correspondiente. |
| **Cliente** | Registro público seleccionando «Cliente». | Comprar productos, entradas y pases; consultar pedidos propios y solicitar cancelaciones; gestionar su perfil. No puede publicar contenido ni administrar inventario. |
| **Proveedor** | Registro público seleccionando «Proveedor». El registro requiere nombre de empresa y tipo de servicio. | Publicar merchandising asociado a su empresa, filtrar sus propios productos y gestionar solo esos productos. También puede reservar espacios disponibles para eventos. |
| **Gestor** | Cuenta administrativa inicial creada por el seed; no se ofrece en el registro público. Internamente se identifica como `admin` y la interfaz la presenta como «Gestor». | Administrar usuarios; crear, publicar, cambiar el estado y eliminar festivales; gestionar artistas y artículos del blog; administrar el inventario global y gestionar espacios. |

El panel de usuarios permite al gestor consultar cuentas, editarlas, suspenderlas o reactivarlas, restablecer contraseñas y eliminarlas. La aplicación impide que el gestor suspenda o elimine su propia cuenta. El registro público solo acepta clientes y proveedores; no permite elevarse a gestor.

## Secciones de la aplicación

| Seccion o ruta | Que contiene | Acceso |
| --- | --- | --- |
| `/` | Inicio, contenido destacado y globo con ubicaciones de festivales. Al seleccionar un marcador se abre el festival correspondiente. | Público |
| `/festivales.html` | Catálogo y detalle de festivales, eventos y pases. | Consulta pública; las compras requieren el flujo de cliente |
| `/tienda.html` | Catálogo de merchandising y carrito compartido. Los productos muestran la empresa proveedora. | Consulta pública; compra para clientes; proveedores pueden filtrar sus productos |
| `/artistas` | Catálogo y fichas de artistas. | Público |
| `/blog` | Noticias y artículos del festival. | Consulta pública; publicación y retirada para el gestor |
| `/pedidos.html` | Pedidos del cliente, detalle y solicitudes de cancelación. | Cliente autenticado; el visitante recibe la invitación a iniciar sesión |
| `/recintos.html` | Espacios disponibles, detalle y reservas. | Proveedores reservan; el gestor publica y administra |
| `/cuenta` y `/login` | Acceso y registro público de clientes y proveedores. `/cuenta` redirige según el estado de sesión. | Público |
| `/perfil` | Datos de cuenta; el proveedor también mantiene los datos de su empresa y servicio. | Usuario autenticado |
| `/proveedor/productos` | Publicación y administración de los productos propios. | Proveedor autenticado |
| `/admin` | Gestion de usuarios y acceso a los modulos administrativos. | Gestor autenticado |
| `/admin/eventos`, `/admin/inventario`, `/admin/artistas`, `/admin/blog` | Gestion de festivales, inventario, artistas y publicaciones. | Gestor autenticado |

La navegación se adapta al perfil: el proveedor dispone de «Mis productos» y el gestor de «Panel de gestión». El icono de cuenta lleva al acceso o al perfil según la sesión.

## Compra y métodos de pago

El carrito es compartido entre Inicio, Festivales y Tienda. Se puede finalizar desde cualquiera de esas páginas, incluso con una selección mixta de merchandising y pases de festivales. Al confirmar, el backend valida el cliente y el stock; el pedido queda registrado en Inventario y el stock de pases se actualiza en Festivales.

El formulario permite seleccionar Tarjeta (Mastercard), PayPal o Apple Pay. La aplicación no está conectada a esos proveedores y no realiza cobros. Los datos escritos en los campos de tarjeta no se envían al backend ni se guardan; únicamente se envían las líneas del pedido, que se registra y actualiza el stock correspondiente.

## Ejecución local en Windows

### Requisitos

- Docker Desktop con Docker Compose.

### Iniciar la aplicación completa

Desde la carpeta raíz del repositorio:

```powershell
docker compose up --build -d
docker compose ps
```

Compose construye las imágenes que falten y arranca los servicios. El frontend queda disponible en <http://localhost:8080>. El proyecto aparece en Docker Desktop como `subsonic`.

### Cómo funciona la contenerización

El archivo `docker-compose.yml` define el stack local completo. Compose construye las imágenes de los microservicios y el frontend a partir de sus Dockerfiles, y descarga las imágenes oficiales de MongoDB y PostgreSQL. El [Dockerfile del frontend](frontend/Dockerfile) y el del gestor de inventario usan varias etapas: Maven y JDK 17 compilan el JAR y una imagen JRE 17 más ligera lo ejecuta. Los servicios Python se ejecutan con Uvicorn.

Todos los contenedores se conectan a la red bridge `subsonic_backend`. Dentro de Docker se localizan por el nombre del servicio —por ejemplo, `frontend` llama a `inventory-manager:8081` y este a `festivals:8000`—, no mediante `localhost`. Para el navegador y las herramientas del host, Compose publica los puertos indicados más abajo, ligados a `127.0.0.1`.

MongoDB y PostgreSQL se ejecutan en contenedores separados. Cada base de datos conserva sus archivos en un volumen Docker con nombre; Recintos conserva su SQLite en otro volumen. Recrear imágenes o contenedores no elimina esos datos. `mongo-rs-init` es una tarea auxiliar de una sola ejecución que inicializa el replica set requerido por autenticación y termina correctamente al acabar. Los healthchecks de Festivales e Inventario permiten que Compose espere a que respondan antes de iniciar los servicios que dependen de ellos.

Las imágenes contienen una versión construida del código: los cambios no aparecen en un contenedor existente hasta reconstruir el servicio correspondiente. Para reconstruir el frontend tras modificarlo:

```powershell
docker compose up --build -d frontend
```

Para reconstruir Inventario y pedidos:

```powershell
docker compose up --build -d inventory-manager
```

Si cambias la configuración compartida de Compose o quieres reconstruir todo el stack:

```powershell
docker compose up --build -d
```

Al iniciar el stack, `festivals-seed` espera a que la API de Festivales esté
disponible y crea los festivales de demostración que falten. Es idempotente:
puedes volver a iniciar el stack sin duplicarlos y conserva los festivales
existentes.

Consulta el estado y los registros con:

```powershell
docker compose ps
docker compose logs -f frontend inventory-manager festivals
```

Para desarrollar el frontend sin Docker, instala JDK 17+ y Maven 3.8+ y ejecuta:

```powershell
mvn -f frontend\pom.xml spring-boot:run
```

Si el frontend corre con Maven y los microservicios con Docker Compose, configura
las URL del host (no los nombres DNS internos de Docker):

| Variable | URL local |
| --- | --- |
| `USERS_AUTH_API_URL` | `http://localhost:8000` |
| `GATEWAY_AUTH_URL` | `http://localhost:8000` |
| `GATEWAY_EVENTS_URL` | `http://localhost:8001` |
| `GATEWAY_ARTISTS_URL` | `http://localhost:8002` |
| `GATEWAY_GROUNDS_URL` | `http://localhost:8004` |
| `GATEWAY_INVENTORY_URL` | `http://localhost:8081` |

El frontend en Maven y el contenedor `frontend` usan el mismo puerto `8080`; detén
uno antes de iniciar el otro. Para ejecutar el stack completo, usa el Compose de
la raíz. Los archivos Compose antiguos que permanecen en algunos componentes son
configuraciones independientes y pueden publicar puertos en conflicto; no los
arranques junto al stack principal.

Las vistas Thymeleaf mantienen la autenticación en una sesión del servidor y el
navegador recibe la cookie `JSESSIONID`. El flujo heredado de la tienda conserva
un token separado en `localStorage`; no sustituye la sesión necesaria para
acceder al perfil o a la administración.

En Compose, el frontend llama a los servicios por sus nombres internos (`auth`, `festivals`, `artists-blog`, `inventory-manager` y `grounds`). No uses las direcciones `localhost` del host desde dentro del contenedor.

### Detener los servicios

- Detén los contenedores con `docker compose down`.
- `docker compose down` conserva los datos de los volúmenes.
- **`docker compose down -v` elimina también los volúmenes y los datos persistidos.** Úsalo solo si quieres reiniciar las bases de datos desde cero.

## Cuenta local de gestor

El seed crea una cuenta administrativa cuando no existe otra con el correo configurado:

- **Correo:** `admin@subsonicfestival.com`
- **Contraseña local:** `admin`
- **Rol interno:** `admin` (la interfaz lo muestra como **Gestor**)

Estas credenciales sencillas son solo para desarrollo y demostraciones locales; no deben utilizarse en una instalación pública o en producción. En Compose se configuran mediante `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

El seed no sobrescribe una cuenta que ya exista. Por tanto, cambiar `ADMIN_PASSWORD` en Compose no cambia la contraseña de un administrador previamente guardado en MongoDB. En la copia local de este proyecto, la cuenta existente se actualizó a `admin`; en otra base de datos ya inicializada puede ser necesario cambiarla desde el mecanismo administrativo correspondiente.

## Puertos locales

| Puerto del host | Servicio |
| --- | --- |
| `8080` | Frontend Spring Boot en Docker (o Maven en modo desarrollo) |
| `8000` | Autenticacion y usuarios |
| `8001` | Festivales |
| `8002` | Artistas y blog |
| `8004` | Recintos y espacios |
| `8081` | Inventario y pedidos |
| `27017`, `27018` | MongoDB de autenticación y MongoDB de artistas/blog |
| `5433`, `5434` | PostgreSQL de festivales y PostgreSQL de inventario |

Las API FastAPI ofrecen documentación interactiva en `/docs` en sus puertos respectivos. El gestor de inventario expone Swagger UI en `http://localhost:8081/docs`.

## Persistencia y datos de demostración

Los datos se guardan en bases de datos con volúmenes persistentes; reiniciar o recrear un contenedor no borra los datos. Los volúmenes de Compose son independientes para autenticación, artistas/blog, festivales, inventario y recintos.

Al cambiar el grupo de Compose de `subsonic-backend` a `subsonic`, Docker puede avisar que los volúmenes existentes conservan etiquetas del nombre anterior. Compose reutiliza los mismos volúmenes por nombre; no se han borrado ni migrado los datos.

Algunos servicios pueden cargar datos de demostración cuando sus catálogos están vacíos. Artists & Blog carga seis fichas de artistas cuando su colección está vacía y limpia biografías heredadas de esas fichas. Los festivales, productos, pedidos, usuarios y reservas se almacenan en sus respectivos servicios. Para eliminar todos los datos locales de Compose se necesita borrar los volúmenes con `docker compose down -v`.

## Pruebas

Frontend:

```powershell
mvn -f frontend\pom.xml test
```

Inventario y pedidos:

```powershell
mvn -f backend\components\subsonic-inventory-manager\pom.xml test
```

Autenticacion (requiere Python 3.11 o posterior):

```powershell
Set-Location backend\components\subsonic-users-auth
python -m pip install -e ".[test]"
python -m pytest
```

Otros servicios Python (instala las dependencias y ejecuta las pruebas desde cada directorio):

```powershell
Set-Location backend\components\service-artists-blog
python -m pip install -r requirements.txt pytest httpx
python -m pytest

Set-Location ..\service-festivals
python -m pip install -r requirements.txt pytest httpx
python -m pytest

Set-Location ..\subsonic-grounds
python -m pip install -r requirements.txt pytest httpx
python -m pytest
```

La documentación interactiva de las API FastAPI se sirve en `/docs`. Los contratos
OpenAPI versionados del proyecto están en `docs/openapi/`.

## Estructura principal

```text
asee_gb01/
├── backend/
│   └── components/
│       ├── service-artists-blog/
│       ├── service-festivals/
│       ├── subsonic-grounds/
│       ├── subsonic-inventory-manager/
│       └── subsonic-users-auth/
├── docs/
│   └── openapi/
├── frontend/
│   ├── pom.xml
│   └── src/main/
└── docker-compose.yml
```

## Configuración de seguridad

Los valores de Compose son para desarrollo local. La contraseña `admin`, las claves JWT de desarrollo, las credenciales de las bases de datos y las claves internas no son valores apropiados para producción. Antes de desplegar, configura credenciales y secretos propios, restringe los puertos y utiliza los servicios de base de datos del entorno de despliegue. El envío de correos de verificación y recuperación tampoco está configurado en Compose por defecto.
