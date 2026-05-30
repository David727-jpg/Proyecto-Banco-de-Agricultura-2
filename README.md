# Banco de Agricultura Salvadoreño — Guía de inicio

## Requisitos
- NetBeans 12+ (con soporte Maven)
- JDK 11
- MySQL 8.0
- Apache Tomcat 9

## Pasos para abrir en NetBeans

1. **Copiar la carpeta** `BancoAgricultura` a donde quieras en tu PC.

2. **En NetBeans**: File → Open Project → selecciona la carpeta `BancoAgricultura`
   - NetBeans la reconoce automáticamente como proyecto Maven.

3. **Crear la base de datos**:
   - Abre MySQL Workbench (o phpMyAdmin)
   - Ejecuta el archivo `banco_agricultura.sql`
   - Esto crea todas las tablas y datos iniciales.

4. **Configurar tu contraseña de MySQL**:
   - Abre: `src/main/resources/hibernate.cfg.xml`
   - Cambia la línea: `<property name="hibernate.connection.password">tu_password</property>`
   - Pon tu contraseña real de MySQL.

5. **Configurar Tomcat en NetBeans**:
   - Tools → Servers → Add Server → Apache Tomcat
   - Selecciona tu carpeta de Tomcat instalado.

6. **Ejecutar el proyecto**:
   - Click derecho en el proyecto → Run
   - NetBeans descargará las dependencias Maven automáticamente (primera vez tarda).
   - Abre tu navegador en: http://localhost:8080/BancoAgricultura/login.xhtml

## Estructura del proyecto

```
src/main/java/edu/udb/banco/
├── model/          ← Entidades (modelos de base de datos)
├── dao/            ← Acceso a datos (Hibernate)
├── service/        ← Lógica de negocio
├── controller/     ← Controladores Spring MVC
└── config/         ← Configuración Hibernate

src/main/resources/
└── hibernate.cfg.xml   ← Conexión a MySQL

src/main/webapp/
└── WEB-INF/
    ├── web.xml
    ├── spring-mvc.xml
    └── views/          ← Vistas JSF (.xhtml)
```

## Roles del sistema (ID en BD)
| ID | Rol |
|----|-----|
| 1  | CLIENTE |
| 2  | DEPENDIENTE |
| 3  | CAJERO |
| 4  | GERENTE_SUCURSAL |
| 5  | GERENTE_GENERAL |

## Credenciales iniciales
- Email: admin@banco.com
- Password: admin123
- Rol: Gerente General
