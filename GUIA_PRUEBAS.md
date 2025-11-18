# Guía de Pruebas y Evidencias - Apache Shiro

## 🧪 Plan de Pruebas Completo

### 1. Pruebas de Autenticación

#### Test 1.1: Login Exitoso

**Pasos**:

1. Ejecutar la aplicación
2. Seleccionar opción "1. Iniciar sesión"
3. Ingresar: `admin` / `admin123`

**Resultado Esperado**:

```
🔐 Intentando autenticar usuario: admin
✓ LOGIN EXITOSO
  Usuario: admin

📋 INFORMACIÓN DE SESIÓN:
  ID de sesión: [UUID generado]
  Fecha de creación: [timestamp]
  Último acceso: [timestamp]
  Timeout: 30 minutos
  Host: null
```

#### Test 1.2: Login Fallido - Usuario Inexistente

**Pasos**:

1. Seleccionar opción "1. Iniciar sesión"
2. Ingresar: `noexiste` / `password123`

**Resultado Esperado**:

```
🔐 Intentando autenticar usuario: noexiste
✗ LOGIN FALLIDO: Usuario no encontrado
```

#### Test 1.3: Login Fallido - Contraseña Incorrecta

**Pasos**:

1. Seleccionar opción "1. Iniciar sesión"
2. Ingresar: `admin` / `wrongpassword`

**Resultado Esperado**:

```
🔐 Intentando autenticar usuario: admin
✗ LOGIN FALLIDO: Contraseña incorrecta
```

---

### 2. Pruebas de Hash de Contraseñas

#### Test 2.1: Registro de Usuario con Hash BCrypt

**Pasos**:

1. Seleccionar opción "2. Registrar usuario"
2. Ingresar:
   - Usuario: `testuser`
   - Contraseña: `Test123!`
   - Email: `test@example.com`
   - Roles: `USER`

**Resultado Esperado**:

```
✓ Usuario registrado: testuser
  Hash de contraseña generado con BCrypt (12 rondas)

--- ANÁLISIS DEL HASH ---
Hash completo: $2a$12$[salt+hash]
Algoritmo: BCrypt
Versión: 2a
Costo (rondas): 12
Salt + Hash: [string de 53 caracteres]
```

#### Test 2.2: Demostración Hash Débil vs Fuerte

**Pasos**:

1. Seleccionar opción "4. Demostración de criptografía"
2. Ingresar contraseña de prueba: `MiContraseña123!`

**Resultado Esperado**:

```
========== COMPARACIÓN DE HASH DÉBIL VS FUERTE ==========
Contraseña original: MiContraseña123!

--- BCrypt DÉBIL (4 rondas) ---
Hash: $2a$04$[hash]
Tiempo: ~5 ms
⚠️  INSEGURO: Vulnerable a ataques de fuerza bruta

--- BCrypt FUERTE (12 rondas) ---
Hash: $2a$12$[hash]
Tiempo: ~200-300 ms
✓ SEGURO: Resistente a ataques de fuerza bruta

--- ANÁLISIS ---
Diferencia de tiempo: ~250 ms
Factor de incremento: ~256x más costoso
==========================================================
```

---

### 3. Pruebas de Autorización por Roles

#### Test 3.1: Usuario ADMIN - Acceso Total

**Pasos**:

1. Login como `admin` / `admin123`
2. Seleccionar opción "2. Ver roles y permisos"

**Resultado Esperado**:

```
🔐 AUTORIDADES DEL USUARIO: admin

--- ROLES ---
  ADMIN: ✓ SÍ
  MANAGER: ✗ NO
  USER: ✗ NO

--- PERMISOS ---
  product:create: ✓ SÍ
  product:read: ✓ SÍ
  product:update: ✓ SÍ
  product:delete: ✓ SÍ
  user:manage: ✓ SÍ
  report:view: ✓ SÍ
```

#### Test 3.2: Usuario MANAGER - Acceso Parcial

**Pasos**:

1. Login como `manager` / `manager123`
2. Seleccionar opción "2. Ver roles y permisos"

**Resultado Esperado**:

```
🔐 AUTORIDADES DEL USUARIO: manager

--- ROLES ---
  ADMIN: ✗ NO
  MANAGER: ✓ SÍ
  USER: ✗ NO

--- PERMISOS ---
  product:create: ✓ SÍ
  product:read: ✓ SÍ
  product:update: ✓ SÍ
  product:delete: ✓ SÍ
  user:manage: ✗ NO
  report:view: ✓ SÍ
```

#### Test 3.3: Usuario USER - Solo Lectura

**Pasos**:

1. Login como `user` / `user123`
2. Seleccionar opción "2. Ver roles y permisos"

**Resultado Esperado**:

```
🔐 AUTORIDADES DEL USUARIO: user

--- ROLES ---
  ADMIN: ✗ NO
  MANAGER: ✗ NO
  USER: ✓ SÍ

--- PERMISOS ---
  product:create: ✗ NO
  product:read: ✓ SÍ
  product:update: ✗ NO
  product:delete: ✗ NO
  user:manage: ✗ NO
  report:view: ✗ NO
```

---

### 4. Pruebas de Control de Acceso CRUD

#### Test 4.1: USER intenta crear producto (DENEGADO)

**Pasos**:

1. Login como `user` / `user123`
2. Seleccionar opción "1. Gestión de Productos"
3. Seleccionar "1. Crear producto"
4. Ingresar datos del producto

**Resultado Esperado**:

```
✗ ACCESO DENEGADO: Se requiere permiso 'product:create'
⚠️  No tiene permiso para crear productos
```

#### Test 4.2: USER lista productos (PERMITIDO)

**Pasos**:

1. Login como `user` / `user123`
2. Seleccionar opción "1. Gestión de Productos"
3. Seleccionar "2. Listar productos"

**Resultado Esperado**:

```
✓ Autorización verificada: Permiso 'product:read'

--- LISTA DE PRODUCTOS ---
[Listado de productos]
```

#### Test 4.3: MANAGER crea producto (PERMITIDO)

**Pasos**:

1. Login como `manager` / `manager123`
2. Crear un producto con:
   - Nombre: `Laptop HP`
   - Descripción: `Laptop HP Pavilion 15"`
   - Precio: `15000.50`
   - Stock: `10`

**Resultado Esperado**:

```
✓ Autorización verificada: Permiso 'product:create'
✓ Producto creado: Laptop HP
```

#### Test 4.4: ADMIN elimina producto (PERMITIDO)

**Pasos**:

1. Login como `admin` / `admin123`
2. Eliminar producto con ID 1

**Resultado Esperado**:

```
✓ Autorización verificada: Permiso 'product:delete'
✓ Producto eliminado: ID 1
```

---

### 5. Pruebas de Sesiones

#### Test 5.1: Información de Sesión Activa

**Pasos**:

1. Login como cualquier usuario
2. Seleccionar opción "3. Ver información de sesión"

**Resultado Esperado**:

```
📋 INFORMACIÓN DE SESIÓN ACTUAL:
  Usuario: [username]
  ID de sesión: [UUID]
  Fecha de creación: [timestamp]
  Último acceso: [timestamp]
  Timeout: 30 minutos
  Tiempo de sesión: X min Y seg
  Atributos: [username]
```

#### Test 5.2: Logout y Verificación de Acceso

**Pasos**:

1. Login como cualquier usuario
2. Seleccionar opción "6. Cerrar sesión"

**Resultado Esperado**:

```
👋 Cerrando sesión de: [username]
✓ Sesión cerrada correctamente

--- Verificando acceso después de logout ---
✗ ACCESO DENEGADO: Debe iniciar sesión
```

#### Test 5.3: Intento de Acceso sin Sesión

**Pasos**:

1. NO iniciar sesión (menú principal sin login)
2. Observar opciones disponibles

**Resultado Esperado**:

```
MENÚ PRINCIPAL
  1. Iniciar sesión
  2. Registrar usuario
  3. Listar usuarios
  4. Demostración de criptografía (sin login)
  0. Salir
```

---

### 6. Pruebas de Permisos Específicos

#### Test 6.1: Generar Reporte - ADMIN (PERMITIDO)

**Pasos**:

1. Login como `admin` / `admin123`
2. Seleccionar opción "5. Generar reporte de productos"

**Resultado Esperado**:

```
✓ Autorización verificada: Permiso 'report:view'

========== REPORTE DE PRODUCTOS ==========
Total de productos: X
Stock total: Y unidades
Valor total de inventario: $Z.ZZ
===========================================
```

#### Test 6.2: Generar Reporte - USER (DENEGADO)

**Pasos**:

1. Login como `user` / `user123`
2. Seleccionar opción "5. Generar reporte de productos"

**Resultado Esperado**:

```
✗ ACCESO DENEGADO: Se requiere permiso 'report:view'
⚠️  No tiene permiso para ver reportes
```

#### Test 6.3: Demostración de Control de Acceso

**Pasos**:

1. Login como `manager` / `manager123`
2. Seleccionar opción "4. Demostración de control de acceso"

**Resultado Esperado**:

```
========== DEMOSTRACIÓN DE CONTROL DE ACCESO ==========
Usuario: manager

--- Prueba 1: Verificar rol ADMIN ---
✗ Usuario NO tiene rol ADMIN

--- Prueba 2: Verificar permiso product:create ---
✓ Usuario puede crear productos

--- Prueba 3: Verificar permiso product:delete ---
✓ Usuario puede eliminar productos

--- Prueba 4: Verificar permiso user:manage ---
✗ Usuario NO puede gestionar usuarios
=======================================================
```

---

## 📸 Checklist de Evidencias a Capturar

### Parte 1: CRUD Básico

- [ ] Crear producto exitosamente
- [ ] Listar todos los productos
- [ ] Buscar producto por ID
- [ ] Actualizar producto
- [ ] Eliminar producto

### Parte 2: Apache Shiro

- [ ] Mensaje de inicialización de Shiro
- [ ] Configuración de SecurityManager
- [ ] CustomJdbcRealm configurado

### Parte 3: Autenticación

- [ ] Login exitoso con usuario `admin`
- [ ] Login fallido por usuario inexistente
- [ ] Login fallido por contraseña incorrecta
- [ ] Hash BCrypt generado durante registro
- [ ] Análisis del hash (versión, costo, salt)

### Parte 4: Autorización

- [ ] Roles y permisos de usuario ADMIN
- [ ] Roles y permisos de usuario MANAGER
- [ ] Roles y permisos de usuario USER
- [ ] Acceso denegado a USER al crear producto
- [ ] Acceso permitido a MANAGER al crear producto
- [ ] Acceso denegado a USER al generar reporte

### Parte 5: Sesiones

- [ ] Información completa de sesión (ID, timestamp, usuario)
- [ ] Logout exitoso
- [ ] Acceso denegado después de logout
- [ ] Tiempo de sesión activa

### Parte 6: Criptografía

- [ ] Comparación BCrypt débil (4 rondas) vs fuerte (12 rondas)
- [ ] Tiempos de procesamiento
- [ ] Factor de incremento calculado
- [ ] Análisis de componentes del hash

---

## 📊 Matriz de Pruebas de Roles vs Operaciones

| Operación      | ADMIN | MANAGER | USER |
| -------------- | ----- | ------- | ---- |
| product:create | ✓     | ✓       | ✗    |
| product:read   | ✓     | ✓       | ✓    |
| product:update | ✓     | ✓       | ✗    |
| product:delete | ✓     | ✓       | ✗    |
| user:manage    | ✓     | ✗       | ✗    |
| report:view    | ✓     | ✓       | ✗    |

---

## 🔍 Verificaciones de Base de Datos

Para verificar la estructura de la BD (opcional):

```sql
-- Conectarse a la BD H2
jdbc:h2:./data/shiro_app

-- Ver usuarios registrados
SELECT * FROM users;

-- Ver roles asignados
SELECT u.username, ur.role_name
FROM users u
JOIN user_roles ur ON u.id = ur.user_id;

-- Ver permisos por rol
SELECT r.role_name, rp.permission_name
FROM roles r
JOIN role_permissions rp ON r.role_name = rp.role_name
ORDER BY r.role_name, rp.permission_name;
```

---

## ✅ Criterios de Aceptación

### Parte 1: CRUD

- [x] CRUD completo funcional
- [x] Operaciones persistentes en BD
- [x] Manejo de errores apropiado

### Parte 2: Shiro

- [x] SecurityManager configurado
- [x] JdbcRealm implementado
- [x] Conexión a BD establecida

### Parte 3: Autenticación

- [x] Subject.login() implementado
- [x] BCrypt con 12 rondas
- [x] Usuarios almacenados en BD
- [x] Evidencias de login exitoso/fallido

### Parte 4: Autorización

- [x] 3 roles definidos (ADMIN, MANAGER, USER)
- [x] 6 permisos definidos
- [x] Control de acceso por permisos
- [x] Evidencias de accesos denegados

### Parte 5: Sesiones

- [x] Sesión generada al login
- [x] ID, timestamp y usuario mostrados
- [x] Logout implementado
- [x] Verificación post-logout

### Parte 6: Criptografía

- [x] Parámetros de hash configurables
- [x] Comparación débil vs fuerte
- [x] Análisis de tiempos
- [x] Documentación de diferencias
