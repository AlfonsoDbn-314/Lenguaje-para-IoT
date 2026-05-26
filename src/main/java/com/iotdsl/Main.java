package com.iotdsl;

import com.iotdsl.parser.IoTDSLLexer;
import com.iotdsl.parser.IoTDSLParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Uso: mvn exec:java -Dexec.args=\"examples/valido.iot\"");
            System.exit(2);
        }

        List<CompilerError> errors = new ArrayList<>();
        IoTDSLLexer lexer = new IoTDSLLexer(CharStreams.fromPath(Path.of(args[0])));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new IoTErrorListener("Lexico", errors));

        IoTDSLParser parser = new IoTDSLParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(new IoTErrorListener("Sintaxis", errors));

        IoTDSLParser.ProgramContext tree = parser.program();
        if (errors.isEmpty()) {
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(errors);
            semanticAnalyzer.visit(tree);
        }

        if (!errors.isEmpty()) {
            System.err.println("Compilacion fallida:");
            for (CompilerError error : errors) {
                System.err.println(" - " + error);
            }
            System.exit(1);
        }

        String json = new InstructionGenerator().generate(tree);
        System.out.println("Compilacion exitosa.");
        System.out.println(json);
    }
}
