package com.iotdsl;

import java.util.List;

record FunctionSignature(String name, ValueType returnType, List<ValueType> parameters) {
}
