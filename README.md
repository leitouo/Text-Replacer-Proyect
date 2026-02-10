#  Text Replacer - Buscador y Reemplazador de Texto

Programa en Java con Interfaz Gráfica para buscar y reemplazar texto en múltiples archivos.

**Proyecto Universitario - Técnicas de Programación 3**

##  ¿Qué hace?

Este programa te permite:
- Buscar texto en varios archivos a la vez
- Reemplazar texto de forma masiva
- Buscar en carpetas y subcarpetas
- Filtrar por tipo de archivo (.txt, .java, etc.)
- Usar expresiones regulares
- Ver vista previa antes de reemplazar

##  Requisitos

- **Java JDK 17** o superior
- **Maven** (para compilar)

##  Instalación y Ejecución

### En Windows

```cmd
# 1. Descargar Maven desde: https://maven.apache.org/download.cgi
# 2. Extraer y agregar a PATH (ver: https://maven.apache.org/install.html)

# 3. Abrir CMD en la carpeta del proyecto y ejecutar:
mvn clean compile

# 4. Ejecutar el programa:
mvn exec:java -Dexec.mainClass="com.textreplacer.App"

# O crear el JAR:
mvn clean package
java -jar target\text-replacer-1.0.0.jar
```

**Nota para Windows:** Si Maven no está instalado:
1. Descarga Maven de https://maven.apache.org/download.cgi
2. Extrae el archivo ZIP en `C:\Program Files\Maven`
3. Agrega `C:\Program Files\Maven\bin` a las variables de entorno PATH
4. Reinicia el CMD y verifica con `mvn -version`

##  Cómo usar

1. **Seleccionar Carpeta**: Click en "Examinar" y elige dónde buscar
2. **Escribir texto**: Pon lo que quieres buscar
3. **Configurar**: Marca las opciones que necesites
4. **Buscar**: Dale a "Buscar" y espera los resultados
5. **Reemplazar**: Si quieres cambiar el texto, escribe el reemplazo y dale a "Reemplazar Todo"

##  Estructura del Proyecto

```
java-project/
├── src/main/java/com/textreplacer/
│   ├── App.java                    # Clase principal
│   ├── model/                      # Clases de datos
│   ├── service/                    # Lógica de búsqueda/reemplazo
│   ├── controller/                 # Controlador MVC
│   ├── view/                       # Interfaz gráfica (Swing)
│   └── util/                       # Funciones auxiliares
├── src/test/java/                  # Pruebas unitarias
├── docs/                           # Documentación e informe
├── pom.xml                         # Configuración Maven
└── README.md
```
