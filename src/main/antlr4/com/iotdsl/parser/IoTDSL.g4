grammar IoTDSL;

program
    : statement* EOF
    ;

statement
    : declaration SEMI
    | assignment SEMI
    | actionCall SEMI
    | ifStatement
    | whenStatement
    ;

declaration
    : type ID (ASSIGN expression)?
    ;

assignment
    : ID ASSIGN expression
    ;

ifStatement
    : IF expression THEN block (ELSE block)?
    ;

whenStatement
    : WHEN expression THEN block
    ;

block
    : statement
    | LBRACE statement* RBRACE
    ;

actionCall
    : ID LPAREN arguments? RPAREN
    ;

arguments
    : expression (COMMA expression)*
    ;

expression
    : logicalOr
    ;

logicalOr
    : logicalAnd (OR logicalAnd)*
    ;

logicalAnd
    : equality (AND equality)*
    ;

equality
    : comparison ((EQ | NEQ) comparison)*
    ;

comparison
    : additive ((GT | GTE | LT | LTE) additive)*
    ;

additive
    : multiplicative ((PLUS | MINUS) multiplicative)*
    ;

multiplicative
    : unary ((STAR | SLASH) unary)*
    ;

unary
    : NOT unary
    | MINUS unary
    | primary
    ;

primary
    : NUMBER
    | BOOLEAN
    | STRING
    | actionCall
    | ID
    | LPAREN expression RPAREN
    ;

type
    : SENSOR
    | ACTUATOR
    | NUMBER_TYPE
    | BOOLEAN_TYPE
    | TEXT_TYPE
    ;

SENSOR       : 'sensor';
ACTUATOR     : 'actuador';
NUMBER_TYPE  : 'numero';
BOOLEAN_TYPE : 'booleano';
TEXT_TYPE    : 'texto';

IF     : 'if';
THEN   : 'then';
ELSE   : 'else';
WHEN   : 'cuando';
AND    : 'and';
OR     : 'or';
NOT    : 'not';
BOOLEAN: 'true' | 'false';

EQ     : '==';
NEQ    : '!=';
GTE    : '>=';
LTE    : '<=';
GT     : '>';
LT     : '<';
ASSIGN : '=';
PLUS   : '+';
MINUS  : '-';
STAR   : '*';
SLASH  : '/';

LPAREN : '(';
RPAREN : ')';
LBRACE : '{';
RBRACE : '}';
SEMI   : ';';
COMMA  : ',';

NUMBER : [0-9]+ ('.' [0-9]+)?;
STRING : '"' (~["\\] | '\\' .)* '"';
ID     : [a-zA-Z_] [a-zA-Z_0-9]*;

WS      : [ \t\r\n]+ -> skip;
COMMENT : '//' ~[\r\n]* -> skip;
