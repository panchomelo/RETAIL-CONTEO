# Rincón Sur · Conteo de accesos

Monorepo con la app Android (Kotlin + Jetpack Compose + Room) y el backend
(Spring Boot + MySQL). La app es **online-first**: MySQL es la única fuente de
verdad y Room se usa únicamente como cola temporal de ingresos pendientes.

## Estructura

```text
retail/
├── android/          # App Android (abrir esta carpeta en Android Studio)
├── backend/          # API Spring Boot + Maven
├── docker-compose.yml
└── README.md
```

## Levantar todo

Requisitos: Docker y Docker Compose.

```bash
docker compose up --build
```

- API: <http://localhost:8080>
- MySQL: `localhost:3307` (usuario `retail`, contraseña `retail`, BD `retail`)
- Usuario inicial: `ana.rojas@rinconsur.cl` / `Admin1234`

Para reiniciar la base desde cero:

```bash
docker compose down -v
docker compose up --build
```

### Backend sin Docker (opcional)

Con MySQL corriendo (puede ser el contenedor `db`):

```bash
cd backend
DB_PASSWORD=root ./mvnw spring-boot:run
```

Desde IntelliJ: abrir `backend/pom.xml` y ejecutar `RetailApplication`.

## App Android

1. Abrir `android/` en Android Studio.
2. Ejecutar en un emulador. La app usa la URL fija `http://10.0.2.2:8080/`.
   Desde el emulador, `10.0.2.2` es el PC donde corre Docker.

La app necesita el permiso `INTERNET` y tráfico cleartext habilitado para
desarrollo local.

> Proyecto académico: la app está pensada solo para el emulador de Android
> Studio. No está configurada para usar un teléfono físico.

## Flujo de sincronización

1. Al guardar un ingreso se inserta en Room.
2. Inmediatamente se intenta `POST /api/registros` por cada pendiente.
3. Si la respuesta es 2xx, la fila se borra de Room.
4. Si falla (sin red, timeout, 4xx/5xx), la fila se queda y se reintenta al
   guardar otro ingreso o al abrir Historial/Dashboard.
5. Las pantallas siempre leen del backend. Si el GET falla se muestra
   “Sin conexión, no se pudo cargar la lista”; nunca se usa Room como respaldo.

Todo lo demás (login, usuarios, roles, accesos, editar y eliminar) va directo
al backend. La integridad referencial vive en MySQL.

## Endpoints

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/roles` | catálogo de roles |
| GET | `/api/accesos` | catálogo de accesos |
| POST | `/api/users/login` | login |
| GET | `/api/users` | listar personal |
| GET | `/api/users/{id}` | obtener usuario |
| POST | `/api/users` | crear usuario |
| PUT | `/api/users/{id}` | editar usuario |
| DELETE | `/api/users/{id}` | eliminar usuario |
| PATCH | `/api/users/{id}/activo` | activar/desactivar |
| GET | `/api/registros` | listar ingresos |
| GET | `/api/registros/{id}` | obtener ingreso |
| POST | `/api/registros` | crear ingreso (outbox) |
| PUT | `/api/registros/{id}` | editar ingreso |
| DELETE | `/api/registros/{id}` | eliminar ingreso |

## Notas

- Las contraseñas se guardan sin hash por ser un proyecto académico.
- La selfie se guarda como ruta local del dispositivo (`profileImageUri`);
  no se sube el archivo.
- Si el POST llega a MySQL pero se pierde la respuesta, un reintento podría
  duplicar el ingreso. Es una limitación conocida del flujo académico.
