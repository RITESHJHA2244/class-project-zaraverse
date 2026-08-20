import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
public class Tokenizer {
    private final String source;
    private int pos;
    private int line = 1;
    private Deque<Integer> indentStack = new ArrayDeque<>();

    public Tokenizer(String source) {
        this.source = source;
        indentStack.push(0);
    }

    public List<Token> tokenize() {
        List<Token> tokenList = new ArrayList<>();
        while (pos < source.length()) {
            char ch = source.charAt(pos);
            if (ch == '\n') {
                tokenList.add(new Token(TokenType.NEWLINE, "\\n", line));
                line++;
                pos++;
                 if (pos < source.length()) {
                    indenthandle(tokenList);
                }
                continue;
            }
            if (ch == '"') {
                tokenList.add(readString());
                continue;
            }

            if (Character.isDigit(ch)) {
                tokenList.add(readNumber());
                continue;
            }
            if (Character.isLetter(ch)) {
                tokenList.add(readWord());
                continue;
            }

            if (Character.isWhitespace(ch)) {
                pos++;
                continue;
            }
            switch (ch) {
                case '+':
                    tokenList.add(new Token(TokenType.SUM, "+", line));
                    break;
                case '-':
                    tokenList.add(new Token(TokenType.SUB, "-", line));
                    break;
                case '*':
                    tokenList.add(new Token(TokenType.MUL, "*", line));
                    break;
                case '/':
                    tokenList.add(new Token(TokenType.DIVIDE, "/", line));
                    break;

                case '=':
                    if (pos + 1 < source.length() && source.charAt(pos + 1) == '=') {
                        tokenList.add(new Token(TokenType.EQUAL_EQUAL, "==", line));
                        pos += 2;
                        continue;
                    } else {
                        tokenList.add(new Token(TokenType.EQUAL, "=", line));
                    }
                    break;

                case '>':
                    if (pos + 1 < source.length() && source.charAt(pos + 1) == '=') {
                        tokenList.add(new Token(TokenType.GREATER_EQUAL, ">=", line));
                        pos += 2;
                        continue;
                    } else {
                        tokenList.add(new Token(TokenType.GREATER, ">", line));
                    }
                    break;
                case '<':
                    if (pos + 1 < source.length() && source.charAt(pos + 1) == '=') {
                        tokenList.add(new Token(TokenType.LESS_EQUAL, "<=", line));
                        pos += 2;
                        continue;
                    } else {
                        tokenList.add(new Token(TokenType.LESS, "<", line));
                    }
                    break;

                case '!':
                    if (pos + 1 < source.length() && source.charAt(pos + 1) == '=') {
                        tokenList.add(new Token(TokenType.NOT_EQUAL, "!=", line));
                        pos += 2;
                        continue;
                    }
                    throw new RuntimeException("Unexpexted charactter !");
                case ':':
                    tokenList.add(new Token(TokenType.COLON, ":", line));
                    break;
                default:
                    throw new RuntimeException("Unknown character: " + ch);
            }
            pos++;
        }

        while (indentStack.size() > 1) {
                    indentStack.pop();
                    tokenList.add(new Token(TokenType.DEDENT, "", line));
        }
        tokenList.add(new Token(TokenType.EOF, "", line));
        return tokenList;
    }
    private Token readNumber() {
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && (Character.isDigit(source.charAt(pos))|| source.charAt(pos)=='.')) {
            sb.append(source.charAt(pos));
            pos++;
        }
        return new Token(TokenType.NUMBER, sb.toString(), line);
    }
    
    private Token readWord() {
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && Character.isLetterOrDigit(source.charAt(pos))) {
            sb.append(source.charAt(pos));
            pos++;
        }
        String word = sb.toString().toLowerCase();
        if (word.equals("set"))
            return new Token(TokenType.SET, "set", line);
        if (word.equals("show"))
            return new Token(TokenType.SHOW, "show", line);
        if (word.equals("when"))
            return new Token(TokenType.WHEN, "when", line);
        if (word.equals("loop"))
            return new Token(TokenType.LOOP, "loop", line);

        return new Token(TokenType.IDENTIFIER, word, line);
    }

    private Token readString() {
        pos++;
        StringBuilder sb = new StringBuilder();
        while (pos < source.length() && source.charAt(pos) != '"') {
            sb.append(source.charAt(pos));
            pos++;
        }
        if (pos >= source.length()) {
            throw new RuntimeException("Unterminated string at line " + line);
        }
        pos++;
        return new Token(TokenType.STRING, sb.toString(), line);

    }

    private void indenthandle(List<Token> tokenList) {
        int count = 0;
        
        // skip empty lines
        while (pos < source.length() && source.charAt(pos) == '\n') {
            tokenList.add(new Token(TokenType.NEWLINE, "\\n", line));
            line++;
            pos++;
        }

        // ignore indent if next is newline
        if (pos < source.length() && source.charAt(pos) == '\n') {
            return;
        }

        // for space only line next improvement
        int temp = pos;
        while (temp < source.length() && source.charAt(temp) == ' ') {
            temp++;
        }

        if (temp < source.length() && source.charAt(temp) == '\n') {
            return;
        }
        // count spaces after newline
        while (pos < source.length() && (source.charAt(pos) == ' ' || source.charAt(pos) == '\t')) {
            if (source.charAt(pos) == '\t') {
                count += 4; // treat tab as 4 spaces // you can make static fiel for system configurable
            } else {
                count++;
            }
            pos++;
        }
        int prevIndent = indentStack.peek();

        if (count > prevIndent) {
            indentStack.push(count);
            tokenList.add(new Token(TokenType.INDENT, "", line));
        } 
        else if (count < prevIndent) {
            while (indentStack.size() > 1 && count < indentStack.peek()) { //stack underflow
                indentStack.pop();
                tokenList.add(new Token(TokenType.DEDENT, "", line));
            }
        }
    }

    // public static void main(String[] args) {
    //     String st="set x = 10 when x >= 5 show \"big\"";
    //     Tokenizer t1=new Tokenizer(st);
    //     for (Token t : t1.tokenize()) {
    //         System.out.println(t.getType() + " : " + t.getValue());
    //     }
    // }

}   
