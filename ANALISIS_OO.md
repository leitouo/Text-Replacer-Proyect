# Análisis y Diseño Orientado a Objetos
## Proyecto: Buscador y Reemplazador de Texto en Múltiples Archivos

**Asignatura:** Técnicas de Programación 3  
**Universidad:** UNEG  
**Estudiante:** Leonel Flores y Jonaglhys Tarrido  
**Fecha:** 3 de Enero de 2026  
**Entrega:** 9 de Febrero de 2026

---

## 1. Descripción del Problema

### 1.1 Contexto

En el desarrollo de software y la gestión de proyectos, es común necesitar buscar y reemplazar texto en múltiples archivos de forma eficiente. Las herramientas básicas de edición de texto no permiten realizar estas operaciones de manera masiva y controlada.

### 1.2 Requerimientos Funcionales

El sistema debe permitir:

1. **RF-01**: Seleccionar un directorio de trabajo mediante interfaz gráfica
2. **RF-02**: Buscar una cadena de texto en todos los archivos del directorio seleccionado
3. **RF-03**: Reemplazar la cadena encontrada por otra cadena especificada
4. **RF-04**: Realizar búsquedas recursivas en subdirectorios
5. **RF-05**: Filtrar archivos por extensión (txt, java, xml, etc.)
6. **RF-06**: Mostrar vista previa de los cambios antes de aplicarlos
7. **RF-07**: Configurar opciones de búsqueda:
   - Sensibilidad a mayúsculas/minúsculas
   - Uso de expresiones regulares
   - Búsqueda recursiva
8. **RF-08**: Crear copias de seguridad antes de modificar archivos
9. **RF-09**: Mostrar resultados en una tabla ordenable
10. **RF-10**: Exportar resultados de búsqueda

### 1.3 Requerimientos No Funcionales

- **RNF-01**: Interfaz gráfica intuitiva y amigable (Swing)
- **RNF-02**: Documentación completa con JavaDoc
- **RNF-03**: Arquitectura MVC para separación de responsabilidades
- **RNF-04**: Manejo de errores robusto
- **RNF-05**: Operaciones asíncronas para no bloquear la interfaz

---

## 2. Análisis Orientado a Objetos

### 2.1 Identificación de Clases

#### Clases del Modelo (Entidades)

1. **SearchResult**
   - **Responsabilidad**: Representar un resultado individual de búsqueda
   - **Atributos**:
     - `file: File` - Archivo donde se encontró la coincidencia
     - `lineNumber: int` - Número de línea
     - `lineContent: String` - Contenido de la línea
     - `startIndex: int` - Índice de inicio de la coincidencia
     - `endIndex: int` - Índice de fin de la coincidencia
   - **Métodos**:
     - `getFile(): File`
     - `getLineNumber(): int`
     - `getLineContent(): String`
     - `getMatchedText(): String`
     - `toString(): String`

2. **SearchOptions**
   - **Responsabilidad**: Configurar las opciones de búsqueda
   - **Atributos**:
     - `caseSensitive: boolean` - Sensible a mayúsculas
     - `useRegex: boolean` - Usar expresiones regulares
     - `recursive: boolean` - Buscar en subdirectorios
     - `fileExtensions: Set<String>` - Extensiones permitidas
   - **Métodos**:
     - `isCaseSensitive(): boolean`
     - `isUseRegex(): boolean`
     - `isRecursive(): boolean`
     - `getFileExtensions(): Set<String>`
     - Patrón Builder para construcción

3. **ReplaceResult**
   - **Responsabilidad**: Representar el resultado de una operación de reemplazo
   - **Atributos**:
     - `file: File` - Archivo modificado
     - `replacementCount: int` - Número de reemplazos
     - `success: boolean` - Éxito de la operación
     - `errorMessage: String` - Mensaje de error si falló
   - **Métodos**:
     - `getFile(): File`
     - `getReplacementCount(): int`
     - `isSuccess(): boolean`
     - `getErrorMessage(): String`

#### Clases de Servicio (Lógica de Negocio)

4. **FileSearcher**
   - **Responsabilidad**: Buscar texto en archivos
   - **Atributos**:
     - `options: SearchOptions` - Opciones de búsqueda
     - `progressListener: ProgressListener` - Listener de progreso
   - **Métodos**:
     - `search(directory: File, searchText: String): List<SearchResult>`
     - `searchInFile(file: File, pattern: Pattern): List<SearchResult>`
     - `cancel(): void`

5. **TextReplacer**
   - **Responsabilidad**: Reemplazar texto en archivos
   - **Atributos**:
     - `options: SearchOptions` - Opciones de búsqueda
     - `createBackup: boolean` - Crear respaldo
   - **Métodos**:
     - `replace(file: File, searchText: String, replaceText: String): ReplaceResult`
     - `replaceAll(results: List<SearchResult>, replaceText: String): List<ReplaceResult>`
     - `createBackup(file: File): boolean`

6. **FileFilterService**
   - **Responsabilidad**: Filtrar archivos según criterios
   - **Atributos**:
     - `allowedExtensions: Set<String>` - Extensiones permitidas
   - **Métodos**:
     - `accept(file: File): boolean`
     - `isTextFile(file: File): boolean`
     - `isBinaryFile(file: File): boolean`

#### Clases de Controlador

7. **SearchController**
   - **Responsabilidad**: Coordinar vista y servicios
   - **Atributos**:
     - `searcher: FileSearcher` - Servicio de búsqueda
     - `replacer: TextReplacer` - Servicio de reemplazo
     - `view: MainFrame` - Vista principal
     - `currentWorker: SwingWorker` - Tarea en ejecución
   - **Métodos**:
     - `startSearch(directory: File, searchText: String): void`
     - `startReplace(replaceText: String): void`
     - `cancelOperation(): void`
     - `showPreview(): void`

#### Clases de Vista (GUI)

8. **MainFrame**
   - **Responsabilidad**: Ventana principal de la aplicación
   - **Componentes**:
     - `directoryPanel: DirectoryPanel`
     - `searchPanel: SearchPanel`
     - `optionsPanel: OptionsPanel`
     - `resultsPanel: ResultsPanel`
     - `menuBar: JMenuBar`
     - `statusBar: JLabel`
   - **Métodos**:
     - `showResults(results: List<SearchResult>): void`
     - `showProgress(percent: int): void`
     - `showMessage(message: String): void`

9. **DirectoryPanel**
   - **Responsabilidad**: Selección de directorio
   - **Componentes**:
     - `directoryField: JTextField`
     - `browseButton: JButton`
   - **Métodos**:
     - `getSelectedDirectory(): File`
     - `setDirectory(directory: File): void`

10. **SearchPanel**
    - **Responsabilidad**: Entrada de texto de búsqueda/reemplazo
    - **Componentes**:
      - `searchField: JTextField`
      - `replaceField: JTextField`
      - `searchButton: JButton`
      - `replaceButton: JButton`
    - **Métodos**:
      - `getSearchText(): String`
      - `getReplaceText(): String`

11. **OptionsPanel**
    - **Responsabilidad**: Configuración de opciones
    - **Componentes**:
      - `caseSensitiveCheckBox: JCheckBox`
      - `regexCheckBox: JCheckBox`
      - `recursiveCheckBox: JCheckBox`
      - `extensionsField: JTextField`
    - **Métodos**:
      - `getSearchOptions(): SearchOptions`
      - `reset(): void`

12. **ResultsPanel**
    - **Responsabilidad**: Mostrar resultados en tabla
    - **Componentes**:
      - `resultsTable: JTable`
      - `tableModel: DefaultTableModel`
    - **Métodos**:
      - `showResults(results: List<SearchResult>): void`
      - `clearResults(): void`
      - `exportResults(file: File): void`

13. **PreviewDialog**
    - **Responsabilidad**: Vista previa de cambios
    - **Componentes**:
      - `beforeTextArea: JTextArea`
      - `afterTextArea: JTextArea`
    - **Métodos**:
      - `showPreview(original: String, modified: String): void`

14. **AboutDialog**
    - **Responsabilidad**: Información del programa
    - **Métodos**:
      - `show(): void`

#### Clases de Utilidad

15. **FileUtils**
    - **Responsabilidad**: Operaciones con archivos
    - **Métodos estáticos**:
      - `readFile(file: File): String`
      - `writeFile(file: File, content: String): void`
      - `createBackup(file: File): File`
      - `isBinaryFile(file: File): boolean`

16. **StringUtils**
    - **Responsabilidad**: Operaciones con cadenas
    - **Métodos estáticos**:
      - `highlightMatches(text: String, pattern: Pattern): String`
      - `escapeRegex(text: String): String`
      - `truncate(text: String, maxLength: int): String`

### 2.2 Relaciones entre Clases

#### Asociación

- **SearchController** → **MainFrame**: El controlador conoce y actualiza la vista
- **MainFrame** → **DirectoryPanel, SearchPanel, OptionsPanel, ResultsPanel**: La ventana principal contiene estos paneles

#### Agregación

- **SearchController** ◇→ **FileSearcher**: El controlador usa el buscador
- **SearchController** ◇→ **TextReplacer**: El controlador usa el reemplazador
- **FileSearcher** ◇→ **SearchOptions**: El buscador usa opciones
- **TextReplacer** ◇→ **SearchOptions**: El reemplazador usa opciones

#### Composición

- **MainFrame** ◆→ **DirectoryPanel**: El panel de directorio es parte integral de MainFrame
- **MainFrame** ◆→ **SearchPanel**: El panel de búsqueda es parte integral de MainFrame
- **MainFrame** ◆→ **OptionsPanel**: El panel de opciones es parte integral de MainFrame
- **MainFrame** ◆→ **ResultsPanel**: El panel de resultados es parte integral de MainFrame

#### Dependencia

- **FileSearcher** ⇢ **SearchResult**: Crea instancias de SearchResult
- **TextReplacer** ⇢ **ReplaceResult**: Crea instancias de ReplaceResult
- **FileSearcher** ⇢ **FileFilterService**: Usa el servicio de filtrado
- **FileUtils** ⇢ **File**: Opera sobre archivos

---

## 3. Diagrama de Clases UML

```mermaid
classDiagram
    %% Clases del Modelo
    class SearchResult {
        -File file
        -int lineNumber
        -String lineContent
        -int startIndex
        -int endIndex
        +getFile() File
        +getLineNumber() int
        +getLineContent() String
        +getMatchedText() String
        +toString() String
    }
    
    class SearchOptions {
        -boolean caseSensitive
        -boolean useRegex
        -boolean recursive
        -Set~String~ fileExtensions
        +isCaseSensitive() boolean
        +isUseRegex() boolean
        +isRecursive() boolean
        +getFileExtensions() Set~String~
    }
    
    class ReplaceResult {
        -File file
        -int replacementCount
        -boolean success
        -String errorMessage
        +getFile() File
        +getReplacementCount() int
        +isSuccess() boolean
        +getErrorMessage() String
    }
    
    %% Servicios
    class FileSearcher {
        -SearchOptions options
        -ProgressListener progressListener
        +search(directory, searchText) List~SearchResult~
        +searchInFile(file, pattern) List~SearchResult~
        +cancel() void
    }
    
    class TextReplacer {
        -SearchOptions options
        -boolean createBackup
        +replace(file, searchText, replaceText) ReplaceResult
        +replaceAll(results, replaceText) List~ReplaceResult~
        +createBackup(file) boolean
    }
    
    class FileFilterService {
        -Set~String~ allowedExtensions
        +accept(file) boolean
        +isTextFile(file) boolean
        +isBinaryFile(file) boolean
    }
    
    %% Controlador
    class SearchController {
        -FileSearcher searcher
        -TextReplacer replacer
        -MainFrame view
        -SwingWorker currentWorker
        +startSearch(directory, searchText) void
        +startReplace(replaceText) void
        +cancelOperation() void
        +showPreview() void
    }
    
    %% Vista
    class MainFrame {
        -DirectoryPanel directoryPanel
        -SearchPanel searchPanel
        -OptionsPanel optionsPanel
        -ResultsPanel resultsPanel
        -JMenuBar menuBar
        -JLabel statusBar
        +showResults(results) void
        +showProgress(percent) void
        +showMessage(message) void
    }
    
    class DirectoryPanel {
        -JTextField directoryField
        -JButton browseButton
        +getSelectedDirectory() File
        +setDirectory(directory) void
    }
    
    class SearchPanel {
        -JTextField searchField
        -JTextField replaceField
        -JButton searchButton
        -JButton replaceButton
        +getSearchText() String
        +getReplaceText() String
    }
    
    class OptionsPanel {
        -JCheckBox caseSensitiveCheckBox
        -JCheckBox regexCheckBox
        -JCheckBox recursiveCheckBox
        -JTextField extensionsField
        +getSearchOptions() SearchOptions
        +reset() void
    }
    
    class ResultsPanel {
        -JTable resultsTable
        -DefaultTableModel tableModel
        +showResults(results) void
        +clearResults() void
        +exportResults(file) void
    }
    
    %% Utilidades
    class FileUtils {
        <<utility>>
        +readFile(file)$ String
        +writeFile(file, content)$ void
        +createBackup(file)$ File
        +isBinaryFile(file)$ boolean
    }
    
    class StringUtils {
        <<utility>>
        +highlightMatches(text, pattern)$ String
        +escapeRegex(text)$ String
        +truncate(text, maxLength)$ String
    }
    
    %% Relaciones
    FileSearcher --> SearchOptions : uses
    FileSearcher ..> SearchResult : creates
    FileSearcher --> FileFilterService : uses
    
    TextReplacer --> SearchOptions : uses
    TextReplacer ..> ReplaceResult : creates
    
    SearchController --> FileSearcher : aggregates
    SearchController --> TextReplacer : aggregates
    SearchController --> MainFrame : knows
    
    MainFrame *-- DirectoryPanel : contains
    MainFrame *-- SearchPanel : contains
    MainFrame *-- OptionsPanel : contains
    MainFrame *-- ResultsPanel : contains
    
    OptionsPanel ..> SearchOptions : creates
```

---

## 4. Casos de Uso

### 4.1 Actores

- **Usuario**: Persona que utiliza el sistema para buscar y reemplazar texto en archivos

### 4.2 Diagrama de Casos de Uso

```mermaid
graph TB
    Usuario((Usuario))
    
    Usuario --> UC1[UC-01: Seleccionar Directorio]
    Usuario --> UC2[UC-02: Configurar Opciones de Búsqueda]
    Usuario --> UC3[UC-03: Buscar Texto]
    Usuario --> UC4[UC-04: Ver Resultados]
    Usuario --> UC5[UC-05: Previsualizar Cambios]
    Usuario --> UC6[UC-06: Reemplazar Texto]
    Usuario --> UC7[UC-07: Exportar Resultados]
    Usuario --> UC8[UC-08: Cancelar Operación]
    
    UC3 -.->|include| UC1
    UC3 -.->|include| UC2
    UC6 -.->|include| UC3
    UC5 -.->|include| UC3
```

### 4.3 Especificación de Casos de Uso

#### UC-01: Seleccionar Directorio

**Actor Principal**: Usuario  
**Precondiciones**: La aplicación está ejecutándose  
**Flujo Principal**:
1. El usuario hace clic en el botón "Seleccionar Directorio"
2. El sistema muestra un diálogo de selección de carpetas
3. El usuario navega y selecciona un directorio
4. El sistema valida que el directorio existe y es accesible
5. El sistema muestra la ruta del directorio en el campo correspondiente

**Flujo Alternativo**:
- 4a. El directorio no existe o no es accesible
  - El sistema muestra un mensaje de error
  - Retorna al paso 2

**Postcondiciones**: El directorio de trabajo está seleccionado

---

#### UC-02: Configurar Opciones de Búsqueda

**Actor Principal**: Usuario  
**Precondiciones**: La aplicación está ejecutándose  
**Flujo Principal**:
1. El usuario marca/desmarca la opción "Sensible a mayúsculas"
2. El usuario marca/desmarca la opción "Usar expresiones regulares"
3. El usuario marca/desmarca la opción "Buscar en subdirectorios"
4. El usuario ingresa extensiones de archivo (opcional)
5. El sistema guarda las opciones configuradas

**Postcondiciones**: Las opciones de búsqueda están configuradas

---

#### UC-03: Buscar Texto

**Actor Principal**: Usuario  
**Precondiciones**: 
- Un directorio está seleccionado
- Las opciones de búsqueda están configuradas

**Flujo Principal**:
1. El usuario ingresa el texto a buscar
2. El usuario hace clic en el botón "Buscar"
3. El sistema valida que el texto de búsqueda no esté vacío
4. El sistema inicia la búsqueda en segundo plano
5. El sistema muestra una barra de progreso
6. El sistema busca en todos los archivos del directorio
7. El sistema muestra los resultados en la tabla
8. El sistema muestra el número total de coincidencias

**Flujo Alternativo**:
- 3a. El texto de búsqueda está vacío
  - El sistema muestra un mensaje de error
  - Retorna al paso 1
- 6a. No se encuentran coincidencias
  - El sistema muestra mensaje "Sin resultados"
  - Fin del caso de uso

**Postcondiciones**: Los resultados de búsqueda están disponibles

---

#### UC-04: Ver Resultados

**Actor Principal**: Usuario  
**Precondiciones**: Se ha realizado una búsqueda exitosa  
**Flujo Principal**:
1. El usuario visualiza los resultados en la tabla
2. El usuario puede ordenar por columna (archivo, línea, contenido)
3. El usuario hace doble clic en un resultado
4. El sistema abre el explorador de archivos en la ubicación del archivo

**Postcondiciones**: El usuario ha revisado los resultados

---

#### UC-05: Previsualizar Cambios

**Actor Principal**: Usuario  
**Precondiciones**: 
- Hay resultados de búsqueda disponibles
- El usuario ha ingresado texto de reemplazo

**Flujo Principal**:
1. El usuario ingresa el texto de reemplazo
2. El usuario hace clic en "Vista Previa"
3. El sistema genera una vista previa de los cambios
4. El sistema muestra un diálogo con comparación antes/después
5. El usuario revisa los cambios propuestos
6. El usuario cierra el diálogo

**Postcondiciones**: El usuario ha revisado los cambios propuestos

---

#### UC-06: Reemplazar Texto

**Actor Principal**: Usuario  
**Precondiciones**: 
- Hay resultados de búsqueda disponibles
- El usuario ha ingresado texto de reemplazo

**Flujo Principal**:
1. El usuario ingresa el texto de reemplazo
2. El usuario hace clic en "Reemplazar Todo"
3. El sistema solicita confirmación
4. El usuario confirma la operación
5. El sistema crea copias de seguridad de los archivos
6. El sistema realiza los reemplazos
7. El sistema muestra un resumen de archivos modificados
8. El sistema actualiza la tabla de resultados

**Flujo Alternativo**:
- 4a. El usuario cancela la operación
  - Fin del caso de uso
- 6a. Error al modificar un archivo
  - El sistema registra el error
  - Continúa con los siguientes archivos
  - Al final muestra resumen con errores

**Postcondiciones**: Los archivos han sido modificados

---

#### UC-07: Exportar Resultados

**Actor Principal**: Usuario  
**Precondiciones**: Hay resultados de búsqueda disponibles  
**Flujo Principal**:
1. El usuario selecciona "Exportar" del menú
2. El sistema muestra un diálogo para guardar archivo
3. El usuario selecciona ubicación y nombre del archivo
4. El sistema exporta los resultados a formato texto
5. El sistema muestra mensaje de confirmación

**Postcondiciones**: Los resultados han sido exportados

---

#### UC-08: Cancelar Operación

**Actor Principal**: Usuario  
**Precondiciones**: Hay una operación de búsqueda o reemplazo en curso  
**Flujo Principal**:
1. El usuario hace clic en el botón "Cancelar"
2. El sistema detiene la operación en curso
3. El sistema muestra los resultados parciales (si aplica)
4. El sistema muestra mensaje "Operación cancelada"

**Postcondiciones**: La operación ha sido cancelada

---

## 5. Modelo Conceptual

El modelo conceptual representa la realidad del dominio del problema de manera abstracta, identificando las entidades principales y sus relaciones.

### 5.1 Entidades Principales

1. **Directorio**: Carpeta del sistema de archivos que contiene archivos
2. **Archivo**: Documento de texto donde se realiza la búsqueda
3. **Búsqueda**: Operación de localización de texto en archivos
4. **Coincidencia**: Ocurrencia del texto buscado en un archivo
5. **Reemplazo**: Operación de sustitución de texto en archivos
6. **Opciones**: Configuración que modifica el comportamiento de la búsqueda

### 5.2 Diagrama del Modelo Conceptual

```mermaid
erDiagram
    DIRECTORIO ||--o{ ARCHIVO : contiene
    ARCHIVO ||--o{ COINCIDENCIA : tiene
    BUSQUEDA ||--o{ COINCIDENCIA : encuentra
    BUSQUEDA ||--|| OPCIONES : usa
    REEMPLAZO ||--o{ ARCHIVO : modifica
    REEMPLAZO ||--|| BUSQUEDA : basado-en
    
    DIRECTORIO {
        string ruta
        boolean recursivo
    }
    
    ARCHIVO {
        string nombre
        string extension
        string contenido
    }
    
    BUSQUEDA {
        string textoABuscar
        datetime fechaHora
        int totalCoincidencias
    }
    
    COINCIDENCIA {
        int numeroLinea
        string contenidoLinea
        int posicionInicio
        int posicionFin
    }
    
    REEMPLAZO {
        string textoNuevo
        int archivosModificados
        int reemplazosRealizados
        boolean exitoso
    }
    
    OPCIONES {
        boolean sensibleMayusculas
        boolean usarRegex
        boolean busquedaRecursiva
        string extensionesPermitidas
    }
```

### 5.3 Descripción de Relaciones

- **Directorio contiene Archivos**: Un directorio puede contener cero o muchos archivos
- **Archivo tiene Coincidencias**: Un archivo puede tener cero o muchas coincidencias del texto buscado
- **Búsqueda encuentra Coincidencias**: Una búsqueda puede encontrar cero o muchas coincidencias
- **Búsqueda usa Opciones**: Cada búsqueda utiliza exactamente un conjunto de opciones
- **Reemplazo modifica Archivos**: Un reemplazo puede modificar uno o muchos archivos
- **Reemplazo basado en Búsqueda**: Cada reemplazo se basa en exactamente una búsqueda previa

---

## 6. Arquitectura del Sistema

### 6.1 Patrón Arquitectónico: MVC (Modelo-Vista-Controlador)

El sistema implementa el patrón MVC para separar las responsabilidades:

- **Modelo** (`model/`): Entidades de datos (SearchResult, SearchOptions, ReplaceResult)
- **Vista** (`view/`): Interfaz gráfica Swing (MainFrame, paneles, diálogos)
- **Controlador** (`controller/`): Lógica de coordinación (SearchController)
- **Servicios** (`service/`): Lógica de negocio (FileSearcher, TextReplacer, FileFilterService)
- **Utilidades** (`util/`): Funciones auxiliares (FileUtils, StringUtils)

### 6.2 Diagrama de Paquetes

```mermaid
graph TB
    subgraph "com.textreplacer"
        App[App.java<br/>Main]
        
        subgraph model[model]
            SearchResult
            SearchOptions
            ReplaceResult
        end
        
        subgraph view[view]
            MainFrame
            DirectoryPanel
            SearchPanel
            OptionsPanel
            ResultsPanel
            PreviewDialog
            AboutDialog
        end
        
        subgraph controller[controller]
            SearchController
        end
        
        subgraph service[service]
            FileSearcher
            TextReplacer
            FileFilterService
        end
        
        subgraph util[util]
            FileUtils
            StringUtils
        end
    end
    
    App --> MainFrame
    App --> SearchController
    
    SearchController --> FileSearcher
    SearchController --> TextReplacer
    SearchController --> MainFrame
    
    MainFrame --> DirectoryPanel
    MainFrame --> SearchPanel
    MainFrame --> OptionsPanel
    MainFrame --> ResultsPanel
    
    FileSearcher --> SearchResult
    FileSearcher --> SearchOptions
    FileSearcher --> FileFilterService
    
    TextReplacer --> ReplaceResult
    TextReplacer --> SearchOptions
    
    FileSearcher --> FileUtils
    TextReplacer --> FileUtils
    ResultsPanel --> FileUtils
    
    SearchPanel --> StringUtils
    ResultsPanel --> StringUtils
```

---

## 7. Justificación del Diseño

### 7.1 Principios SOLID Aplicados

1. **Single Responsibility Principle (SRP)**
   - Cada clase tiene una única responsabilidad bien definida
   - Ejemplo: `FileSearcher` solo busca, `TextReplacer` solo reemplaza

2. **Open/Closed Principle (OCP)**
   - Las clases están abiertas a extensión pero cerradas a modificación
   - Ejemplo: `SearchOptions` usa Builder pattern para extensibilidad

3. **Liskov Substitution Principle (LSP)**
   - Los componentes Swing pueden ser sustituidos por sus subclases

4. **Interface Segregation Principle (ISP)**
   - Interfaces específicas para cada responsabilidad
   - Ejemplo: `ProgressListener` para notificaciones de progreso

5. **Dependency Inversion Principle (DIP)**
   - Dependencias hacia abstracciones, no implementaciones concretas
   - Uso de interfaces para desacoplar componentes

### 7.2 Patrones de Diseño Utilizados

1. **MVC (Model-View-Controller)**
   - Separación de responsabilidades en capas

2. **Builder Pattern**
   - Construcción flexible de `SearchOptions`

3. **Observer Pattern**
   - Notificaciones de progreso mediante listeners

4. **Strategy Pattern**
   - Diferentes estrategias de búsqueda (regex vs literal)

5. **Singleton Pattern**
   - Instancia única de servicios compartidos

---

## 8. Conclusiones

El diseño orientado a objetos del sistema de búsqueda y reemplazo de texto cumple con los siguientes objetivos:

1. ✅ **Modularidad**: Separación clara de responsabilidades en paquetes
2. ✅ **Mantenibilidad**: Código documentado y organizado
3. ✅ **Extensibilidad**: Fácil agregar nuevas funcionalidades
4. ✅ **Reusabilidad**: Componentes independientes y reutilizables
5. ✅ **Testabilidad**: Servicios desacoplados facilitan pruebas unitarias

El modelo conceptual refleja fielmente la realidad del dominio del problema, permitiendo que el sistema sea **preciso y ajustado a las necesidades reales** de búsqueda y reemplazo de texto en múltiples archivos.
