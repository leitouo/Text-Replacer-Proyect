#!/bin/bash
# ============================================
# Script de compilación y ejecución
# Text Replacer - Buscador y Reemplazador
# ============================================

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # Sin color

# Directorio del proyecto
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="$PROJECT_DIR/src/main/java"
OUT_DIR="$PROJECT_DIR/target/classes"
JAR_FILE="$PROJECT_DIR/target/text-replacer-1.0.0.jar"
MAIN_CLASS="com.textreplacer.App"

# Función para mostrar ayuda
show_help() {
    echo "Uso: ./build.sh [comando]"
    echo ""
    echo "Comandos disponibles:"
    echo "  compile    Compila el proyecto"
    echo "  run        Ejecuta la aplicación"
    echo "  jar        Crea el archivo JAR ejecutable"
    echo "  clean      Limpia los archivos compilados"
    echo "  all        Compila y ejecuta"
    echo "  help       Muestra esta ayuda"
    echo ""
}

# Función para compilar
compile() {
    echo -e "${YELLOW}Compilando el proyecto...${NC}"
    
    # Crear directorio de salida
    mkdir -p "$OUT_DIR"
    
    # Buscar todos los archivos Java
    JAVA_FILES=$(find "$SRC_DIR" -name "*.java")
    
    if [ -z "$JAVA_FILES" ]; then
        echo -e "${RED}Error: No se encontraron archivos Java${NC}"
        exit 1
    fi
    
    # Compilar
    javac -d "$OUT_DIR" -sourcepath "$SRC_DIR" $JAVA_FILES
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Compilación exitosa${NC}"
        
        # Contar archivos compilados
        CLASS_COUNT=$(find "$OUT_DIR" -name "*.class" | wc -l)
        echo "  $CLASS_COUNT archivos .class generados"
    else
        echo -e "${RED}✗ Error de compilación${NC}"
        exit 1
    fi
}

# Función para ejecutar
run() {
    if [ ! -d "$OUT_DIR" ]; then
        echo -e "${YELLOW}No hay archivos compilados. Compilando primero...${NC}"
        compile
    fi
    
    echo -e "${YELLOW}Ejecutando la aplicación...${NC}"
    echo "================================="
    java -cp "$OUT_DIR" "$MAIN_CLASS"
}

# Función para crear JAR
create_jar() {
    if [ ! -d "$OUT_DIR" ]; then
        echo -e "${YELLOW}No hay archivos compilados. Compilando primero...${NC}"
        compile
    fi
    
    echo -e "${YELLOW}Creando archivo JAR...${NC}"
    
    # Crear directorio target si no existe
    mkdir -p "$(dirname "$JAR_FILE")"
    
    # Crear manifest
    MANIFEST_FILE="$PROJECT_DIR/target/MANIFEST.MF"
    echo "Manifest-Version: 1.0" > "$MANIFEST_FILE"
    echo "Main-Class: $MAIN_CLASS" >> "$MANIFEST_FILE"
    echo "" >> "$MANIFEST_FILE"
    
    # Crear JAR
    cd "$OUT_DIR"
    jar cfm "$JAR_FILE" "$MANIFEST_FILE" .
    cd "$PROJECT_DIR"
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ JAR creado: $JAR_FILE${NC}"
        echo ""
        echo "Para ejecutar el JAR:"
        echo "  java -jar target/text-replacer-1.0.0.jar"
    else
        echo -e "${RED}✗ Error al crear JAR${NC}"
        exit 1
    fi
}

# Función para limpiar
clean() {
    echo -e "${YELLOW}Limpiando archivos compilados...${NC}"
    rm -rf "$PROJECT_DIR/target"
    echo -e "${GREEN}✓ Limpieza completada${NC}"
}

# Procesar comando
case "$1" in
    compile)
        compile
        ;;
    run)
        run
        ;;
    jar)
        create_jar
        ;;
    clean)
        clean
        ;;
    all)
        compile
        run
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        if [ -z "$1" ]; then
            compile
            run
        else
            echo -e "${RED}Comando desconocido: $1${NC}"
            show_help
            exit 1
        fi
        ;;
esac
