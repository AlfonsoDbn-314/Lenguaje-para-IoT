package com.iotdsl;

import com.iotdsl.parser.IoTDSLBaseVisitor;
import com.iotdsl.parser.IoTDSLParser;
import org.antlr.v4.runtime.Token;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SemanticAnalyzer extends IoTDSLBaseVisitor<ValueType> {
    private final Map<String, Symbol> symbols = new HashMap<>();
    private final Map<String, FunctionSignature> functions = new HashMap<>();
    private final List<CompilerError> errors;

    SemanticAnalyzer(List<CompilerError> errors) {
        this.errors = errors;
        registerBuiltIns();
    }

    Map<String, Symbol> symbols() {
        return symbols;
    }

    @Override
    public ValueType visitDeclaration(IoTDSLParser.DeclarationContext ctx) {
        String name = ctx.ID().getText();
        ValueType declaredType = typeFrom(ctx.type().getText());
        if (symbols.containsKey(name)) {
            addError(ctx.ID().getSymbol(), "La variable '%s' ya fue declarada.".formatted(name));
            return ValueType.ERROR;
        }

        symbols.put(name, new Symbol(name, declaredType, ctx.ID().getSymbol().getLine(), ctx.ID().getSymbol().getCharPositionInLine()));
        if (ctx.expression() != null) {
            ValueType expressionType = visit(ctx.expression());
            if (!isAssignable(declaredType, expressionType)) {
                addError(ctx.ID().getSymbol(), "No se puede asignar %s a '%s' de tipo %s.".formatted(expressionType, name, declaredType));
            }
        }
        return declaredType;
    }

    @Override
    public ValueType visitAssignment(IoTDSLParser.AssignmentContext ctx) {
        String name = ctx.ID().getText();
        Symbol symbol = symbols.get(name);
        if (symbol == null) {
            addError(ctx.ID().getSymbol(), "La variable '%s' no fue declarada.".formatted(name));
            visit(ctx.expression());
            return ValueType.ERROR;
        }

        ValueType expressionType = visit(ctx.expression());
        if (!isAssignable(symbol.type(), expressionType)) {
            addError(ctx.ID().getSymbol(), "No se puede asignar %s a '%s' de tipo %s.".formatted(expressionType, name, symbol.type()));
        }
        return symbol.type();
    }

    @Override
    public ValueType visitIfStatement(IoTDSLParser.IfStatementContext ctx) {
        requireBoolean(ctx.expression(), "La condicion de 'if' debe ser booleana.");
        for (IoTDSLParser.BlockContext block : ctx.block()) {
            visit(block);
        }
        return ValueType.VOID;
    }

    @Override
    public ValueType visitWhenStatement(IoTDSLParser.WhenStatementContext ctx) {
        requireBoolean(ctx.expression(), "La condicion de 'cuando' debe ser booleana.");
        visit(ctx.block());
        return ValueType.VOID;
    }

    @Override
    public ValueType visitActionCall(IoTDSLParser.ActionCallContext ctx) {
        String name = ctx.ID().getText();
        FunctionSignature signature = functions.get(name);
        if (signature == null) {
            addError(ctx.ID().getSymbol(), "La funcion o accion '%s' no existe.".formatted(name));
            if (ctx.arguments() != null) {
                visit(ctx.arguments());
            }
            return ValueType.ERROR;
        }

        List<IoTDSLParser.ExpressionContext> args = ctx.arguments() == null ? List.of() : ctx.arguments().expression();
        if (args.size() != signature.parameters().size()) {
            addError(ctx.ID().getSymbol(), "'%s' espera %d argumento(s), pero recibio %d.".formatted(
                    name, signature.parameters().size(), args.size()));
            for (IoTDSLParser.ExpressionContext arg : args) {
                visit(arg);
            }
            return signature.returnType();
        }

        for (int i = 0; i < args.size(); i++) {
            ValueType actual = visit(args.get(i));
            ValueType expected = signature.parameters().get(i);
            if (!isAssignable(expected, actual)) {
                addError(ctx.ID().getSymbol(), "El argumento %d de '%s' debe ser %s, pero fue %s.".formatted(
                        i + 1, name, expected, actual));
            }
        }
        return signature.returnType();
    }

    @Override
    public ValueType visitLogicalOr(IoTDSLParser.LogicalOrContext ctx) {
        return foldBinary(ctx.logicalAnd(), ValueType.BOOLEAN, "El operador 'or' requiere valores booleanos.");
    }

    @Override
    public ValueType visitLogicalAnd(IoTDSLParser.LogicalAndContext ctx) {
        return foldBinary(ctx.equality(), ValueType.BOOLEAN, "El operador 'and' requiere valores booleanos.");
    }

    @Override
    public ValueType visitEquality(IoTDSLParser.EqualityContext ctx) {
        if (ctx.comparison().size() == 1) {
            return visit(ctx.comparison(0));
        }
        ValueType left = visit(ctx.comparison(0));
        for (int i = 1; i < ctx.comparison().size(); i++) {
            ValueType right = visit(ctx.comparison(i));
            if (!areComparable(left, right)) {
                addError(ctx.start, "No se pueden comparar %s y %s.".formatted(left, right));
            }
            left = right;
        }
        return ValueType.BOOLEAN;
    }

    @Override
    public ValueType visitComparison(IoTDSLParser.ComparisonContext ctx) {
        if (ctx.additive().size() == 1) {
            return visit(ctx.additive(0));
        }
        for (IoTDSLParser.AdditiveContext part : ctx.additive()) {
            ValueType type = visit(part);
            if (!isNumeric(type)) {
                addError(part.start, "Los operadores de comparacion requieren valores numericos.");
            }
        }
        return ValueType.BOOLEAN;
    }

    @Override
    public ValueType visitAdditive(IoTDSLParser.AdditiveContext ctx) {
        return numericExpression(ctx.multiplicative(), "Los operadores '+' y '-' requieren valores numericos.");
    }

    @Override
    public ValueType visitMultiplicative(IoTDSLParser.MultiplicativeContext ctx) {
        return numericExpression(ctx.unary(), "Los operadores '*' y '/' requieren valores numericos.");
    }

    @Override
    public ValueType visitUnary(IoTDSLParser.UnaryContext ctx) {
        if (ctx.primary() != null) {
            return visit(ctx.primary());
        }
        ValueType value = visit(ctx.unary());
        if (ctx.NOT() != null && value != ValueType.BOOLEAN) {
            addError(ctx.start, "El operador 'not' requiere un valor booleano.");
        }
        if (ctx.MINUS() != null && !isNumeric(value)) {
            addError(ctx.start, "El operador '-' requiere un valor numerico.");
        }
        return ctx.NOT() != null ? ValueType.BOOLEAN : ValueType.NUMBER;
    }

    @Override
    public ValueType visitPrimary(IoTDSLParser.PrimaryContext ctx) {
        if (ctx.NUMBER() != null) {
            return ValueType.NUMBER;
        }
        if (ctx.BOOLEAN() != null) {
            return ValueType.BOOLEAN;
        }
        if (ctx.STRING() != null) {
            return ValueType.TEXT;
        }
        if (ctx.actionCall() != null) {
            ValueType type = visit(ctx.actionCall());
            if (type == ValueType.VOID) {
                addError(ctx.start, "Una accion sin valor de retorno no puede usarse dentro de una expresion.");
                return ValueType.ERROR;
            }
            return type;
        }
        if (ctx.ID() != null) {
            Symbol symbol = symbols.get(ctx.ID().getText());
            if (symbol == null) {
                addError(ctx.ID().getSymbol(), "La variable '%s' no fue declarada.".formatted(ctx.ID().getText()));
                return ValueType.ERROR;
            }
            return symbol.type();
        }
        return visit(ctx.expression());
    }

    private void registerBuiltIns() {
        functions.put("leerTemperatura", new FunctionSignature("leerTemperatura", ValueType.NUMBER, List.of()));
        functions.put("leerHumedad", new FunctionSignature("leerHumedad", ValueType.NUMBER, List.of()));
        functions.put("movimientoDetectado", new FunctionSignature("movimientoDetectado", ValueType.BOOLEAN, List.of()));
        functions.put("encenderVentilador", new FunctionSignature("encenderVentilador", ValueType.VOID, List.of()));
        functions.put("apagarVentilador", new FunctionSignature("apagarVentilador", ValueType.VOID, List.of()));
        functions.put("activarAlarma", new FunctionSignature("activarAlarma", ValueType.VOID, List.of()));
        functions.put("encender", new FunctionSignature("encender", ValueType.VOID, List.of(ValueType.ACTUATOR)));
        functions.put("apagar", new FunctionSignature("apagar", ValueType.VOID, List.of(ValueType.ACTUATOR)));
    }

    private ValueType foldBinary(List<? extends org.antlr.v4.runtime.ParserRuleContext> parts, ValueType expected, String message) {
        if (parts.size() == 1) {
            return visit(parts.get(0));
        }
        for (org.antlr.v4.runtime.ParserRuleContext part : parts) {
            ValueType type = visit(part);
            if (type != expected) {
                addError(part.start, message);
            }
        }
        return expected;
    }

    private ValueType numericExpression(List<? extends org.antlr.v4.runtime.ParserRuleContext> parts, String message) {
        if (parts.size() == 1) {
            return visit(parts.get(0));
        }
        for (org.antlr.v4.runtime.ParserRuleContext part : parts) {
            ValueType type = visit(part);
            if (!isNumeric(type)) {
                addError(part.start, message);
            }
        }
        return ValueType.NUMBER;
    }

    private void requireBoolean(IoTDSLParser.ExpressionContext expression, String message) {
        ValueType type = visit(expression);
        if (type != ValueType.BOOLEAN) {
            addError(expression.start, message);
        }
    }

    private boolean areComparable(ValueType left, ValueType right) {
        return left == right || (isNumeric(left) && isNumeric(right));
    }

    private boolean isAssignable(ValueType target, ValueType source) {
        if (source == ValueType.ERROR) {
            return true;
        }
        return target == source || (target == ValueType.SENSOR && source == ValueType.NUMBER);
    }

    private boolean isNumeric(ValueType type) {
        return type == ValueType.NUMBER || type == ValueType.SENSOR;
    }

    private ValueType typeFrom(String type) {
        return switch (type) {
            case "sensor" -> ValueType.SENSOR;
            case "actuador" -> ValueType.ACTUATOR;
            case "numero" -> ValueType.NUMBER;
            case "booleano" -> ValueType.BOOLEAN;
            case "texto" -> ValueType.TEXT;
            default -> ValueType.ERROR;
        };
    }

    private void addError(Token token, String message) {
        errors.add(new CompilerError("Semantica", token.getLine(), token.getCharPositionInLine(), message));
    }
}
