# Monitor de Red

Aplicación de consola en Java que descubre los equipos conectados a tu red local, obtiene su dirección MAC y guarda un registro de cada uno en una base de datos.

Es un proyecto de aprendizaje sobre redes, Java y seguridad, pensado para casas y negocios pequeños.

> Escanea solo redes propias o en las que tengas autorización.

## Funcionalidades

- Detecta automáticamente la interfaz de red y la subred.
- Escanea las direcciones IP de la red de forma concurrente, con hilos virtuales.
- Obtiene la dirección MAC de cada equipo mediante ARP.
- Reconoce por su MAC un equipo ya registrado, aunque cambie de IP, y actualiza su IP y su fecha de detección.
- Permite poner un sobrenombre a cada equipo, buscarlo por id y listarlos en orden.
- Funciona con base de datos o solo en memoria.
- Registra los errores y avisos en un archivo de log.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 24 | Lenguaje |
| Maven | Dependencias, compilación y ejecución |
| pcap4j | Envío y captura de paquetes ARP |
| MySQL / MariaDB y JDBC | Persistencia |
| SLF4J y Logback | Logs |

## Requisitos

- **JDK 24** o superior.
- **Maven**, disponible en la terminal (`mvn -version`).
- **Npcap** en Windows ([npcap.com](https://npcap.com)) o **libpcap** en Linux.
- **MySQL o MariaDB**, solo para el modo con base de datos. Sirve el que trae XAMPP.

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/ymsprogramer/monitor-red-java.git
cd monitor-red-java
```

### 2. Crear la base de datos

Si solo vas a usar el modo sin base de datos, salta al paso 4.

Con MySQL encendido, ejecuta esto en phpMyAdmin (pestaña **SQL**) o en tu cliente de MySQL:

```sql
CREATE DATABASE IF NOT EXISTS monitor;
USE monitor;

CREATE TABLE dispositivos (
    id              INT          NOT NULL,
    ip              VARCHAR(25)  NOT NULL,
    mac             VARCHAR(17)  NOT NULL UNIQUE,
    fecha_deteccion DATETIME     NOT NULL,
    sobrenombre     VARCHAR(50)  NULL,
    PRIMARY KEY (id)
);
```

### 3. Configurar la conexión

Ajusta `USUARIO` y `PASSWORD` a los de tu MySQL en:

```
src/main/java/com/bodega/monitorv1/configuracion/ConexionBD.java
```


### 4. Ejecutar

```bash
mvn compile exec:java
```

No hace falta indicar la clase principal: ya está configurada en el `pom.xml`. La primera vez, Maven descarga las dependencias automáticamente, así que necesitas conexión a internet.

También puedes abrir el proyecto en NetBeans y pulsar **Run** (`F6`).

> La captura de paquetes puede requerir permisos de administrador, según cómo esté instalado Npcap. En Linux suele hacer falta ejecutarlo como `root`.

## Uso

Al iniciar, elige si quieres trabajar con base de datos o sin ella. El orden recomendado con base de datos es:

1. **Opción 1:** escanear las IP.
2. **Opción 2:** escanear las MAC.
3. **Opción 6:** guardar los cambios en la base de datos.

Repite los tres pasos, en ese orden, cada vez que quieras actualizar el registro.

Ejemplo de listado (opción 7):

```
ID: 1 | IP: 192.168.1.1 | FECHA 08/12/2026 20:45:34 | NOMBRE Router
ID: 2 | IP: 192.168.1.2 | FECHA 08/12/2026 20:45:34 | NOMBRE null
ID: 6 | IP: 192.168.1.6 | FECHA 08/12/2026 20:17:20 | NOMBRE Televisor
```

Los equipos de los que no se obtiene la MAC se ven durante la ejecución, pero no se guardan en la base de datos.

## Logs

Se guardan en la carpeta del usuario, en `.monitor/logs/monitor.log`, y no aparecen en la consola. Los archivos se rotan por día y por tamaño, y se conservan 7 días.

Para verlos en vivo:

```powershell
# Windows (PowerShell)
Get-Content "$env:USERPROFILE\.monitor\logs\monitor.log" -Wait -Tail 20
```

```bash
# Linux
tail -f ~/.monitor/logs/monitor.log
```

La configuración está en `src/main/resources/logback.xml`.

## Estructura del proyecto

```
src/main/
├── java/com/bodega/monitorv1/
│   ├── Monitorv1.java      Punto de entrada y menús
│   ├── Controlador/        Acciones del menú
│   ├── configuracion/      Red, conexión a la BD y cambios pendientes
│   ├── modelos/            Dispositivo
│   ├── persintencia/       Acceso a la base de datos
│   ├── repository/         Dispositivos en memoria
│   └── servicio/           Escaneo de IP y de MAC
└── resources/
    └── logback.xml         Configuración de los logs
```

## Limitaciones actuales

- Solo funciona en redes IPv4 con máscara `/24` (`255.255.255.0`).
- Usa la primera interfaz de red válida que encuentra, que podría ser la de una máquina virtual o una VPN.
- Los equipos que no responden al escaneo de IP no se detectan.

## Próximos pasos

- [ ] Base de datos embebida (SQLite), para no tener que instalar MySQL.
- [ ] Identificador único (UUID) para cada dispositivo.
- [ ] Pruebas unitarias con JUnit.
- [ ] Distribución más sencilla, sin depender de Maven.
- [ ] Servidor con Spring Boot y API.
- [ ] Agentes que envíen métricas al servidor.

## Autor

Desarrollado por Yordin Puello.
