# Sistema Bancario — Programación Avanzada

Sistema bancario en Java que implementa la base de datos `sistemabancario` y aplica
el principio SOLID **LSP (Liskov Substitution Principle / Principio de Sustitución de Liskov)**.

## Estructura del proyecto

```
sistemabancario/
├── sistemabancario.sql                  Script de la base de datos (MySQL)
└── src/com/uda/sistemabancario/
    ├── Main.java                        Demo ejecutable (muestra LSP)
    ├── model/
    │   ├── Cliente.java                 -> tabla Cliente
    │   ├── Cuenta.java                  Clase base abstracta -> tabla Cuenta
    │   ├── CajaAhorro.java              Subclase (implementa Retirable)
    │   ├── PlazoFijo.java               Subclase (implementa GeneraInteres)
    │   ├── Transaccion.java             -> tabla Transaccion
    │   ├── Retirable.java               Interfaz: capacidad de retirar
    │   ├── GeneraInteres.java           Interfaz: capacidad de generar interes
    │   └── enums/
    │       ├── TipoCuenta.java          ENUM('CAJA_AHORRO','PLAZO_FIJO')
    │       └── TipoMovimiento.java      ENUM('DEPOSITO','RETIRO','INTERES')
    ├── db/
    │   └── ConexionBD.java              Conexion JDBC a la base
    ├── dao/
    │   ├── ClienteDAO.java              CRUD tabla Cliente
    │   ├── CuentaDAO.java               CRUD tabla Cuenta (mapeo polimorfico)
    │   └── TransaccionDAO.java          CRUD tabla Transaccion
    └── service/
        └── BancoService.java           Logica de negocio (deposito/retiro/interes)
```

## Cómo se aplica LSP

> **LSP:** un objeto de una subclase debe poder usarse en cualquier lugar donde se
> espera la clase base, sin romper el comportamiento del programa.

El caso típico de violación en un banco es poner `retirar()` en la clase base `Cuenta`.
Como un **Plazo Fijo no permite retiros** antes del vencimiento, tendría que sobrescribir
el método lanzando una excepción ("operación no soportada"). Eso rompe LSP: un `PlazoFijo`
dejaría de ser un sustituto válido de `Cuenta`.

**Solución aplicada en este proyecto:**

- En la clase base `Cuenta` solo van las operaciones que **todas** las cuentas cumplen:
  `depositar()` y `consultarSaldo()`.
- La capacidad de retirar se modela en la interfaz `Retirable`, que **solo** implementa
  `CajaAhorro`.
- La capacidad de generar interés se modela en la interfaz `GeneraInteres`, que **solo**
  implementa `PlazoFijo`.

Resultado: cualquier `Cuenta` (sea `CajaAhorro` o `PlazoFijo`) responde correctamente a
todo lo declarado en `Cuenta` → **sustitución total, sin excepciones inesperadas**. Pedir
un retiro a un `PlazoFijo` ni siquiera compila, así que el error se detecta en tiempo de
compilación y no en ejecución.

## Cómo ejecutar la demo (sin base de datos)

```bash
cd sistemabancario
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out com.uda.sistemabancario.Main
```

## Cómo conectar a la base de datos real (MySQL)

1. Ejecutar `sistemabancario.sql` en MySQL para crear la base y las tablas.
2. Descargar el driver `mysql-connector-j` (JAR) y agregarlo al classpath.
3. Ajustar usuario/clave en `db/ConexionBD.java`.
4. Compilar y ejecutar incluyendo el JAR del driver en el classpath:

```bash
javac -encoding UTF-8 -cp "lib/mysql-connector-j.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j.jar" com.uda.sistemabancario.Main
```
