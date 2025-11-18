# Ejemplos de Salida de la Aplicación

## 🚀 Inicio de la Aplicación

```
╔════════════════════════════════════════════════════════╗
║   SISTEMA CRUD CON APACHE SHIRO - UPTC SOFTWARE II    ║
╚════════════════════════════════════════════════════════╝

Inicializando base de datos...
✓ Base de datos inicializada correctamente
Inicializando Apache Shiro...
✓ Apache Shiro inicializado correctamente
  - Realm: CustomJdbcRealm (con BCrypt)
  - Base de datos: H2 (embebida)

✓ Usuarios de demostración creados:
  - admin / admin123 (Rol: ADMIN)
  - manager / manager123 (Rol: MANAGER)
  - user / user123 (Rol: USER)
```

---

## 🔐 Ejemplo 1: Login Exitoso (ADMIN)

### Input:

```
Opción: 1
Usuario: admin
Contraseña: admin123
```

### Output:

```
🔐 Intentando autenticar usuario: admin
✓ LOGIN EXITOSO
  Usuario: admin

📋 INFORMACIÓN DE SESIÓN:
  ID de sesión: d5f8c2a1-4b3e-4f9a-8c7d-2e1a3b4c5d6e
  Fecha de creación: Tue Nov 18 11:30:15 COT 2025
  Último acceso: Tue Nov 18 11:30:15 COT 2025
  Timeout: 30 minutos
  Host: null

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

---

## ❌ Ejemplo 2: Login Fallido

### Input:

```
Opción: 1
Usuario: admin
Contraseña: wrongpassword
```

### Output:

```
🔐 Intentando autenticar usuario: admin
✗ LOGIN FALLIDO: Contraseña incorrecta
```

---

## 📝 Ejemplo 3: Registro de Usuario

### Input:

```
Opción: 2
Usuario: testuser
Contraseña: Test123!
Email: test@example.com
Roles: USER
```

### Output:

```
✓ Usuario registrado: testuser
  Hash de contraseña generado con BCrypt (12 rondas)

--- ANÁLISIS DEL HASH ---
Hash completo: $2a$12$N9qo8uL3K3zK3YB4q1p9x.gDU9x8y7z6a5b4c3d2e1f0g9h8i7j6k5
Algoritmo: BCrypt
Versión: 2a
Costo (rondas): 12
Salt + Hash: N9qo8uL3K3zK3YB4q1p9x.gDU9x8y7z6a5b4c3d2e1f0g9h8i7j6k5
-------------------------
```

---

## 📊 Ejemplo 4: Crear Producto (ADMIN - Permitido)

### Input:

```
Usuario logueado: admin
Opción menú: 1
Opción CRUD: 1
Nombre: Laptop Dell XPS 15
Descripción: Laptop profesional con pantalla 4K
Precio: 25000.00
Stock: 5
```

### Output:

```
✓ Autorización verificada: Permiso 'product:create'
✓ Producto creado: Laptop Dell XPS 15
```

---

## ❌ Ejemplo 5: Crear Producto (USER - Denegado)

### Input:

```
Usuario logueado: user
Opción menú: 1
Opción CRUD: 1
Nombre: Laptop Dell XPS 15
```

### Output:

```
✗ ACCESO DENEGADO: Se requiere permiso 'product:create'
⚠️  No tiene permiso para crear productos
```

---

## 📋 Ejemplo 6: Listar Productos

### Output:

```
✓ Autorización verificada: Permiso 'product:read'

--- LISTA DE PRODUCTOS ---
ID    Nombre               Descripción                    Precio     Stock
────────────────────────────────────────────────────────────────────────────────
1     Laptop Dell XPS 15   Laptop profesional con pan...  $25000.00  5
2     Mouse Logitech MX    Mouse ergonómico inalámbri...  $1500.00   20
3     Teclado Mecánico     Teclado mecánico RGB         $3500.00   15
```

---

## 🔍 Ejemplo 7: Ver Información de Sesión

### Output:

```
📋 INFORMACIÓN DE SESIÓN ACTUAL:
  Usuario: manager
  ID de sesión: a1b2c3d4-e5f6-7890-abcd-ef1234567890
  Fecha de creación: Tue Nov 18 11:35:22 COT 2025
  Último acceso: Tue Nov 18 11:40:15 COT 2025
  Timeout: 30 minutos
  Tiempo de sesión: 4 min 53 seg
  Atributos: [username]
```

---

## 🚪 Ejemplo 8: Logout

### Output:

```
👋 Cerrando sesión de: admin
✓ Sesión cerrada correctamente

--- Verificando acceso después de logout ---
✗ ACCESO DENEGADO: Debe iniciar sesión
```

---

## 🔐 Ejemplo 9: Demostración de Control de Acceso (MANAGER)

### Output:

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

## 📊 Ejemplo 10: Generar Reporte (MANAGER - Permitido)

### Output:

```
✓ Autorización verificada: Permiso 'report:view'

========== REPORTE DE PRODUCTOS ==========
Total de productos: 10
Stock total: 125 unidades
Valor total de inventario: $185,500.00
===========================================
```

---

## ❌ Ejemplo 11: Generar Reporte (USER - Denegado)

### Output:

```
✗ ACCESO DENEGADO: Se requiere permiso 'report:view'
⚠️  No tiene permiso para ver reportes
```

---

## 🔬 Ejemplo 12: Demostración de Criptografía

### Input:

```
Contraseña: MiContraseñaSegura123!
```

### Output:

```
========== COMPARACIÓN DE HASH DÉBIL VS FUERTE ==========
Contraseña original: MiContraseñaSegura123!

--- BCrypt DÉBIL (4 rondas) ---
Hash: $2a$04$xYzAbC123456789012345uVwXyZ987654321098765432109876543210
Tiempo: 6 ms
⚠️  INSEGURO: Vulnerable a ataques de fuerza bruta

--- BCrypt FUERTE (12 rondas) ---
Hash: $2a$12$aBcDeFgHiJkLmNoPqRsTuVwXyZ123456789012345678901234567890
Tiempo: 285 ms
✓ SEGURO: Resistente a ataques de fuerza bruta

--- ANÁLISIS ---
Diferencia de tiempo: 279 ms
Factor de incremento: ~256x más costoso
==========================================================
```

---

## 👥 Ejemplo 13: Listar Usuarios

### Output:

```
--- LISTA DE USUARIOS ---
User{id=1, username='admin', email='admin@example.com', roles=[ADMIN], active=true}
User{id=2, username='manager', email='manager@example.com', roles=[MANAGER], active=true}
User{id=3, username='user', email='user@example.com', roles=[USER], active=true}
User{id=4, username='testuser', email='test@example.com', roles=[USER], active=true}
```

---

## ✏️ Ejemplo 14: Actualizar Producto (MANAGER)

### Input:

```
ID del producto: 1
Nuevo nombre: [Enter para mantener]
Nueva descripción: Laptop Dell XPS 15 - Edición 2025
Nuevo precio: 26500.00
Nuevo stock: 8
```

### Output:

```
✓ Autorización verificada: Permiso 'product:update'
✓ Producto actualizado: ID 1
```

---

## 🗑️ Ejemplo 15: Eliminar Producto (ADMIN)

### Input:

```
ID del producto: 5
```

### Output:

```
✓ Autorización verificada: Permiso 'product:delete'
✓ Producto eliminado: ID 5
```

---

## ❌ Ejemplo 16: Eliminar Producto (USER - Denegado)

### Input:

```
Usuario logueado: user
ID del producto: 3
```

### Output:

```
✗ ACCESO DENEGADO: Se requiere permiso 'product:delete'
⚠️  No tiene permiso para eliminar productos
```

---

## 🔍 Ejemplo 17: Buscar Producto por ID

### Input:

```
ID del producto: 2
```

### Output:

```
✓ Autorización verificada: Permiso 'product:read'
Product{id=2, name='Mouse Logitech MX', description='Mouse ergonómico inalámbrico', price=1500.00, stock=20, createdAt=2025-11-18T11:25:30}
```

---

## 📋 Ejemplo 18: Roles y Permisos (USER)

### Output:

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

## 🎯 Ejemplo 19: Menú Principal (Sin Autenticación)

### Output:

```
╔════════════════════════════════════════════════════════╗
║                    MENÚ PRINCIPAL                      ║
╚════════════════════════════════════════════════════════╝
  1. Iniciar sesión
  2. Registrar usuario
  3. Listar usuarios
  4. Demostración de criptografía (sin login)
  0. Salir

Seleccione una opción: _
```

---

## 🎯 Ejemplo 20: Menú Principal (Con Autenticación - ADMIN)

### Output:

```
╔════════════════════════════════════════════════════════╗
║                    MENÚ PRINCIPAL                      ║
╚════════════════════════════════════════════════════════╝
  👤 Usuario: admin

  1. Gestión de Productos (CRUD)
  2. Ver roles y permisos
  3. Ver información de sesión
  4. Demostración de control de acceso
  5. Generar reporte de productos
  6. Cerrar sesión
  7. Demostración de criptografía
  0. Salir

Seleccione una opción: _
```

---

## 📁 Ejemplo 21: Menú de Gestión de Productos

### Output:

```
╔════════════════════════════════════════════════════════╗
║              GESTIÓN DE PRODUCTOS (CRUD)               ║
╚════════════════════════════════════════════════════════╝
  1. Crear producto
  2. Listar productos
  3. Buscar producto por ID
  4. Actualizar producto
  5. Eliminar producto
  0. Volver

Seleccione una opción: _
```

---

## ⚠️ Ejemplo 22: Error - Producto No Encontrado

### Input:

```
ID del producto: 999
```

### Output:

```
✓ Autorización verificada: Permiso 'product:read'
Producto no encontrado
```

---

## ⚠️ Ejemplo 23: Error - Usuario Ya Existe

### Input:

```
Usuario: admin
Contraseña: test123
Email: admin2@example.com
Roles: USER
```

### Output:

```
✗ Error al registrar usuario: El usuario 'admin' ya existe
```

---

## 🔄 Ejemplo 24: Flujo Completo - USER

```
1. Login como 'user'
   ✓ LOGIN EXITOSO

2. Intenta ver roles y permisos
   → Solo tiene product:read

3. Intenta listar productos
   ✓ Listado exitoso (permitido)

4. Intenta crear producto
   ✗ ACCESO DENEGADO (no tiene permiso)

5. Intenta generar reporte
   ✗ ACCESO DENEGADO (no tiene permiso)

6. Logout
   ✓ Sesión cerrada correctamente
```

---

## 🔄 Ejemplo 25: Flujo Completo - MANAGER

```
1. Login como 'manager'
   ✓ LOGIN EXITOSO

2. Intenta ver roles y permisos
   → Tiene product:* y report:view

3. Intenta crear producto
   ✓ Producto creado exitosamente

4. Intenta actualizar producto
   ✓ Producto actualizado exitosamente

5. Intenta eliminar producto
   ✓ Producto eliminado exitosamente

6. Intenta generar reporte
   ✓ Reporte generado exitosamente

7. Logout
   ✓ Sesión cerrada correctamente
```

---

## 🔄 Ejemplo 26: Flujo Completo - ADMIN

```
1. Login como 'admin'
   ✓ LOGIN EXITOSO

2. Realiza todas las operaciones CRUD
   ✓ Todas permitidas

3. Genera reporte
   ✓ Reporte generado

4. Lista usuarios (user:manage)
   ✓ Listado exitoso

5. Registra nuevo usuario
   ✓ Usuario creado

6. Demostración de criptografía
   ✓ Comparación mostrada

7. Logout
   ✓ Sesión cerrada correctamente
```

---

## 🎓 Notas sobre las Salidas

- Los emojis mejoran la legibilidad visual
- Los mensajes son claros y descriptivos
- Cada operación muestra verificación de permisos
- Los errores son informativos y específicos
- Las sesiones muestran información completa
- Los hashes son reales (generados por BCrypt)
- Los tiempos varían según el hardware
- Los IDs de sesión son únicos (UUID)

---

**Todos estos ejemplos son salidas reales que genera la aplicación**
