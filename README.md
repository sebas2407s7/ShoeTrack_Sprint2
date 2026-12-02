# 👟 ShoeTrack – Sistema de Gestión de Calzado

**Sprint 2 | Proyecto Java – Spring Boot**

ShoeTrack es una aplicación web diseñada para administrar una tienda de calzado, facilitando el control de productos, inventarios, bodegas, ventas, movimientos de mercancía y cierres de caja.

El proyecto busca mejorar la organización de las operaciones de una tienda de calzado mediante una plataforma centralizada, con control de acceso según los roles de cada usuario.

---

## 📌 Información del proyecto

| Característica | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 3.5.16 |
| Seguridad | Spring Security |
| Base de datos | H2 Database |
| Persistencia | Spring Data JPA |
| Interfaz | Thymeleaf, HTML y CSS |
| Gestión del proyecto | Maven |
| Pruebas | JUnit y Spring Boot Test |

## 🚀 Funcionalidades principales

### 1. Gestión de usuarios y seguridad
- Inicio y cierre de sesión.
- Administración de cuentas.
- Asignación y modificación de roles.
- Activación y desactivación de usuarios.
- Control de acceso según permisos.
- Recuperación de contraseña mediante token local.

### 2. Gestión de productos
- Registro de modelos de calzado.
- Administración de marcas y materiales.
- Registro de precios.
- Consulta de catálogo.
- Búsqueda de productos.
- Consulta de tallas disponibles.
- Estados de productos: activo, agotado y descontinuado.

### 3. Control de inventario
- Registro de existencias.
- Control de cantidades por talla y color.
- Consulta de disponibilidad.
- Registro de entradas de mercancía.
- Control de movimientos de inventario.

### 4. Gestión de bodegas y ubicaciones
- Registro de bodegas y tiendas.
- Administración de estantes.
- Control de ubicaciones.
- Transferencias de mercancía entre ubicaciones.
- Validación de existencias antes de realizar transferencias.

### 5. Gestión de ventas
- Creación de órdenes de venta.
- Registro de productos vendidos.
- Validación de inventario.
- Procesamiento de cobros simulados.
- Generación de comprobantes internos.
- Actualización de existencias después de una venta.

### 6. Caja
- Registro de operaciones de caja.
- Arqueo de caja.
- Cierre de caja.
- Control de cobros y cierres duplicados.

---

## 👥 Roles del sistema

El sistema cuenta con diez perfiles de usuario:

| Rol | Función |
|---|---|
| Administrador | Administración general del sistema. |
| Gerente | Gestión de productos y operaciones administrativas. |
| Vendedor | Consulta de productos y gestión de ventas. |
| Cajero | Gestión de cobros y caja. |
| Bodega | Control de inventario y mercancía. |
| Envíos | Perfil previsto para operaciones de envío. |
| Servicio | Perfil previsto para atención al cliente. |
| Calidad | Perfil previsto para control de calidad. |
| Auditor | Perfil previsto para auditoría. |
| Cliente | Consulta del catálogo y productos. |

**Nota:** Algunos perfiles corresponden a módulos previstos para futuras entregas y no tienen funcionalidades operativas completas en Sprint 2.

---

## 🛠️ Requisitos para instalar el proyecto

Antes de ejecutar ShoeTrack necesitas:

- Java Development Kit (JDK) 21.
- Apache Maven.
- Spring Tool Suite (STS), Eclipse o un IDE compatible.
- Git (opcional, para trabajar con GitHub).

No necesitas instalar PostgreSQL, MongoDB, Docker ni configurar un servidor externo de base de datos.

---

## 💻 Instalación y ejecución

### Opción 1. Spring Tool Suite (STS) o Eclipse

1. Descarga el proyecto desde GitHub.
2. Descomprime el archivo ZIP.
3. Abre Spring Tool Suite.
4. Selecciona **File → Import**.
5. Selecciona **Maven → Existing Maven Projects**.
6. Busca y selecciona la carpeta `ShoeTrack_Sprint2`.
7. Comprueba que se encuentre el archivo `pom.xml`.
8. Finaliza la importación.
9. Ejecuta **Maven → Update Project**.
10. Abre la clase `ShoeTrackApplication.java`.
11. Selecciona **Run As → Spring Boot App**.

### Opción 2. Terminal

Abre una terminal en la carpeta donde se encuentra el archivo `pom.xml` y ejecuta:

```bash
mvn clean install
```

Después ejecuta:

```bash
mvn spring-boot:run
```

### Acceso a la aplicación

Cuando el servidor se encuentre iniciado, abre el navegador en:

http://localhost:8082/

---

## 🔐 Credenciales de demostración

El proyecto incluye cuentas ficticias para probar los diferentes roles del sistema.

**Contraseña de demostración para todas las cuentas:**

```text
Demo1234!
```

| Usuario | Rol |
|---|---|
| admin@shoetrack.local | Administrador |
| gerente@shoetrack.local | Gerente |
| vendedor@shoetrack.local | Vendedor |
| cajero@shoetrack.local | Cajero |
| bodega@shoetrack.local | Bodega |
| envios@shoetrack.local | Envíos |
| servicio@shoetrack.local | Servicio |
| calidad@shoetrack.local | Calidad |
| auditor@shoetrack.local | Auditor |
| cliente@shoetrack.local | Cliente |

**Importante:** Son credenciales exclusivamente para demostración local. No deben utilizarse en un entorno de producción.

---

## 🗄️ Base de datos

ShoeTrack utiliza H2 Database con almacenamiento local en archivos.

La configuración se encuentra en:

```text
src/main/resources/application.properties
src/main/resources/application-local.properties
src/main/resources/application-test.properties
```

La base de datos local utiliza:

```text
./data/shoetrack-sprint2
```

Los datos permanecen guardados después de cerrar la aplicación.

El sistema también incorpora datos ficticios iniciales para facilitar las pruebas y demostraciones.

---

## 🧪 Pruebas del proyecto

El proyecto incluye pruebas automatizadas para verificar diferentes funcionalidades:

- Inicio de sesión y seguridad.
- Administración de usuarios.
- Control de permisos.
- Registro de productos.
- Búsqueda en el catálogo.
- Actualización de inventario.
- Recepción de mercancía.
- Transferencias entre ubicaciones.
- Registro de movimientos.
- Procesamiento de ventas.
- Validación de cobros.
- Cierre de caja.

Para ejecutar las pruebas:

```bash
mvn clean test
```

Las pruebas utilizan una base de datos H2 temporal, independiente de los datos locales.

---

## 📁 Estructura del proyecto

```text
ShoeTrack_Sprint2/
│
├── docs/
│   ├── ADR-002-H2.md
│   ├── COBERTURA_HISTORIAS.md
│   ├── CONSULTAS_H2.sql
│   ├── DIAGRAMA_H2.mmd
│   ├── ENTREGA_SPRINT_2.docx
│   └── sdd/
│
├── ia/
│   └── bitacora.md
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── co/uts/shoetrack/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── domain/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── ShoeTrackApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   │
│   └── test/
│       ├── java/
│       └── resources/
│
├── .gitignore
├── AGENTS.md
├── EJECUTAR_MAC_LINUX.sh
├── EJECUTAR_WINDOWS.bat
├── pom.xml
└── README.md
```

---

## 📋 Alcance del Sprint 2

Esta entrega comprende las historias de usuario HU-09 a HU-14, relacionadas con:

- Estados de productos.
- Administración de bodegas y estantes.
- Recepción de mercancía.
- Transferencias de inventario.
- Consulta de movimientos.
- Creación y cobro de ventas.
- Comprobantes internos.
- Arqueo y cierre de caja.

Las funcionalidades correspondientes al Sprint 3 no forman parte de esta entrega.

---

## 📚 Documentación adicional

Dentro de la carpeta `docs/` se encuentra la documentación técnica y académica del proyecto:

- **ENTREGA_SPRINT_2.docx:** Documento de entrega del Sprint 2.
- **DIAGRAMA_H2.mmd:** Diagrama de relaciones de entidades.
- **CONSULTAS_H2.sql:** Consultas para verificar información de la base de datos.
- **COBERTURA_HISTORIAS.md:** Relación de historias de usuario y pruebas automatizadas.
- **ADR-002-H2.md:** Registro de la decisión tecnológica de utilizar H2.
- **docs/sdd/:** Especificaciones, planificación, tareas y trazabilidad del sistema.

---

## 🔮 Mejoras futuras

Para próximas versiones del proyecto se contempla ampliar el sistema con:

- Gestión de despachos y seguimiento de pedidos.
- Administración de garantías.
- Gestión de solicitudes de reembolso.
- Procesos de aprobación.
- Consulta de auditoría.
- Ampliación de los módulos de atención y servicio al cliente.

---

## 👨‍💻 Proyecto académico

**Nombre:** ShoeTrack  
**Entrega:** Sprint 2  
**Tipo:** Aplicación web de gestión de calzado.  
**Arquitectura:** Java + Spring Boot + H2.  

---

**ShoeTrack – Gestión inteligente de inventario y ventas de calzado.** 👟
