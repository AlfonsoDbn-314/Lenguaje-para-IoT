package com.iotdsl;

import com.iotdsl.parser.IoTDSLParser;

import java.util.ArrayList;
import java.util.List;

final class InstructionGenerator {
    String generate(IoTDSLParser.ProgramContext program) {
        List<String> instructions = new ArrayList<>();
        for (IoTDSLParser.StatementContext statement : program.statement()) {
            instructions.add(renderStatement(statement));
        }
        return "{\n  \"program\": [\n    " + String.join(",\n    ", instructions) + "\n  ]\n}";
    }

    private String renderStatement(IoTDSLParser.StatementContext statement) {
        if (statement.declaration() != null) {
            return renderDeclaration(statement.declaration());
        }
        if (statement.assignment() != null) {
            return renderAssignment(statement.assignment());
        }
        if (statement.actionCall() != null) {
            return renderAction(statement.actionCall());
        }
        if (statement.ifStatement() != null) {
            return renderIf(statement.ifStatement());
        }
        return renderWhen(statement.whenStatement());
    }

    private String renderDeclaration(IoTDSLParser.DeclarationContext ctx) {
        String value = ctx.expression() == null ? "null" : quote(ctx.expression().getText());
        return "{\"op\":\"declare\",\"type\":%s,\"name\":%s,\"value\":%s}".formatted(
                quote(ctx.type().getText()), quote(ctx.ID().getText()), value);
    }

    private String renderAssignment(IoTDSLParser.AssignmentContext ctx) {
        return "{\"op\":\"assign\",\"target\":%s,\"value\":%s}".formatted(
                quote(ctx.ID().getText()), quote(ctx.expression().getText()));
    }

    private String renderAction(IoTDSLParser.ActionCallContext ctx) {
        List<String> args = new ArrayList<>();
        if (ctx.arguments() != null) {
            for (IoTDSLParser.ExpressionContext arg : ctx.arguments().expression()) {
                args.add(quote(arg.getText()));
            }
        }
        return "{\"op\":\"call\",\"name\":%s,\"args\":[%s]}".formatted(
                quote(ctx.ID().getText()), String.join(",", args));
    }

    private String renderIf(IoTDSLParser.IfStatementContext ctx) {
        String elseBlock = ctx.block().size() > 1 ? renderBlock(ctx.block(1)) : "[]";
        return "{\"op\":\"if\",\"condition\":%s,\"then\":%s,\"else\":%s}".formatted(
                quote(ctx.expression().getText()), renderBlock(ctx.block(0)), elseBlock);
    }

    private String renderWhen(IoTDSLParser.WhenStatementContext ctx) {
        return "{\"op\":\"event\",\"condition\":%s,\"do\":%s}".formatted(
                quote(ctx.expression().getText()), renderBlock(ctx.block()));
    }

    private String renderBlock(IoTDSLParser.BlockContext block) {
        List<String> statements = new ArrayList<>();
        for (IoTDSLParser.StatementContext statement : block.statement()) {
            statements.add(renderStatement(statement));
        }
        return "[" + String.join(",", statements) + "]";
    }

    private String quote(String value) {
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }
}
