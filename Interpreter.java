public class Interpreter {
    public static void run(String SourceCode) {
        Tokenizer tk = new Tokenizer(SourceCode);
        Parser p = new Parser(tk.tokenize());
        Environment env = new Environment();

        for (Instruction ins : p.parse()) {
            ins.execute(env);
        }
    }
}