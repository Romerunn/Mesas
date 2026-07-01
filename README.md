# Gestor de Mesas 🎱

Este es un sistema de escritorio para la administración de mesas de juegos (Pool, Tres Bandas, Ping Pong y Libre) con gestión de sesiones, cronómetro en tiempo real, tarifas fraccionadas (diurna/nocturna) y catálogo de consumo de bebidas y aperitivos. Está construido usando **JavaFX** y una base de datos local **SQLite**.

## Requisitos Previos 📋

Antes de compilar y ejecutar el proyecto, asegúrate de tener instalado:
* **Java Development Kit (JDK) 25** (o la versión correspondiente especificada en el `pom.xml`).
* **Apache Maven** (para la gestión de dependencias y construcción).

## Instrucciones para el Equipo 🚀

### 1. Clonar el repositorio
```bash
git clone <URL_DEL_REPOSITORIO>
cd Mesas
```

### 2. Compilar el proyecto
Para descargar las dependencias de JavaFX y SQLite y compilar las clases:
```bash
mvn compile
```

### 3. Ejecutar la aplicación
Para iniciar la aplicación gráfica directamente desde Maven:
```bash
mvn javafx:run
```

---

## Estructura de la Base de Datos 🗄️

El proyecto utiliza **SQLite** para el almacenamiento de datos.
* Al arrancar por primera vez, la aplicación creará de forma automática el archivo `gestormesas.db` en el directorio raíz.
* La inicialización de las tablas se realiza mediante el script SQL ubicado en `src/main/resources/esquema_inicial.sql`.
* **Nota importante**: El archivo `gestormesas.db` está incluido en el `.gitignore`, por lo que cada miembro del equipo tendrá su base de datos local propia para hacer pruebas independientes sin sobreescribir los datos de los demás.

---

## Características de la Arquitectura 🏗️

* **Patrón DAO (Data Access Object)**: El acceso a base de datos está desacoplado mediante interfaces DAO (`MesaDAO`) e implementaciones (`MesaDAOImpl`) en el paquete `mesas.basededatos`.
* **Servicios Singleton**: El control del negocio de sesiones, cobros y cronómetros se centraliza en `ServicioMesa` y `ServicioProducto` en el paquete `mesas.servicios`.
* **Patrón MVC (Model-View-Controller)**: Las interfaces se diseñan en FXML (`src/main/resources/ui/`) y son controladas en el paquete `mesas.ui`.
