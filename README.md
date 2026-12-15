<img width="488" height="157" alt="68747470733a2f2f7777772e64756f632e636c2f77702d636f6e74656e742f75706c6f6164732f323032322f30392f6c6f676f2d302e706e67" src="https://github.com/user-attachments/assets/cc7d8601-888f-4797-a14e-ebe95c2c92b9" />

# 🐾 Clínica Veterinaria Patitas 🐾

Aplicación de escritorio en Java con JavaFX para registrar las atenciones de las mascotas de una clínica (consultas, vacunaciones y cirugías), calcular su costo y próximo control, y seguir su estado hasta el pago. Los datos se guardan en MySQL.

## Requisitos

- JDK 21 instalado.
- XAMPP con MySQL.
- IntelliJ IDEA o Maven.

## Instalación y ejecución

1. Encender MySQL en XAMPP.
2. Ejecutar `scripts/veterinaria_mysql.sql` en phpMyAdmin (crea la base `veterinaria_patitas` con datos de prueba).
3. Revisar usuario y clave en `conexion/ConexionBD.java` (por defecto `root` sin clave).
4. Ejecutar la clase `cl.duoc.veterinaria.Launcher` en IntelliJ, o con Maven:

```bash
mvn clean javafx:run
```
## Arquitectura

Patrón MVC con DAO y Repository:

```
Vista (FXML) → Controlador → Repository → DAO → ConexionBD → MySQL
```
## Estructura del proyecto

```
VeterinariaPatitas/
├── pom.xml                       
├── scripts/
│   └── veterinaria_mysql.sql            Script de la base de datos
└── src/main/
    ├── java/cl/duoc/veterinaria/
    │   ├── Launcher.java                Punto de entrada (main)
    │   ├── App.java                     Carga la ventana principal
    │   ├── model/
    │   │   ├── Atencion.java            Clase abstracta
    │   │   ├── Consulta.java
    │   │   ├── Vacunacion.java
    │   │   ├── Cirugia.java
    │   │   ├── ConSeguimiento.java      Interfaz
    │   │   └── Mascota.java
    │   ├── dao/
    │   │   ├── AtencionDAO.java         Interfaz
    │   │   ├── AtencionDAOImpl.java
    │   │   ├── MascotaDAO.java          Interfaz
    │   │   ├── MascotaDAOImpl.java
    │   │   └── PersistenciaException.java
    │   ├── repository/
    │   │   ├── AtencionRepository.java
    │   │   └── MascotaRepository.java
    │   ├── conexion/
    │   │   └── ConexionBD.java
    │   └── controller/
    │       ├── MainController.java
    │       ├── AtencionFormController.java
    │       └── MascotaFormController.java
    └── resources/cl/duoc/veterinaria/view/
        ├── main-view.fxml               Ventana principal
        ├── atencion-form.fxml           Nueva / Editar atención
        └── mascota-form.fxml            Nueva mascota
```


## Autores

- Nombre Robert Molina
- Nombre Francisca Rojas
