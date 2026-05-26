package com.iotdsl;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.List;

final class IoTErrorListener extends BaseErrorListener {
    private final String phase;
    private final List<CompilerError> errors;

    IoTErrorListener(String phase, List<CompilerError> errors) {
        this.phase = phase;
        this.errors = errors;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine,
                            String msg, RecognitionException e) {
        errors.add(new CompilerError(phase, line, charPositionInLine, msg));
    }
}
