# Lenguaje para IoT

Compilador en Java + ANTLR para un DSL orientado al control de dispositivos IoT.

## Características

- Análisis léxico y sintáctico con ANTLR 4.
- Análisis semántico con tabla de símbolos.
- Validación de tipos, variables declaradas, funciones incorporadas y condiciones booleanas.
- Generación de código intermedio en JSON.
- Ejemplos válidos e inválidos.

## Requisitos

- Java 17
- Maven 3.9 o superior

## Ejecutar

```bash
mvn clean generate-sources compile
mvn exec:java -Dexec.args="examples/valido.iot"
```

Probar errores:

```bash
mvn exec:java -Dexec.args="examples/invalido_lexico.iot"
mvn exec:java -Dexec.args="examples/invalido_sintactico.iot"
mvn exec:java -Dexec.args="examples/invalido_semantico.iot"
```

## Estructura

```text
src/main/antlr4/com/iotdsl/parser/IoTDSL.g4  Gramática ANTLR
src/main/java/com/iotdsl/                         Código fuente del compilador
examples/                                         Programas de prueba
docs/documento_tecnico.md                         Documento técnico
```

## Subir al repositorio

Cuando Git esté instalado o disponible en PATH:

```bash
git init
git remote add origin https://github.com/AlfonsoDbn-314/Lenguaje-para-IoT.git
git add .
git commit -m "Implementar compilador DSL para IoT"
git branch -M main
git push -u origin main
```
