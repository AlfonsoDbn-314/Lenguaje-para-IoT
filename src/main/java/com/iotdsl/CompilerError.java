package com.iotdsl;

record CompilerError(String phase, int line, int column, String message) {
    @Override
    public String toString() {
        return "%s [linea %d:%d] %s".formatted(phase, line, column, message);
    }
}
