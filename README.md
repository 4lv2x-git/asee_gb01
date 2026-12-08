# Subsonic Festival 2027

Aplicación web para consultar festivales, artistas y noticias, comprar productos y gestionar pedidos, entradas y espacios para proveedores. El proyecto utiliza una arquitectura de microservicios: cada servicio tiene responsabilidades y almacenamiento propios, y el frontend coordina las llamadas mediante un gateway.

> **Estado de ejecución:** Docker Compose contiene actualmente el backend y las bases de datos. El frontend Spring Boot se ejecuta en el host con Maven; su contenedorización está pendiente.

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
| `/tienda.html` | Catálogo de merchandising, carrito y compra. Los productos muestran la empresa proveedora. | Consulta pública; compra para clientes; proveedores pueden filtrar sus productos |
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

## Ejecución local en Windows

### Requisitos

- Docker Desktop con Docker Compose.
- JDK 17 o posterior.
- Maven 3.8 o posterior.

### 1. Iniciar backend y bases de datos

Desde la carpeta raiz del repositorio:

```powershell
docker compose up --build -d
docker compose ps
```

Compose inicia los servicios del backend y sus bases de datos. La primera ejecucion construye las imagenes. Espera a que los contenedores indiquen que estan iniciados antes de arrancar el frontend.

### 2. Iniciar el frontend

En otra terminal PowerShell, también desde la raíz:

```powershell
$env:GATEWAY_EVENTS_URL = "http://localhost:8001"
mvn -f frontend\pom.xml spring-boot:run
```

Abre <http://localhost:8080>. Mantén esa terminal abierta mientras uses la aplicación. Si aparece «Port 8080 was already in use», detén la instancia anterior del frontend antes de volver a iniciarlo.

La URL de festivales se fija a `8001` porque `8000` pertenece al servicio de autenticación en este Compose. Las demás URL locales están configuradas en `frontend/src/main/resources/application.properties`.

### 3. Detener los servicios

- Detén el frontend con `Ctrl+C` en su terminal.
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
| `8080` | Frontend Spring Boot, ejecutado con Maven |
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

Algunos servicios pueden cargar datos de demostración cuando sus catálogos están vacíos. Los festivales, productos, pedidos, usuarios y reservas se almacenan en sus respectivos servicios. Para eliminar todos los datos locales de Compose se necesita borrar los volúmenes con `docker compose down -v`.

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
