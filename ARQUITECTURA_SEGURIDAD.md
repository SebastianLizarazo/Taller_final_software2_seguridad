# Arquitectura de Seguridad - Apache Shiro

## 🏗️ Diagrama de Arquitectura

```
┌─────────────────────────────────────────────────────────────────┐
│                     ShiroApplication (Main)                      │
│                     - Punto de entrada                           │
│                     - Inicialización del sistema                 │
└───────────────────────┬─────────────────────────────────────────┘
                        │
                        ├─────────────────────────────┐
                        │                             │
                        ▼                             ▼
            ┌──────────────────────┐      ┌──────────────────────┐
            │  ShiroConfiguration  │      │  DatabaseManager     │
            │  - SecurityManager   │      │  - H2 Database       │
            │  - CustomJdbcRealm   │◄─────│  - Connection Pool   │
            │  - DataSource        │      │  - Schema Init       │
            └──────────────────────┘      └──────────────────────┘
                        │
                        │
        ┌───────────────┼───────────────┐
        │               │               │
        ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Authentication│ │Authorization │ │   Session    │
│   Service     │ │   Service    │ │  Management  │
│               │ │              │ │              │
│ - login()     │ │ - hasRole()  │ │ - getId()    │
│ - logout()    │ │ - hasPerm()  │ │ - getInfo()  │
│ - verify()    │ │ - require()  │ │ - timeout    │
└──────────────┘ └──────────────┘ └──────────────┘
        │               │               │
        └───────────────┼───────────────┘
                        │
                        ▼
            ┌──────────────────────┐
            │ SecuredProductService│
            │  - CRUD Protegido    │
            │  - Verificación de   │
            │    permisos          │
            └──────────────────────┘
                        │
                        ▼
            ┌──────────────────────┐
            │   ProductService     │
            │  - CRUD sin seguridad│
            │  - Acceso a BD       │
            └──────────────────────┘
```

---

## 🔐 Flujo de Autenticación

```
1. Usuario ingresa credenciales
         │
         ▼
2. ShiroApplication.login()
         │
         ▼
3. AuthenticationService.login()
         │
         ▼
4. Subject.login(UsernamePasswordToken)
         │
         ▼
5. CustomJdbcRealm.doGetAuthenticationInfo()
         │
         ├─► Query BD: SELECT password FROM users WHERE username = ?
         │
         ▼
6. BCryptCredentialsMatcher.doCredentialsMatch()
         │
         ├─► PasswordHasher.verifyPassword()
         │   └─► BCrypt.verifyer().verify()
         │
         ▼
7. Si es correcto: Crear SimpleAuthenticationInfo
         │
         ▼
8. SecurityManager crea sesión
         │
         ▼
9. Retornar Subject autenticado
```

---

## 🛡️ Flujo de Autorización

```
1. Usuario autenticado intenta operación protegida
         │
         ▼
2. SecuredProductService verifica permiso
         │
         ▼
3. AuthorizationService.requirePermission()
         │
         ▼
4. Subject.checkPermission(permission)
         │
         ▼
5. CustomJdbcRealm.doGetAuthorizationInfo()
         │
         ├─► Query 1: SELECT role_name FROM user_roles WHERE user_id = ?
         │
         ├─► Query 2: SELECT permission_name FROM role_permissions WHERE role_name = ?
         │
         ▼
6. Crear SimpleAuthorizationInfo con roles y permisos
         │
         ▼
7. SecurityManager verifica si tiene el permiso
         │
         ├─► SÍ: Continuar operación
         │
         └─► NO: Lanzar AuthorizationException
```

---

## 🔑 Modelo de Datos de Seguridad

```sql
┌─────────────┐
│   users     │
├─────────────┤
│ id (PK)     │
│ username    │◄──────────┐
│ password    │           │
│ email       │           │
│ active      │           │
│ created_at  │           │
└─────────────┘           │
                          │
                 ┌────────┴────────┐
                 │   user_roles    │
                 ├─────────────────┤
                 │ user_id (FK)    │
                 │ role_name (FK)  │◄─────┐
                 └─────────────────┘      │
                                          │
┌─────────────┐                           │
│   roles     │                           │
├─────────────┤                           │
│ id (PK)     │                           │
│ role_name   │───────────────────────────┤
│ description │                           │
└─────────────┘                           │
       │                                  │
       │                         ┌────────┴──────────┐
       │                         │ role_permissions  │
       │                         ├───────────────────┤
       └─────────────────────────┤ role_name (FK)    │
                                 │ permission_name   │◄────┐
                                 └───────────────────┘     │
                                                           │
                                       ┌─────────────┐     │
                                       │ permissions │     │
                                       ├─────────────┤     │
                                       │ id (PK)     │     │
                                       │ perm_name   │─────┘
                                       │ description │
                                       └─────────────┘
```

---

## 🔒 Componentes de Seguridad

### 1. SecurityManager

- **Tipo**: `DefaultSecurityManager`
- **Función**: Componente central de Shiro que coordina autenticación, autorización y sesiones
- **Configuración**: `ShiroConfiguration.initialize()`

### 2. Realm

- **Tipo**: `CustomJdbcRealm` (extiende `JdbcRealm`)
- **Función**:
  - Autenticación: Verifica credenciales contra la BD
  - Autorización: Carga roles y permisos del usuario
- **Credential Matcher**: `BCryptCredentialsMatcher`

### 3. Subject

- **Función**: Representa al usuario actual
- **Métodos clave**:
  - `login(token)` - Autenticar
  - `logout()` - Cerrar sesión
  - `isAuthenticated()` - Verificar autenticación
  - `hasRole(role)` - Verificar rol
  - `isPermitted(perm)` - Verificar permiso
  - `getSession()` - Obtener sesión

### 4. Session

- **Tipo**: Gestionada por Shiro
- **Información**:
  - ID único
  - Timestamp de creación
  - Último acceso
  - Timeout (30 minutos)
  - Atributos personalizados

---

## 🔐 Estrategia de Hash de Contraseñas

### BCrypt - Configuración Fuerte (Producción)

```
Algoritmo: BCrypt
Versión: 2a
Costo: 12 rondas
Iteraciones: 2^12 = 4,096
Tiempo: ~200-300ms
Seguridad: ✓ Alta (recomendado para producción)
```

### Estructura del Hash

```
$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW
│ │  │  └─────────────────┴─────────────────────────────────┘
│ │  │                    Hash (31 chars)
│ │  │
│ │  └─── Salt (22 chars)
│ │
│ └─────── Costo/Rondas (12)
│
└───────── Versión del algoritmo (2a)
```

### Características de Seguridad

- **Salt automático**: Generado aleatoriamente para cada contraseña
- **Costo adaptativo**: Ajustable según poder computacional
- **Resistencia a rainbow tables**: Salt único por contraseña
- **Lentitud intencional**: Protección contra fuerza bruta

---

## 📊 Matriz de Roles y Permisos

| Rol     | product:create | product:read | product:update | product:delete | user:manage | report:view |
| ------- | -------------- | ------------ | -------------- | -------------- | ----------- | ----------- |
| ADMIN   | ✓              | ✓            | ✓              | ✓              | ✓           | ✓           |
| MANAGER | ✓              | ✓            | ✓              | ✓              | ✗           | ✓           |
| USER    | ✗              | ✓            | ✗              | ✗              | ✗           | ✗           |

### Descripción de Roles

#### ADMIN (Administrador)

- **Nivel**: Máximo
- **Acceso**: Total al sistema
- **Permisos**: Todos (6/6)
- **Casos de uso**:
  - Administración completa del sistema
  - Gestión de usuarios
  - Acceso a reportes sensibles
  - CRUD completo de productos

#### MANAGER (Gestor)

- **Nivel**: Medio-Alto
- **Acceso**: Gestión de productos y reportes
- **Permisos**: 5/6 (sin user:manage)
- **Casos de uso**:
  - Gestión completa de inventario
  - Generación de reportes
  - No puede crear/modificar usuarios

#### USER (Usuario)

- **Nivel**: Básico
- **Acceso**: Solo lectura
- **Permisos**: 1/6 (solo product:read)
- **Casos de uso**:
  - Consulta de productos
  - Visualización de inventario
  - Sin capacidad de modificación

---

## 🔄 Ciclo de Vida de una Sesión

```
1. LOGIN EXITOSO
   └─► SecurityManager crea nueva sesión
       └─► ID único generado
           └─► Timestamp de creación
               └─► Usuario asociado
                   └─► Timeout configurado (30 min)

2. SESIÓN ACTIVA
   └─► Cada petición actualiza lastAccessTime
       └─► Atributos personalizados almacenados
           └─► Verificación de timeout en cada acceso

3. TIMEOUT O LOGOUT
   └─► Session.stop()
       └─► Limpieza de atributos
           └─► Subject.logout()
               └─► Sesión invalidada
                   └─► Acceso futuro requiere nuevo login
```

---

## 🛡️ Mecanismos de Protección

### 1. Protección de Métodos

```java
public Product create(Product product) {
    authService.requirePermission("product:create");
    return productService.create(product);
}
```

### 2. Verificación de Roles

```java
if (!authService.hasRole("ADMIN")) {
    throw new AuthorizationException("Acceso denegado");
}
```

### 3. Verificación de Permisos

```java
Subject subject = SecurityUtils.getSubject();
subject.checkPermission("product:delete");
```

### 4. Verificación de Sesión

```java
if (!authService.isAuthenticated()) {
    System.out.println("Debe iniciar sesión");
    return;
}
```

---

## 🔍 Logs y Auditoría

### Eventos Registrados

1. **Autenticación**:

   - ✓ Login exitoso
   - ✗ Login fallido (usuario/contraseña incorrecta)
   - 🔓 Logout

2. **Autorización**:

   - ✓ Permiso concedido
   - ✗ Permiso denegado
   - ✓ Rol verificado

3. **Operaciones CRUD**:

   - Creación de productos
   - Actualización de productos
   - Eliminación de productos

4. **Gestión de Usuarios**:
   - Registro de nuevos usuarios
   - Hash de contraseña generado

---

## 🔒 Best Practices Implementadas

### Autenticación

- ✅ Hash de contraseñas con BCrypt
- ✅ Costo alto (12 rondas)
- ✅ Salt automático por contraseña
- ✅ Verificación contra BD
- ✅ Manejo de excepciones específicas

### Autorización

- ✅ Roles granulares (3 niveles)
- ✅ Permisos específicos por operación
- ✅ Verificación antes de cada operación sensible
- ✅ Separación de responsabilidades

### Sesiones

- ✅ ID único por sesión
- ✅ Timeout configurado
- ✅ Logout explícito
- ✅ Verificación de sesión activa
- ✅ Limpieza al cerrar sesión

### Código

- ✅ Servicios separados por responsabilidad
- ✅ Capa de seguridad sobre CRUD
- ✅ Manejo centralizado de excepciones
- ✅ Logs informativos
- ✅ Mensajes claros al usuario

---

## 🚀 Escalabilidad y Mejoras Futuras

### Posibles Mejoras

1. **Cache de Autorización**:

   ```java
   realm.setCachingEnabled(true);
   realm.setAuthorizationCachingEnabled(true);
   ```

2. **Session Manager Distribuido**:

   - Redis para sesiones compartidas
   - Clustering de aplicaciones

3. **2FA (Autenticación de Dos Factores)**:

   - TOTP (Google Authenticator)
   - SMS/Email

4. **Auditoría Avanzada**:

   - Log de todas las operaciones
   - Trazabilidad completa
   - Reportes de actividad

5. **Rate Limiting**:

   - Límite de intentos de login
   - Bloqueo temporal de cuentas

6. **Políticas de Contraseñas**:
   - Complejidad mínima
   - Expiración periódica
   - Historial de contraseñas
