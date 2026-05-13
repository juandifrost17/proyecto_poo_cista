# CISTA — Billetera Virtual

> Sistema de billetera virtual desarrollado en Java con interfaz gráfica en JavaFX y modo de consola.

---

## Descripción

CISTA es una aplicación de billetera virtual que permite a los usuarios gestionar sus finanzas personales mediante operaciones de depósito, retiro, transferencias entre cuentas y pago de servicios. El sistema resuelve la administración e historial de transacciones monetarias implementando un diseño en capas con persistencia de datos local y soporte para la carga masiva de información operada por administradores.

---

## Flujo del Proyecto

El sistema divide su flujo interno en capas de arquitectura con el objetivo de mantener una alta cohesión y un bajo acoplamiento:

* **Arranque y Enrutamiento:** La ejecución inicia a través de `FxApp` para la interfaz gráfica o `Main` para la interfaz de línea de comandos (CLI). La navegación entre pantallas de JavaFX es delegada a la clase `Navigator`, mientras que las dependencias globales se centralizan en `AppContext`.
* **Lógica de Negocio y Dominio:** Las operaciones se ejecutan sobre entidades centrales como `Usuario`, `CuentaBilletera` y `Servicio`. Los movimientos monetarios heredan de la clase base abstracta `Transaccion` (`Deposito`, `Retiro`, `Transferencia` y `PagoServicio`), aplicando un contrato común mediante el método `ejecutar()` para afectar los saldos.
* **Validación:** Toda entrada de datos pasa por la clase `Validador`, la cual centraliza el control de reglas de negocio (formatos de cédula, alias, montos positivos y mayoría de edad) y lanza excepciones específicas de dominio ante inconsistencias.
* **Controladores de Casos de Uso:** Las acciones del sistema se orquestan mediante `ModoUsuario` (operaciones de clientes finales) y `ModoAdmin` (supervisión global y carga masiva).

---

## Módulos Principales

* **Autenticación y Registro:** Creación de usuarios con validación estricta de credenciales e inicio de sesión segmentado para roles de usuario y administrador.
* **Módulo de Transacciones:** Gestión de saldos mediante abonos y débitos para depósitos, retiros, transferencias hacia otros alias y pagos de servicios predefinidos.
* **Módulo de Historial y Auditoría:** Consulta de movimientos financieros filtrados por usuario activo o listados de manera global para la administración.
* **Módulo de Importación Masiva:** Integración con archivos Excel (`.xlsx`) mediante `ImportadorExcelBilletera` y `LectorCeldasExcel` para poblar masivamente los catálogos de usuarios y servicios en el sistema.
* **Notificaciones:** Emisión de confirmaciones y alertas de negocio desacopladas a través de la interfaz `Notificador`.

---

## Stack Tecnológico

* **Lenguaje:** Java (Release 21).
* **Interfaz Gráfica:** JavaFX 25.0.1 (`javafx-controls`, `javafx-fxml`).
* **Lectura de Archivos Excel:** Apache POI 5.2.5 (`poi-ooxml`).
* **Gestión de Logs:** Apache Log4j2 2.24.3 (`log4j-core`).
* **Construcción y Dependencias:** Maven (`maven-compiler-plugin` 3.12.1, `javafx-maven-plugin` 0.0.8, `exec-maven-plugin` 3.5.0).

---

## Ejecución del Proyecto

El proyecto está configurado para compilarse y ejecutarse mediante los plugins de Maven definidos en el archivo `pom.xml`.

Para iniciar la aplicación gráfica (JavaFX) a través de su clase principal `FxApp`:

```bash
mvn javafx:run

```

Para iniciar la versión de consola (CLI) a través de su clase principal `Main`:

```bash
mvn exec:java

```

---

## Integrantes

* Daniel Sebastián Gómez Villafuerte
* Karel Lázaro González Ruíz
* Juan Diego Sotomayor Jiménez
