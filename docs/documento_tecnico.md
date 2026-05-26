# Diseño e implementación de un compilador para un DSL IoT

## 1. Definición del lenguaje

El lenguaje propuesto permite describir reglas simples de automatización para dispositivos IoT. Su dominio principal es la lectura de sensores, el control de actuadores y la ejecución de acciones cuando se cumplen condiciones.

Ejemplo:

```iot
sensor temp = leerTemperatura();
if temp > 30 then encenderVentilador();
```

## 2. Tipos de datos

| Tipo | Uso |
| --- | --- |
| `sensor` | Variable asociada a una lectura numérica de sensor. |
| `actuador` | Dispositivo que puede ser encendido o apagado. |
| `numero` | Valores enteros o decimales. |
| `booleano` | Valores `true` o `false`. |
| `texto` | Cadenas entre comillas dobles. |

## 3. Palabras reservadas

`sensor`, `actuador`, `numero`, `booleano`, `texto`, `if`, `then`, `else`, `cuando`, `and`, `or`, `not`, `true`, `false`.

## 4. Funciones incorporadas

| Función | Retorno | Descripción |
| --- | --- | --- |
| `leerTemperatura()` | `numero` | Simula lectura de temperatura. |
| `leerHumedad()` | `numero` | Simula lectura de humedad. |
| `movimientoDetectado()` | `booleano` | Simula detección de movimiento. |
| `encenderVentilador()` | `void` | Acción directa sobre ventilador. |
| `apagarVentilador()` | `void` | Acción directa sobre ventilador. |
| `activarAlarma()` | `void` | Activa una alarma. |
| `encender(actuador)` | `void` | Enciende un actuador declarado. |
| `apagar(actuador)` | `void` | Apaga un actuador declarado. |

## 5. Gramática resumida en EBNF

```ebnf
programa     ::= sentencia* EOF ;
sentencia    ::= declaracion ";" | asignacion ";" | llamada ";"
               | if | evento ;
declaracion  ::= tipo ID ("=" expresion)? ;
asignacion   ::= ID "=" expresion ;
if           ::= "if" expresion "then" bloque ("else" bloque)? ;
evento       ::= "cuando" expresion "then" bloque ;
bloque       ::= sentencia | "{" sentencia* "}" ;
llamada      ::= ID "(" argumentos? ")" ;
argumentos   ::= expresion ("," expresion)* ;
expresion    ::= operadores logicos, comparativos y aritmeticos ;
```

La gramática completa está en `src/main/antlr4/com/iotdsl/parser/IoTDSL.g4`.

## 6. Fase léxica

ANTLR reconoce tokens para identificadores, números, cadenas, operadores, separadores, comentarios y palabras reservadas. Los espacios en blanco y comentarios de línea se ignoran. Los errores léxicos se reportan con fase `Lexico`, línea y columna.

Ejemplo inválido:

```iot
numero limite = 30 @ 2;
```

El carácter `@` no pertenece al lenguaje.

## 7. Fase sintáctica

El parser valida que las sentencias cumplan la estructura definida por la gramática. Por ejemplo, una declaración o llamada debe terminar con `;`, y los bloques deben estar balanceados.

Ejemplo inválido:

```iot
sensor temp = leerTemperatura()
if temp > 30 then encenderVentilador();
```

Falta el punto y coma después de la declaración.

## 8. Fase semántica

El analizador semántico construye una tabla de símbolos y valida:

- Variables declaradas antes de usarse.
- Variables no redeclaradas.
- Compatibilidad de tipos en asignaciones.
- Condiciones booleanas en `if` y `cuando`.
- Uso correcto de funciones y cantidad/tipo de argumentos.
- Acciones `void` no usadas como expresiones.

Ejemplo inválido:

```iot
numero temp = leerTemperatura();
booleano activo = temp + 10;
if temp then encender(luz);
```

Errores esperados: asignación de número a booleano, condición no booleana y uso de variable no declarada.

## 9. Traducción dirigida por la sintaxis

Si no hay errores, el compilador genera una representación JSON de instrucciones intermedias. Esta salida puede interpretarse después por un simulador IoT.

Entrada:

```iot
actuador ventilador;
sensor temp = leerTemperatura();
if temp > 30 then encender(ventilador);
```

Salida esperada:

```json
{
  "program": [
    {"op":"declare","type":"actuador","name":"ventilador","value":null},
    {"op":"declare","type":"sensor","name":"temp","value":"leerTemperatura()"},
    {"op":"if","condition":"temp>30","then":[{"op":"call","name":"encender","args":["ventilador"]}],"else":[]}
  ]
}
```

## 10. Manejo de errores

Cada error incluye fase, línea, columna y mensaje. El compilador detiene la generación si detecta errores léxicos, sintácticos o semánticos.

## 11. Comandos de ejecución

Requisitos: Java 17 y Maven.

```bash
mvn clean generate-sources compile
mvn exec:java -Dexec.args="examples/valido.iot"
mvn exec:java -Dexec.args="examples/invalido_semantico.iot"
```

## 12. Guion sugerido para presentación

1. Explicar el dominio IoT y el objetivo del DSL.
2. Mostrar la gramática `.g4`.
3. Ejecutar un programa válido y enseñar el JSON generado.
4. Ejecutar ejemplos con errores léxicos, sintácticos y semánticos.
5. Explicar la tabla de símbolos y las validaciones.
6. Cerrar con posibles mejoras: simulador real, más sensores, temporizadores y conexión MQTT.
