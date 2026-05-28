# Lenguaje para IoT

Compilador para un lenguaje especifico de dominio (DSL) orientado al control y automatizacion de dispositivos IoT. El proyecto fue desarrollado en Java usando ANTLR 4, e implementa las fases principales de un compilador: analisis lexico, analisis sintactico, analisis semantico y generacion de codigo intermedio.

## Objetivo

Disenar e implementar un compilador funcional para un DSL que permita declarar sensores y actuadores, leer valores del entorno y ejecutar acciones automaticas mediante condiciones y eventos.

Ejemplo del lenguaje:

```iot
actuador ventilador;
sensor temp = leerTemperatura();

if temp > 30 then {
    encenderVentilador();
    encender(ventilador);
} else {
    apagarVentilador();
}
```

## Tecnologias

- Java 17
- Maven
- ANTLR 4.13.1
- Git / GitHub

## Caracteristicas del DSL

- Declaracion de variables con tipos:
  - `sensor`
  - `actuador`
  - `numero`
  - `booleano`
  - `texto`
- Lectura de sensores mediante funciones incorporadas.
- Control de actuadores con acciones.
- Condicionales `if ... then ... else`.
- Eventos con `cuando ... then`.
- Expresiones aritmeticas, relacionales y logicas.
- Manejo de errores por fase del compilador.
- Generacion de salida intermedia en formato JSON.

## Funciones incorporadas

| Funcion | Retorno | Descripcion |
| --- | --- | --- |
| `leerTemperatura()` | `numero` | Simula lectura de temperatura. |
| `leerHumedad()` | `numero` | Simula lectura de humedad. |
| `movimientoDetectado()` | `booleano` | Simula deteccion de movimiento. |
| `encenderVentilador()` | `void` | Enciende el ventilador. |
| `apagarVentilador()` | `void` | Apaga el ventilador. |
| `activarAlarma()` | `void` | Activa una alarma. |
| `encender(actuador)` | `void` | Enciende un actuador declarado. |
| `apagar(actuador)` | `void` | Apaga un actuador declarado. |

## Fases del compilador

### 1. Analisis lexico

ANTLR identifica tokens como palabras reservadas, identificadores, numeros, cadenas, operadores y simbolos de puntuacion. Tambien ignora espacios en blanco y comentarios de linea.

Archivo principal:

```text
src/main/antlr4/com/iotdsl/parser/IoTDSL.g4
```

### 2. Analisis sintactico

La gramatica valida que el programa cumpla la estructura del lenguaje: declaraciones, asignaciones, llamadas a funciones, condicionales, eventos y bloques.

### 3. Analisis semantico

El compilador construye una tabla de simbolos y valida:

- Variables declaradas antes de usarse.
- Variables no redeclaradas.
- Compatibilidad de tipos en asignaciones.
- Condiciones booleanas en `if` y `cuando`.
- Existencia de funciones incorporadas.
- Numero y tipo correcto de argumentos.
- Acciones `void` no usadas como expresiones.

Archivo principal:

```text
src/main/java/com/iotdsl/SemanticAnalyzer.java
```

### 4. Generacion de codigo intermedio

Si no hay errores, el compilador traduce el programa a instrucciones JSON. Esta salida representa una version intermedia que puede ser usada por un simulador o interprete IoT.

Ejemplo de salida:

```json
{
  "program": [
    {"op":"declare","type":"sensor","name":"temp","value":"leerTemperatura()"},
    {"op":"if","condition":"temp>30","then":[{"op":"call","name":"encenderVentilador","args":[]}],"else":[]}
  ]
}
```

## Estructura del proyecto

```text
.
|-- pom.xml
|-- README.md
|-- docs/
|   `-- documento_tecnico.md
|-- examples/
|   |-- valido.iot
|   |-- invalido_lexico.iot
|   |-- invalido_sintactico.iot
|   `-- invalido_semantico.iot
`-- src/
    `-- main/
        |-- antlr4/com/iotdsl/parser/IoTDSL.g4
        `-- java/com/iotdsl/
            |-- Main.java
            |-- SemanticAnalyzer.java
            |-- InstructionGenerator.java
            |-- IoTErrorListener.java
            |-- CompilerError.java
            |-- FunctionSignature.java
            |-- Symbol.java
            `-- ValueType.java
```

## Requisitos

- Java 17 o superior
- Maven 3.9 o superior

Verificar instalacion:

```bash
java -version
mvn -version
git --version
```

## Compilar

```bash
mvn clean generate-sources compile
```

## Ejecutar programa valido

```bash
mvn exec:java -Dexec.args="examples/valido.iot"
```

Resultado esperado:

```text
Compilacion exitosa.
{
  "program": [
    ...
  ]
}
```

## Probar manejo de errores

Error lexico:

```bash
mvn exec:java -Dexec.args="examples/invalido_lexico.iot"
```

Error sintactico:

```bash
mvn exec:java -Dexec.args="examples/invalido_sintactico.iot"
```

Error semantico:

```bash
mvn exec:java -Dexec.args="examples/invalido_semantico.iot"
```

Cada error muestra:

- Fase del compilador.
- Linea.
- Columna.
- Mensaje descriptivo.

Ejemplo:

```text
Compilacion fallida:
 - Semantica [linea 5:13] La variable 'luz' no fue declarada.
```

## Entregables cubiertos

| Entregable | Estado |
| --- | --- |
| Codigo fuente del compilador | Completo |
| Gramatica ANTLR `.g4` | Completa |
| Documento tecnico | Incluido en `docs/documento_tecnico.md` |
| Ejemplos validos e invalidos | Incluidos en `examples/` |
| Generacion de codigo intermedio | JSON |
| Manejo de errores | Lexico, sintactico y semantico |
| Repositorio Git | Configurado |

## Guion sugerido para la presentacion

1. Explicar el problema: automatizacion de dispositivos IoT.
2. Mostrar un programa escrito en el DSL.
3. Mostrar la gramatica `IoTDSL.g4`.
4. Ejecutar el programa valido y explicar el JSON generado.
5. Ejecutar los tres ejemplos invalidos.
6. Explicar la tabla de simbolos y las validaciones semanticas.
7. Mencionar posibles mejoras: mas sensores, temporizadores, simulador visual o conexion MQTT.

## Repositorio

```text
https://github.com/AlfonsoDbn-314/Lenguaje-para-IoT.git
```
