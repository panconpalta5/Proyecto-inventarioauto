# Taller Automotriz - Inventario y Gestión

## Integrantes del Proyecto
- [Tu Nombre y Apellido]
- [Nombre y Apellido de tu Compañero/a]

## Descripción de Funcionalidades
Esta aplicación es un sistema integral de gestión de inventario para un taller mecánico automotriz. Permite a los administradores y operadores mantener un control estricto sobre las piezas, insumos y herramientas, evitando quiebres de stock. 

**Funcionalidades principales:**
- **Gestión de Inventario (CRUD):** Permite crear, visualizar, editar y eliminar productos/repuestos con información detallada como código, categoría, marca, cantidades y stock mínimo.
- **Control de Movimientos:** Registro de transacciones como ingresos por compras, salidas por ventas o consumos internos, y ajustes manuales. Estos movimientos alteran de forma dinámica el stock de cada producto.
- **Módulo de Reposición:** Alerta en tiempo real de los productos que se encuentran bajo su stock mínimo sugerido. Incluye un botón para automatizar la solicitud de compra vía correo electrónico al proveedor.
- **Escaneo y Exportación QR:** Generación de códigos QR únicos para cada producto registrado, lo que facilita el seguimiento físico, así como la lectura de códigos mediante la cámara para búsqueda rápida.
- **Directorio de Proveedores:** Registro y listado de los proveedores de insumos del taller.
- **Control de Acceso:** Sistema de autenticación de operadores basado en credenciales cifradas (Usuario y Rol) gestionado directamente desde el microservicio en Spring Boot.

## Arquitectura y Tecnologías
Este proyecto emplea un modelo Cliente/Servidor.
- **Frontend (Mobile):** Android Nativo desarrollado con Kotlin y Jetpack Compose. Utiliza arquitectura MVVM, flujos (StateFlow) y navegación declarativa.
- **Backend (API REST):** Microservicios desarrollados en Spring Boot (Java), expuestos mediante `RestController`.
- **Persistencia de Datos (Servidor):** Base de datos relacional MySQL (XAMPP). Se utiliza Flyway para las migraciones de esquemas (script automatizado para crear tablas e inyectar el usuario `admin`).
- **Integración:** El Frontend consume el Backend utilizando la librería **Retrofit**.

## Endpoints Utilizados (Microservicios Propios)
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| **POST** | `/api/usuarios/login` | Autentica a un usuario y retorna sus datos/rol. |
| **POST** | `/api/usuarios` | Registra un nuevo operador (Solo administradores). |
| **GET** | `/api/productos` | Obtiene el listado completo del inventario. |
| **POST** | `/api/productos` | Crea un nuevo registro de producto en el sistema. |
| **PUT** | `/api/productos/{id}` | Actualiza un producto existente modificando su stock o datos. |
| **DELETE** | `/api/productos/{id}` | Elimina un producto. |
| **GET** | `/api/proveedores` | Obtiene la lista de todos los proveedores registrados. |
| **POST** | `/api/proveedores` | Registra un nuevo proveedor. |
| **GET** | `/api/movimientos/producto/{id}` | Carga el historial de movimientos de un producto. |
| **POST** | `/api/movimientos` | Registra un ingreso o salida en el historial (Auditoría). |

## Instrucciones de Configuración y Ejecución

### 1. Configuración del Backend (Spring Boot + MySQL)
1. Inicia **XAMPP** y enciende el servicio de **MySQL**.
2. Abre tu navegador y dirígete a `http://localhost/phpmyadmin/`.
3. Crea una base de datos vacía llamada **`inventariodb`**.
4. Abre el proyecto backend en IntelliJ IDEA (o tu IDE de Java).
5. Ejecuta la clase `InventarioautobackendApplication.java`.
6. El proyecto creará automáticamente las tablas necesarias gracias a Flyway y agregará el usuario administrador por defecto (`usuario: admin`, `contraseña: admin`).
7. El backend quedará corriendo en `http://localhost:8080`.

### 2. Configuración del Frontend (Android App)
1. Abre este proyecto en **Android Studio**.
2. Si utilizarás el **Emulador de Android Studio**, no requieres configurar la red. Retrofit apunta por defecto a `http://10.0.2.2:8080/`, que mapea directamente al `localhost` de tu computadora.
3. Si probarás con tu **Dispositivo Físico**:
    - Asegúrate de que el celular y la computadora estén en la misma red Wi-Fi.
    - Abre una consola (cmd) y escribe `ipconfig` para conocer tu Dirección IPv4 (Ej: `192.168.x.x`).
    - En Android Studio, ve a `model/network/RetrofitInstance.kt` y cambia el `BASE_URL` a `http://TU_DIRECCION_IP:8080/`.
4. Sincroniza el proyecto con Gradle.
5. Selecciona tu dispositivo/emulador y presiona el botón **Run ('app')**.
6. Inicia sesión con `admin` / `admin`.

## Evidencias de Planificación (Trello)
> **Nota para los alumnos:** Insertar aquí el enlace a su tablero de Trello o reemplazar este bloque adjuntando capturas de pantalla de la distribución de las historias de usuario y el progreso semanal.

[Enlace al tablero de Trello del Equipo](#)