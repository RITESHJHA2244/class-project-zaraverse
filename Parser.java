import java.util.*;

public class Parser {
    private List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Instruction> parse() {
        List<Instruction> instructions = new ArrayList<>();

        while (!isAtEnd()) {
            if (match(TokenType.NEWLINE))
                continue;
            instructions.add(parseStatement());
        }

        return instructions;
    }

    private Instruction parseStatement() {

        if (match(TokenType.SET))
            return parseAssign();

        if (match(TokenType.SHOW))
            return parsePrint();

        if (match(TokenType.WHEN))
            return parseIf();

        if (match(TokenType.LOOP))
            return parseLoop();

        throw new RuntimeException("Unexpected token: " + peek().getValue());
    }

        private Instruction parseAssign() {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name");
        consume(TokenType.EQUAL, "Expected '='");

        Expression expr = parseExpression();
        return new AssignInstruction(name.getValue(), expr);
    }

        private Instruction parsePrint() {
        Expression expr = parseExpression();
        return new PrintInstruction(expr);
    }

     private Instruction parseIf() {
        Expression condition = parseExpression();
        consume(TokenType.COLON, "Expected ':'");
        consume(TokenType.NEWLINE, "Expected newline");
        while(match(TokenType.NEWLINE));
        consume(TokenType.INDENT, "Expected indent");

        List<Instruction> body = new ArrayList<>();

        while(!check(TokenType.DEDENT)&& !isAtEnd()){
            if (match(TokenType.NEWLINE)) continue;
            body.add(parseStatement());
        }

        consume(TokenType.DEDENT, "Expected dedent");

        return new IfInstruction(condition, body);
    }

        private Instruction parseLoop() {
        Expression count = parseExpression();
        consume(TokenType.COLON, "Expected ':'");
        consume(TokenType.NEWLINE, "Expected newline");
        while(match(TokenType.NEWLINE));
        consume(TokenType.INDENT, "Expected indent");

        List<Instruction> body = new ArrayList<>();

        while(!check(TokenType.DEDENT)&&!isAtEnd()){
            if(match(TokenType.NEWLINE)) continue;
            body.add(parseStatement());
        }
        consume(TokenType.DEDENT, "Expected dedent");

        return new RepeatInstruction(count, body);
    }
    

    private Expression parseExpression() {
        return parseEquality();
    }

    private Expression parseEquality() {
    Expression expr = parseComparison();

    while (match(TokenType.EQUAL_EQUAL, TokenType.NOT_EQUAL)) {

        Token op = previous();
        Expression right = parseComparison();
        expr = new BinaryOpNode(expr, op.getValue(), right);
    }

    return expr;
    }
        private Expression parseComparison(){
        Expression expr=parseTerm();
        while(match(TokenType.GREATER,TokenType.GREATER_EQUAL,TokenType.LESS,TokenType.LESS_EQUAL)){
            Token op =previous();
            Expression right=parseTerm();
            expr=new BinaryOpNode(expr, op.getValue(), right);
        }
        return expr;
    }

        private Expression parseTerm() {
        Expression expr = parseFactor();

        while (match(TokenType.SUM, TokenType.SUB)) {
            Token op = previous();
            Expression right = parseFactor();
            expr = new BinaryOpNode(expr, op.getValue(), right);
        }

        return expr;
    }

    private Expression parseFactor() {
        Expression expr = parsePrimary();

        while (match(TokenType.MUL, TokenType.DIVIDE)) {
            Token op = previous();
            Expression right = parsePrimary();
            expr = new BinaryOpNode(expr, op.getValue(), right);
        }

        return expr;
    }

        private Expression parsePrimary() {
        if (match(TokenType.NUMBER)) {
            return new NumberNode(Double.parseDouble(previous().getValue()));
        }

        if (match(TokenType.STRING)) {
            return new StringNode(previous().getValue());
        }

        if (match(TokenType.IDENTIFIER)) {
            return new VariableNode(previous().getValue());
        }

        throw new RuntimeException("Invalid expression");
    }


    private boolean isAtEnd() {
        return tokens.get(current).getType() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private boolean check(TokenType type) {
        if (isAtEnd())
            return false;
        return peek().getType() == type;
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                current++;
                return true;
            }
        }
        return false;
    }
        private Token consume(TokenType type, String msg) {
        if (check(type)) return tokens.get(current++);
        throw new RuntimeException(msg);
    }
    
}