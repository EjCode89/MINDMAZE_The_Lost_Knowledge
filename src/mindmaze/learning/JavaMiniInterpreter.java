package mindmaze.learning;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// INTERPRETER FOR JAVA
final class JavaMiniInterpreter {

    // SMALL DATA CLASSES
    private static final class Unsupported extends RuntimeException {
        Unsupported(String message) { super(message, null, false, false); }
    }

    private static final class Stop extends RuntimeException {
        Stop() { super(null, null, false, false); }
    }

    private static final class Var {
        final String type;
        Object v;
        Var(String type, Object v) { this.type = type; this.v = v; }
    }

    private static final class Field {
        String type, name;
        boolean isStatic;
        int init = -1;
    }

    private static final class Meth {
        String name, retType = "void";
        String[] ptypes = new String[0], pnames = new String[0];
        int body = -1;
        boolean isStatic;
        Cls owner;
    }

    private static final class Cls {
        String name, supName;
        Cls supCls;
        boolean isAbstract, isInterface;
        final List<String> implemented = new ArrayList<>();
        final List<Field> fields = new ArrayList<>();
        final List<Meth> methods = new ArrayList<>();
        final List<Meth> ctors = new ArrayList<>();
        final Map<String, Var> statics = new HashMap<>();
    }

    private static final class Obj {
        final Cls cls;
        final Map<String, Var> fields = new LinkedHashMap<>();
        Obj(Cls cls) { this.cls = cls; }
    }

    private static final class Arr {
        final String elem;
        final Object[] data;
        Arr(String elem, Object[] data) { this.elem = elem; this.data = data; }
    }

    private static final class Frame {
        final ArrayDeque<Map<String, Var>> scopes = new ArrayDeque<>();
        final Obj self;
        final Cls cls;
        Frame(Cls cls, Obj self) {
            this.cls = cls;
            this.self = self;
            scopes.push(new HashMap<>());
        }
    }

    private abstract static class Ref {
        abstract Object get();
        abstract void set(Object value);
        abstract String type();
    }

    private static Ref refOf(Var var) {
        return new Ref() {
            Object get() { return var.v; }
            void set(Object value) { var.v = value; }
            String type() { return var.type; }
        };
    }

    private static Ref refOf(Arr array, int index) {
        return new Ref() {
            Object get() { return array.data[index]; }
            void set(Object value) { array.data[index] = value; }
            String type() { return array.elem; }
        };
    }

    // CONSTANTS

    private static final int MAX_STEPS = 400_000;
    private static final int MAX_OUTPUT = 20_000;
    private static final int MAX_DEPTH = 120;
    private static final int NONE = 0, BREAK = 1, CONTINUE = 2, RETURN = 3;

    private static final Set<String> MODIFIERS = Set.of("public", "private", "protected", "static", "final", "abstract",
        "default", "synchronized", "native", "transient", "volatile");
    private static final Set<String> CASTS = Set.of("int", "double", "long", "float", "char", "short", "byte");
    private static final Set<String> NOT_TYPES = Set.of("return", "new", "else", "break", "continue", "case", "default",
        "throw", "this", "super", "true", "false", "null", "instanceof", "do", "if", "while", "for", "switch", "try");
    private static final Set<String> BUILTIN_CLASSES = Set.of("Math", "Integer", "Double", "String", "Arrays", "Character", "Boolean", "Long");
    private static final Set<String> TWO_CHAR = Set.of("++", "--", "+=", "-=", "*=", "/=", "%=", "==", "!=", "<=", ">=", "&&", "||", "->");
    private static final Object SCANNER = new Object();
    private static final Object STDIN = new Object();

    // STATE

    private String[] tx;               
    private char[] kd;            
    private int[] match;           
    private int p;                     
    private final Map<String, Cls> classes = new LinkedHashMap<>();
    private final StringBuilder out = new StringBuilder();
    private Frame frame;
    private int steps, depth;
    private int signal = NONE;
    private Object retVal;
    private Ref lastRef;

    private JavaMiniInterpreter() { }

    // PREDICTS PRINTED OUTPUT
    static String run(String code) {
        try {
            return new JavaMiniInterpreter().execute(code);
        } catch (Unsupported | StackOverflowError e) {
            return null;
        }
    }

    private String execute(String code) {
        tokenize(code);
        scanTopLevel();
        for (Cls c : classes.values()) {
            c.supCls = c.supName == null ? null : classes.get(c.supName);
            if (c.supCls == c) {
                throw new Unsupported("cyclic");
            }
        }
        Meth main = null;
        for (Cls c : classes.values()) {
            for (Meth m : c.methods) {
                if (m.name.equals("main") && m.isStatic && m.body >= 0 && main == null) {
                    main = m;
                }
            }
        }
        if (main == null) {
            return null;
        }
        try {
            for (Cls c : classes.values()) {
                initStatics(c);
            }
            invoke(main, null, new Object[] {new Arr("String", new Object[0])});
        } catch (Stop | ArithmeticException | IndexOutOfBoundsException | NullPointerException | ClassCastException
                 | NegativeArraySizeException | IllegalArgumentException e) {
            // the pretend program crashed or was stopped: keep what it printed so far
        }
        return out.toString();
    }

    // TOKENIZER
    private void tokenize(String s) {
        List<String> t = new ArrayList<>();
        StringBuilder kinds = new StringBuilder();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (Character.isLetter(c) || c == '_' || c == '$') {
                int j = i + 1;
                while (j < n && (Character.isLetterOrDigit(s.charAt(j)) || s.charAt(j) == '_' || s.charAt(j) == '$')) {
                    j++;
                }
                t.add(s.substring(i, j));
                kinds.append('I');
                i = j;
            } else if (Character.isDigit(c) || (c == '.' && i + 1 < n && Character.isDigit(s.charAt(i + 1)))) {
                int j = i + 1;
                while (j < n && (Character.isLetterOrDigit(s.charAt(j)) || s.charAt(j) == '_'
                        || (s.charAt(j) == '.' && j + 1 < n && Character.isDigit(s.charAt(j + 1))))) {
                    j++;
                }
                t.add(s.substring(i, j));
                kinds.append('N');
                i = j;
            } else if (c == '"' || c == '\'') {
                StringBuilder sb = new StringBuilder();
                int j = i + 1;
                while (j < n && s.charAt(j) != c) {
                    char d = s.charAt(j);
                    if (d == '\\' && j + 1 < n) {
                        char e = s.charAt(++j);
                        sb.append(e == 'n' ? '\n' : e == 't' ? '\t' : e == 'r' ? '\r' : e == '0' ? '\0' : e);
                    } else if (d == '\n') {
                        throw new Unsupported("open string");
                    } else {
                        sb.append(d);
                    }
                    j++;
                }
                if (j >= n || (c == '\'' && sb.length() != 1)) {
                    throw new Unsupported("bad literal");
                }
                t.add(c == '"' ? sb.toString().intern() : sb.toString());   
                kinds.append(c == '"' ? 'S' : 'C');
                i = j + 1;
            } else {
                String two = i + 1 < n ? s.substring(i, i + 2) : "";
                if (TWO_CHAR.contains(two)) {
                    t.add(two);
                    i += 2;
                } else {
                    t.add(String.valueOf(c));
                    i++;
                }
                kinds.append('O');
            }
        }
        t.add("<end>");
        kinds.append('E');
        tx = t.toArray(new String[0]);
        kd = kinds.toString().toCharArray();
        match = new int[tx.length];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        for (int k = 0; k < tx.length; k++) {
            if (kd[k] == 'O' && tx[k].equals("{")) {
                stack.push(k);
            } else if (kd[k] == 'O' && tx[k].equals("}")) {
                if (stack.isEmpty()) {
                    throw new Unsupported("unbalanced braces");
                }
                int open = stack.pop();
                match[open] = k;
                match[k] = open;
            }
        }
        if (!stack.isEmpty()) {
            throw new Unsupported("unbalanced braces");
        }
    }

    private boolean op(String s) { return kd[p] == 'O' && tx[p].equals(s); }

    private boolean opAt(int q, String s) { return q < tx.length && kd[q] == 'O' && tx[q].equals(s); }

    private boolean id(String s) { return kd[p] == 'I' && tx[p].equals(s); }

    private void expectOp(String s) {
        if (!op(s)) {
            throw new Unsupported("expected " + s);
        }
        p++;
    }

    private String ident() {
        if (kd[p] != 'I') {
            throw new Unsupported("identifier expected");
        }
        return tx[p++];
    }

    private String type() {
        String t = ident();
        while (opAt(p, "[") && opAt(p + 1, "]")) {
            p += 2;
            t += "[]";
        }
        if (op("<")) {
            throw new Unsupported("generics");
        }
        return t;
    }

    // SCANNING CLASS

    private void scanTopLevel() {
        p = 0;
        while (kd[p] != 'E') {
            if (id("import") || id("package")) {
                while (!op(";")) {
                    if (kd[p] == 'E') {
                        throw new Unsupported("import");
                    }
                    p++;
                }
                p++;
                continue;
            }
            boolean isAbstract = false;
            while (kd[p] == 'I' && MODIFIERS.contains(tx[p])) {
                isAbstract |= id("abstract");
                p++;
            }
            if (!id("class") && !id("interface")) {
                throw new Unsupported("top level");
            }
            Cls c = new Cls();
            c.isInterface = id("interface");
            c.isAbstract = isAbstract || c.isInterface;
            p++;
            c.name = ident();
            if (op("<")) {
                throw new Unsupported("generics");
            }
            if (id("extends")) {
                p++;
                String first = ident();
                if (c.isInterface) {
                    while (op(",")) {
                        p++;
                        ident();
                    }
                } else {
                    c.supName = first;
                }
            }
            if (id("implements")) {
                p++;
                c.implemented.add(ident());
                while (op(",")) {
                    p++;
                    c.implemented.add(ident());
                }
            }
            expectOp("{");
            scanMembers(c);
            classes.put(c.name, c);
        }
    }

    private void scanMembers(Cls c) {
        while (!op("}")) {
            if (kd[p] == 'E') {
                throw new Unsupported("class not closed");
            }
            if (op(";")) {
                p++;
                continue;
            }
            if (op("@")) {
                p += 2;
                continue;
            }
            boolean isStatic = false;
            while (kd[p] == 'I' && MODIFIERS.contains(tx[p])) {
                isStatic |= id("static");
                p++;
            }
            if (id("class") || id("interface") || id("enum") || id("record") || op("{")) {
                throw new Unsupported("nested class or initializer block");
            }
            if (kd[p] == 'I' && tx[p].equals(c.name) && opAt(p + 1, "(")) {          // constructor
                p++;
                Meth m = new Meth();
                m.name = "<init>";
                m.owner = c;
                parseParams(m);
                skipThrows();
                m.body = p;
                skipBlock();
                c.ctors.add(m);
                continue;
            }
            String type = type();
            String name = ident();
            if (op("(")) {                                                            // method
                Meth m = new Meth();
                m.name = name;
                m.retType = type;
                m.isStatic = isStatic;
                m.owner = c;
                parseParams(m);
                skipThrows();
                if (op("{")) {
                    m.body = p;
                    skipBlock();
                } else {
                    expectOp(";");
                }
                c.methods.add(m);
            } else {                                                                  // field(s)
                while (true) {
                    Field f = new Field();
                    f.type = type;
                    f.name = name;
                    f.isStatic = isStatic || c.isInterface;
                    while (op("[")) {
                        p += 2;
                        f.type += "[]";
                    }
                    if (op("=")) {
                        p++;
                        f.init = p;
                        skipInitializer();
                    }
                    c.fields.add(f);
                    if (op(",")) {
                        p++;
                        name = ident();
                        continue;
                    }
                    expectOp(";");
                    break;
                }
            }
        }
        p++;
    }

    private void parseParams(Meth m) {
        expectOp("(");
        List<String> types = new ArrayList<>();
        List<String> names = new ArrayList<>();
        while (!op(")")) {
            if (id("final")) {
                p++;
            }
            types.add(type());
            names.add(ident());
            if (op(",")) {
                p++;
            } else if (!op(")")) {
                throw new Unsupported("parameters");
            }
        }
        p++;
        m.ptypes = types.toArray(new String[0]);
        m.pnames = names.toArray(new String[0]);
    }

    private void skipThrows() {
        if (id("throws")) {
            p++;
            ident();
            while (op(",")) {
                p++;
                ident();
            }
        }
    }

    private void skipBlock() { p = match[p] + 1; }

    private void skipInitializer() {
        int d = 0;
        while (true) {
            if (kd[p] == 'E') {
                throw new Unsupported("initializer");
            }
            if (kd[p] == 'O') {
                String s = tx[p];
                if (s.equals("(") || s.equals("[") || s.equals("{")) {
                    d++;
                } else if (s.equals(")") || s.equals("]") || s.equals("}")) {
                    d--;
                } else if (d == 0 && (s.equals(",") || s.equals(";"))) {
                    return;
                }
            }
            p++;
        }
    }

    // OBJECTS, CALLS, CONSTRUCTION

    private void initStatics(Cls c) {
        Frame saved = frame;
        frame = new Frame(c, null);
        for (Field f : c.fields) {
            if (f.isStatic) {
                Var v = new Var(f.type, defaultValue(f.type));
                c.statics.put(f.name, v);
                if (f.init >= 0) {
                    p = f.init;
                    v.v = coerce(f.type, initValue(f.type, true));
                }
            }
        }
        frame = saved;
    }

    private Object invoke(Meth m, Obj self, Object[] args) {
        if (++depth > MAX_DEPTH || ++steps > MAX_STEPS) {
            throw new Stop();
        }
        Frame savedFrame = frame;
        int savedP = p;
        frame = new Frame(m.owner, m.isStatic ? null : self);
        for (int i = 0; i < m.pnames.length; i++) {
            frame.scopes.peek().put(m.pnames[i], new Var(m.ptypes[i], coerce(m.ptypes[i], args[i])));
        }
        p = m.body;
        exec(true);
        Object result = null;
        if (signal == RETURN) {
            result = retVal;
            retVal = null;
        }
        signal = NONE;
        if (result != null && !m.retType.equals("void")) {
            result = coerce(m.retType, result);
        }
        frame = savedFrame;
        p = savedP;
        depth--;
        return result;
    }

    private Obj instantiate(Cls c, Object[] args) {
        if (c.isAbstract) {
            throw new Unsupported("abstract class cannot be created");
        }
        Obj o = new Obj(c);
        for (Cls k = c; k != null; k = k.supCls) {
            for (Field f : k.fields) {
                if (!f.isStatic) {
                    o.fields.putIfAbsent(f.name, new Var(f.type, defaultValue(f.type)));
                }
            }
        }
        construct(c, o, args);
        return o;
    }

    private void construct(Cls c, Obj o, Object[] args) {
        Meth ctor = pickConstructor(c, args);
        Frame savedFrame = frame;
        int savedP = p;
        frame = new Frame(c, o);
        if (ctor == null) {
            if (c.supCls != null) {
                construct(c.supCls, o, new Object[0]);
            }
            initFields(c, o);
        } else {
            for (int i = 0; i < ctor.pnames.length; i++) {
                frame.scopes.peek().put(ctor.pnames[i], new Var(ctor.ptypes[i], coerce(ctor.ptypes[i], args[i])));
            }
            p = ctor.body + 1;
            if (id("this") && opAt(p + 1, "(")) {
                p++;
                Object[] a = parseArgs(true);
                expectOp(";");
                construct(c, o, a);
            } else {
                if (id("super") && opAt(p + 1, "(")) {
                    p++;
                    Object[] a = parseArgs(true);
                    expectOp(";");
                    if (c.supCls != null) {
                        construct(c.supCls, o, a);
                    }
                } else if (c.supCls != null) {
                    construct(c.supCls, o, new Object[0]);
                }
                initFields(c, o);
            }
            while (!op("}")) {
                if (kd[p] == 'E') {
                    throw new Unsupported("constructor not closed");
                }
                exec(signal == NONE);
            }
            signal = NONE;
        }
        frame = savedFrame;
        p = savedP;
    }

    private void initFields(Cls c, Obj o) {
        int saved = p;
        for (Field f : c.fields) {
            if (!f.isStatic && f.init >= 0) {
                p = f.init;
                o.fields.get(f.name).v = coerce(f.type, initValue(f.type, true));
            }
        }
        p = saved;
    }

    private Meth pickConstructor(Cls c, Object[] args) {
        if (c.ctors.isEmpty()) {
            if (args.length != 0) {
                throw new Unsupported("no matching constructor");
            }
            return null;
        }
        Meth best = null;
        int bestScore = -1;
        for (Meth m : c.ctors) {
            int score = score(m, args);
            if (score > bestScore) {
                best = m;
                bestScore = score;
            }
        }
        if (best == null) {
            throw new Unsupported("no matching constructor");
        }
        return best;
    }

    // OVERLOADING
    private Meth findMethod(Cls start, String name, Object[] args) {
        Meth best = null;
        int bestScore = -1;
        for (Cls c = start; c != null; c = c.supCls) {
            for (Meth m : c.methods) {
                if (m.name.equals(name) && m.body >= 0) {
                    int score = score(m, args);
                    if (score > bestScore) {
                        best = m;
                        bestScore = score;
                    }
                }
            }
        }
        return best;
    }

    private int score(Meth m, Object[] args) {
        if (m.ptypes.length != args.length) {
            return -1;
        }
        int total = 0;
        for (int i = 0; i < args.length; i++) {
            int f = fit(m.ptypes[i], args[i]);
            if (f < 0) {
                return -1;
            }
            total += f;
        }
        return total;
    }

    private int fit(String type, Object a) {
        switch (type) {
            case "int": case "short": case "byte":
                return a instanceof Integer ? 3 : a instanceof Character ? 1 : -1;
            case "long":
                return a instanceof Long ? 3 : (a instanceof Integer || a instanceof Character) ? 1 : -1;
            case "double": case "float":
                return a instanceof Double ? 3 : (a instanceof Integer || a instanceof Long || a instanceof Character) ? 1 : -1;
            case "char":
                return a instanceof Character ? 3 : -1;
            case "boolean":
                return a instanceof Boolean ? 3 : -1;
            case "String":
                return a instanceof String ? 3 : a == null ? 1 : -1;
            case "Object":
                return 1;
            default:
                if (type.endsWith("[]")) {
                    return a instanceof Arr || a == null ? 3 : -1;
                }
                if (a instanceof Obj o) {
                    int d = distance(o.cls, type);
                    return d >= 0 ? 3 - Math.min(d, 2) : -1;
                }
                return a == null ? 1 : -1;
        }
    }

    private int distance(Cls c, String type) {
        int d = 0;
        for (Cls k = c; k != null; k = k.supCls, d++) {
            if (k.name.equals(type) || k.implemented.contains(type)) {
                return d;
            }
        }
        return -1;
    }

    private Var lookup(String name) {
        for (Map<String, Var> scope : frame.scopes) {
            Var v = scope.get(name);
            if (v != null) {
                return v;
            }
        }
        if (frame.self != null) {
            Var v = frame.self.fields.get(name);
            if (v != null) {
                return v;
            }
        }
        return findStatic(frame.cls, name);
    }

    private Var findStatic(Cls c, String name) {
        for (Cls k = c; k != null; k = k.supCls) {
            Var v = k.statics.get(name);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    // STATEMENTS

    private void exec(boolean run) {
        if (kd[p] == 'E') {
            throw new Unsupported("unexpected end");
        }
        if (run && ++steps > MAX_STEPS) {
            throw new Stop();
        }
        if (op("{")) {
            block(run);
            return;
        }
        if (op(";")) {
            p++;
            return;
        }
        if (kd[p] == 'I') {
            switch (tx[p]) {
                case "if": ifStatement(run); return;
                case "while": whileStatement(run); return;
                case "do": doStatement(run); return;
                case "for": forStatement(run); return;
                case "switch": switchStatement(run); return;
                case "return": {
                    p++;
                    Object v = op(";") ? null : assign(run);
                    expectOp(";");
                    if (run) {
                        retVal = v;
                        signal = RETURN;
                    }
                    return;
                }
                case "break":
                    p++;
                    expectOp(";");
                    if (run) {
                        signal = BREAK;
                    }
                    return;
                case "continue":
                    p++;
                    expectOp(";");
                    if (run) {
                        signal = CONTINUE;
                    }
                    return;
                case "try": case "throw": case "synchronized": case "assert": case "class": case "interface":
                    throw new Unsupported(tx[p]);
                default:
                    break;
            }
            if (id("final")) {
                p++;
            }
            if (isDeclaration()) {
                declaration(run);
                return;
            }
        }
        assign(run);
        expectOp(";");
    }

    private void block(boolean run) {
        p++;
        if (run) {
            frame.scopes.push(new HashMap<>());
        }
        while (!op("}")) {
            if (kd[p] == 'E') {
                throw new Unsupported("block not closed");
            }
            exec(run && signal == NONE);
        }
        p++;
        if (run) {
            frame.scopes.pop();
        }
    }

    private boolean isDeclaration() {
        if (kd[p] != 'I' || NOT_TYPES.contains(tx[p])) {
            return false;
        }
        int q = p + 1;
        if (opAt(q, "<")) {
            throw new Unsupported("generics");
        }
        while (opAt(q, "[") && opAt(q + 1, "]")) {
            q += 2;
        }
        return kd[q] == 'I' && !NOT_TYPES.contains(tx[q])
            && (opAt(q + 1, "=") || opAt(q + 1, ";") || opAt(q + 1, ",") || opAt(q + 1, "["));
    }

    private void declaration(boolean run) {
        String base = type();
        while (true) {
            String name = ident();
            String type = base;
            while (op("[")) {
                p += 2;
                type += "[]";
            }
            Object v = null;
            if (op("=")) {
                p++;
                v = initValue(type, run);
            } else if (run) {
                v = defaultValue(type);
            }
            if (run) {
                frame.scopes.peek().put(name, new Var(type, coerce(type, v)));
            }
            if (op(",")) {
                p++;
                continue;
            }
            expectOp(";");
            return;
        }
    }

    private Object initValue(String type, boolean run) {
        if (op("{")) {
            return arrayInitializer(type.endsWith("[]") ? type.substring(0, type.length() - 2) : type, run);
        }
        return assign(run);
    }

    private Object arrayInitializer(String elem, boolean run) {
        expectOp("{");
        List<Object> items = new ArrayList<>();
        while (!op("}")) {
            Object v = op("{")
                ? arrayInitializer(elem.endsWith("[]") ? elem.substring(0, elem.length() - 2) : elem, run)
                : assign(run);
            items.add(run ? coerce(elem, v) : null);
            if (op(",")) {
                p++;
            } else {
                break;
            }
        }
        expectOp("}");
        return run ? new Arr(elem, items.toArray()) : null;
    }

    private void ifStatement(boolean run) {
        p++;
        expectOp("(");
        Object c = assign(run);
        expectOp(")");
        boolean b = run && Boolean.TRUE.equals(c);
        exec(run && b);
        if (id("else")) {
            p++;
            exec(run && !b);
        }
    }

    // DECIDES WHAT LOOP DOES
    private boolean loopShouldStop() {
        if (signal == BREAK) {
            signal = NONE;
            return true;
        }
        if (signal == CONTINUE) {
            signal = NONE;
        }
        if (++steps > MAX_STEPS) {
            throw new Stop();
        }
        return signal == RETURN;
    }

    private void whileStatement(boolean run) {
        p++;
        expectOp("(");
        int cond = p;
        assign(false);
        expectOp(")");
        int body = p;
        exec(false);
        int after = p;
        if (run) {
            while (true) {
                p = cond;
                if (!Boolean.TRUE.equals(assign(true))) {
                    break;
                }
                p = body;
                exec(true);
                if (loopShouldStop()) {
                    break;
                }
            }
        }
        p = after;
    }

    private void doStatement(boolean run) {
        p++;
        int body = p;
        exec(false);
        if (!id("while")) {
            throw new Unsupported("do without while");
        }
        p++;
        expectOp("(");
        int cond = p;
        assign(false);
        expectOp(")");
        expectOp(";");
        int after = p;
        if (run) {
            while (true) {
                p = body;
                exec(true);
                if (loopShouldStop()) {
                    break;
                }
                p = cond;
                if (!Boolean.TRUE.equals(assign(true))) {
                    break;
                }
            }
        }
        p = after;
    }

    private void forStatement(boolean run) {
        p++;
        expectOp("(");
        if (id("final")) {
            p++;
        }
        if (run) {
            frame.scopes.push(new HashMap<>());
        }
        if (isForEach()) {
            String type = type();
            String name = ident();
            expectOp(":");
            Object source = assign(run);
            expectOp(")");
            int body = p;
            exec(false);
            int after = p;
            if (run) {
                for (Object element : ((Arr) source).data.clone()) {
                    frame.scopes.peek().put(name, new Var(type, coerce(type, element)));
                    p = body;
                    exec(true);
                    if (loopShouldStop()) {
                        break;
                    }
                }
                frame.scopes.pop();
            }
            p = after;
            return;
        }
        if (op(";")) {
            p++;
        } else if (isDeclaration()) {
            declaration(run);
        } else {
            expressionList(run);
            expectOp(";");
        }
        int cond = p;
        boolean hasCondition = !op(";");
        if (hasCondition) {
            assign(false);
        }
        expectOp(";");
        int update = p;
        if (!op(")")) {
            expressionList(false);
        }
        expectOp(")");
        int body = p;
        exec(false);
        int after = p;
        if (run) {
            while (true) {
                if (hasCondition) {
                    p = cond;
                    if (!Boolean.TRUE.equals(assign(true))) {
                        break;
                    }
                }
                p = body;
                exec(true);
                if (loopShouldStop()) {
                    break;
                }
                p = update;
                if (!op(")")) {
                    expressionList(true);
                }
            }
            frame.scopes.pop();
        }
        p = after;
    }

    private boolean isForEach() {
        int q = p;
        if (kd[q] != 'I') {
            return false;
        }
        q++;
        while (opAt(q, "[") && opAt(q + 1, "]")) {
            q += 2;
        }
        return kd[q] == 'I' && opAt(q + 1, ":");
    }

    private void expressionList(boolean run) {
        assign(run);
        while (op(",")) {
            p++;
            assign(run);
        }
    }

    private void switchStatement(boolean run) {
        p++;
        expectOp("(");
        Object selector = assign(run);
        expectOp(")");
        expectOp("{");
        int end = match[p - 1];
        if (!run) {
            p = end + 1;
            return;
        }
        frame.scopes.push(new HashMap<>());
        int target = -1, defaultPos = -1;
        boolean arrow = false;
        while (p < end && target < 0) {
            if (id("case")) {
                p++;
                boolean hit = false;
                do {
                    if (op(",")) {
                        p++;
                    }
                    hit |= sameValue(selector, ternary(true));
                } while (op(","));
                if (op("->")) {
                    arrow = true;
                    p++;
                    if (hit) {
                        target = p;
                    } else {
                        exec(false);
                    }
                } else {
                    expectOp(":");
                    if (hit) {
                        target = p;
                    }
                }
            } else if (id("default")) {
                p++;
                if (op("->")) {
                    arrow = true;
                    p++;
                    defaultPos = p;
                    exec(false);
                } else {
                    expectOp(":");
                    defaultPos = p;
                }
            } else {
                exec(false);
            }
        }
        if (target < 0) {
            target = defaultPos;
        }
        if (target >= 0) {
            p = target;
            if (arrow) {
                exec(true);
            } else {
                while (p < end && signal == NONE) {
                    if (id("case")) {
                        p++;
                        ternary(false);
                        expectOp(":");
                    } else if (id("default")) {
                        p++;
                        expectOp(":");
                    } else {
                        exec(true);
                    }
                }
            }
            if (signal == BREAK) {
                signal = NONE;
            }
        }
        frame.scopes.pop();
        p = end + 1;
    }

    // EXPRESSIONS

    private Object assign(boolean run) {
        lastRef = null;
        Object left = ternary(run);
        if (kd[p] == 'O') {
            String o = tx[p];
            if (o.equals("=") || (o.length() == 2 && o.charAt(1) == '=' && "+-*/%".indexOf(o.charAt(0)) >= 0
                    && !o.equals("==") && !o.equals("!=") && !o.equals("<=") && !o.equals(">="))) {
                Ref ref = lastRef;
                p++;
                Object right = assign(run);
                if (!run) {
                    return null;
                }
                if (ref == null) {
                    throw new Unsupported("cannot assign here");
                }
                Object v = o.equals("=") ? right : arith(o.substring(0, 1), ref.get(), right);
                v = coerce(ref.type(), v);
                ref.set(v);
                return v;
            }
        }
        return left;
    }

    private Object ternary(boolean run) {
        Object c = or(run);
        if (op("?")) {
            p++;
            boolean b = run && Boolean.TRUE.equals(c);
            Object a = assign(run && b);
            expectOp(":");
            Object d = ternary(run && !b);
            return run ? (b ? a : d) : null;
        }
        return c;
    }

    private Object or(boolean run) {
        Object l = and(run);
        while (op("||")) {
            p++;
            boolean lb = run && Boolean.TRUE.equals(l);
            Object r = and(run && !lb);
            l = run ? (Object) (lb || Boolean.TRUE.equals(r)) : null;
        }
        return l;
    }

    private Object and(boolean run) {
        Object l = equality(run);
        while (op("&&")) {
            p++;
            boolean lb = run && Boolean.TRUE.equals(l);
            Object r = equality(run && lb);
            l = run ? (Object) (lb && Boolean.TRUE.equals(r)) : null;
        }
        return l;
    }

    private Object equality(boolean run) {
        Object l = relational(run);
        while (op("==") || op("!=")) {
            boolean eq = tx[p].equals("==");
            p++;
            Object r = relational(run);
            l = run ? (Object) (eq == sameThing(l, r)) : null;
        }
        return l;
    }

    private Object relational(boolean run) {
        Object l = additive(run);
        while (true) {
            if (op("<") || op(">") || op("<=") || op(">=")) {
                String o = tx[p++];
                Object r = additive(run);
                if (run) {
                    double a = toD(l), b = toD(r);
                    boolean result = o.equals("<") ? a < b : o.equals(">") ? a > b : o.equals("<=") ? a <= b : a >= b;
                    l = result;
                } else {
                    l = null;
                }
            } else if (id("instanceof")) {
                p++;
                String t = type();
                String bind = kd[p] == 'I' && !NOT_TYPES.contains(tx[p]) ? ident() : null;
                if (run) {
                    boolean yes = l instanceof Obj o && distance(o.cls, t) >= 0;
                    if (yes && bind != null) {
                        frame.scopes.peek().put(bind, new Var(t, l));
                    }
                    l = yes;
                } else {
                    l = null;
                }
            } else {
                return l;
            }
        }
    }

    private Object additive(boolean run) {
        Object l = multiplicative(run);
        while (op("+") || op("-")) {
            String o = tx[p++];
            Object r = multiplicative(run);
            l = run ? arith(o, l, r) : null;
        }
        return l;
    }

    private Object multiplicative(boolean run) {
        Object l = unary(run);
        while (op("*") || op("/") || op("%")) {
            String o = tx[p++];
            Object r = unary(run);
            l = run ? arith(o, l, r) : null;
        }
        return l;
    }

    private Object unary(boolean run) {
        if (kd[p] == 'O') {
            if (op("!")) {
                p++;
                Object v = unary(run);
                return run ? (Object) !Boolean.TRUE.equals(v) : null;
            }
            if (op("-")) {
                p++;
                Object v = unary(run);
                return run ? negate(v) : null;
            }
            if (op("+")) {
                p++;
                return unary(run);
            }
            if (op("++") || op("--")) {
                int delta = tx[p++].equals("++") ? 1 : -1;
                unary(run);
                Ref r = lastRef;
                if (!run) {
                    return null;
                }
                r.set(coerce(r.type(), step(r.get(), delta)));
                lastRef = null;
                return r.get();
            }
            if (op("(") && kd[p + 1] == 'I' && opAt(p + 2, ")")) {
                if (CASTS.contains(tx[p + 1])) {
                    String t = tx[p + 1];
                    p += 3;
                    Object v = unary(run);
                    return run ? coerce(t, v) : null;
                }
                if (classes.containsKey(tx[p + 1]) || tx[p + 1].equals("String")) {     // class cast: no change to the value
                    p += 3;
                    return unary(run);
                }
            }
        }
        return postfix(run);
    }

    private Object postfix(boolean run) {
        Object v = primary(run);
        while (op("++") || op("--")) {
            int delta = tx[p++].equals("++") ? 1 : -1;
            Ref r = lastRef;
            if (!run) {
                v = null;
                continue;
            }
            if (r == null) {
                throw new Unsupported("cannot change this");
            }
            Object old = r.get();
            r.set(coerce(r.type(), step(old, delta)));
            v = old;
            lastRef = null;
        }
        return v;
    }

    private Object primary(boolean run) {
        lastRef = null;
        char k = kd[p];
        String s = tx[p];
        if (k == 'N') {
            p++;
            return number(s);
        }
        if (k == 'S') {
            p++;
            return s;
        }
        if (k == 'C') {
            p++;
            return s.charAt(0);
        }
        if (k == 'O') {
            if (op("(")) {
                p++;
                Object v = assign(run);
                expectOp(")");
                lastRef = null;
                return selectors(v, run);
            }
            throw new Unsupported("unexpected " + s);
        }
        if (k != 'I') {
            throw new Unsupported("unexpected end");
        }
        if (s.equals("java") && opAt(p + 1, ".")) {                  
            int q = p;
            while (kd[q] == 'I' && Character.isLowerCase(tx[q].charAt(0)) && opAt(q + 1, ".")) {
                q += 2;
            }
            p = q;
            s = tx[p];
        }
        switch (s) {
            case "true": p++; return Boolean.TRUE;
            case "false": p++; return Boolean.FALSE;
            case "null": p++; return null;
            case "this":
                p++;
                return selectors(run ? frame.self : null, run);
            case "new":
                return newExpression(run);
            case "super": {
                p++;
                expectOp(".");
                String name = ident();
                Object[] a = parseArgs(run);
                Object r = null;
                if (run) {
                    Meth m = frame.cls.supCls == null ? null : findMethod(frame.cls.supCls, name, a);
                    if (m == null) {
                        throw new Unsupported("super." + name);
                    }
                    r = invoke(m, frame.self, a);
                }
                return selectors(r, run);
            }
            case "System":
                return systemCall(run);
            default:
                break;
        }
        p++;
        if (op("(")) {
            Object[] a = parseArgs(run);
            return selectors(run ? callUnqualified(s, a) : null, run);
        }
        boolean isVariable = run && lookup(s) != null;
        if (!isVariable && op(".")) {
            if (classes.containsKey(s)) {
                return staticAccess(classes.get(s), run);
            }
            if (BUILTIN_CLASSES.contains(s)) {
                p++;
                String name = ident();
                Object v;
                if (op("(")) {
                    Object[] a = parseArgs(run);
                    v = run ? callBuiltin(s, name, a) : null;
                } else {
                    v = run ? builtinConstant(s, name) : null;
                }
                return selectors(v, run);
            }
        }
        if (!run) {
            return selectors(null, false);
        }
        Var var = lookup(s);
        if (var == null) {
            throw new Unsupported("unknown name " + s);
        }
        lastRef = refOf(var);
        return selectors(var.v, true);
    }

    private Object staticAccess(Cls c, boolean run) {
        p++;
        String name = ident();
        if (op("(")) {
            Object[] a = parseArgs(run);
            Object r = null;
            if (run) {
                Meth m = findMethod(c, name, a);
                if (m == null) {
                    throw new Unsupported("method " + name);
                }
                r = invoke(m, null, a);
            }
            return selectors(r, run);
        }
        if (!run) {
            return selectors(null, false);
        }
        Var var = findStatic(c, name);
        if (var == null) {
            throw new Unsupported("static " + name);
        }
        lastRef = refOf(var);
        return selectors(var.v, true);
    }

    private Object selectors(Object start, boolean run) {
        Object v = start;
        while (true) {
            if (op(".")) {
                p++;
                String name = ident();
                if (op("(")) {
                    Object[] a = parseArgs(run);
                    v = run ? callOn(v, name, a) : null;
                    lastRef = null;
                } else if (run) {
                    v = fieldOf(v, name);
                } else {
                    v = null;
                }
            } else if (op("[")) {
                p++;
                Object index = assign(run);
                expectOp("]");
                if (run) {
                    Arr a = (Arr) v;
                    int i = toI(index);
                    java.util.Objects.checkIndex(i, a.data.length);
                    lastRef = refOf(a, i);
                    v = a.data[i];
                } else {
                    v = null;
                    lastRef = null;
                }
            } else {
                return v;
            }
        }
    }

    private Object fieldOf(Object v, String name) {
        if (v == null) {
            throw new NullPointerException();
        }
        if (v instanceof Arr a && name.equals("length")) {
            lastRef = null;
            return a.data.length;
        }
        if (v instanceof Obj o) {
            Var var = o.fields.get(name);
            if (var == null) {
                var = findStatic(o.cls, name);
            }
            if (var != null) {
                lastRef = refOf(var);
                return var.v;
            }
        }
        throw new Unsupported("field " + name);
    }

    private Object[] parseArgs(boolean run) {
        expectOp("(");
        List<Object> list = new ArrayList<>();
        if (!op(")")) {
            do {
                if (op(",")) {
                    p++;
                }
                Object v = assign(run);
                if (run) {
                    list.add(v);
                }
            } while (op(","));
        }
        expectOp(")");
        return list.toArray();
    }

    private Object callUnqualified(String name, Object[] args) {
        Cls start = frame.self != null ? frame.self.cls : frame.cls;
        Meth m = findMethod(start, name, args);
        if (m == null && frame.cls != start) {
            m = findMethod(frame.cls, name, args);
        }
        if (m == null) {
            throw new Unsupported("method " + name);
        }
        return invoke(m, m.isStatic ? null : frame.self, args);
    }

    private Object newExpression(boolean run) {
        p++;
        String base = ident();
        if (op("<")) {
            throw new Unsupported("generics");
        }
        if (op("[")) {
            List<Integer> dims = new ArrayList<>();
            while (op("[")) {
                p++;
                if (op("]")) {
                    p++;
                    dims.add(Integer.MIN_VALUE);
                } else {
                    Object n = assign(run);
                    expectOp("]");
                    dims.add(run ? toI(n) : 0);
                }
            }
            if (op("{")) {
                String elem = base + "[]".repeat(dims.size() - 1);
                return selectors(arrayInitializer(elem, run), run);
            }
            return selectors(run ? buildArray(base, dims, 0) : null, run);
        }
        Object[] a = parseArgs(run);
        if (!run) {
            return selectors(null, false);
        }
        Object created;
        if (classes.containsKey(base)) {
            created = instantiate(classes.get(base), a);
        } else if (base.equals("Scanner")) {
            created = SCANNER;
        } else if (base.equals("String")) {
            created = new String(a.length == 0 ? "" : toStr(a[0]));
        } else {
            throw new Unsupported("new " + base);
        }
        return selectors(created, true);
    }

    private Object buildArray(String base, List<Integer> dims, int level) {
        int n = dims.get(level);
        if (n == Integer.MIN_VALUE) {
            return null;
        }
        String elem = base + "[]".repeat(dims.size() - level - 1);
        Arr a = new Arr(elem, new Object[n]);
        for (int i = 0; i < n; i++) {
            a.data[i] = level + 1 < dims.size() ? buildArray(base, dims, level + 1) : defaultValue(elem);
        }
        return a;
    }

    private Object systemCall(boolean run) {
        p++;
        expectOp(".");
        String member = ident();
        if (member.equals("in")) {
            return STDIN;
        }
        if (member.equals("out") || member.equals("err")) {
            expectOp(".");
            String method = ident();
            Object[] a = parseArgs(run);
            if (run && member.equals("out")) {
                switch (method) {
                    case "println": emit(a.length == 0 ? "\n" : printable(a[0]) + "\n"); break;
                    case "print": emit(printable(a[0])); break;
                    case "printf": case "format": emit(format(a)); break;
                    default: throw new Unsupported("System.out." + method);
                }
            }
            return null;
        }
        if (member.equals("currentTimeMillis") || member.equals("nanoTime")) {
            parseArgs(run);
            return 0L;
        }
        if (member.equals("exit")) {
            parseArgs(run);
            if (run) {
                throw new Stop();
            }
            return null;
        }
        throw new Unsupported("System." + member);
    }

    private void emit(String text) {
        out.append(text);
        if (out.length() > MAX_OUTPUT) {
            throw new Stop();
        }
    }

    private String printable(Object v) {
        if (v instanceof Arr a && a.elem.equals("char")) {
            StringBuilder sb = new StringBuilder();
            for (Object c : a.data) {
                sb.append(c);
            }
            return sb.toString();
        }
        return toStr(v);
    }

    private String format(Object[] a) {
        Object[] rest = new Object[a.length - 1];
        for (int i = 1; i < a.length; i++) {
            rest[i - 1] = a[i] instanceof Obj || a[i] instanceof Arr ? toStr(a[i]) : a[i];
        }
        return String.format(Locale.US, (String) a[0], rest);
    }

    // CALLS VALUES AND BUILT-IN CLASSES

    private Object callOn(Object recv, String name, Object[] a) {
        if (recv == null) {
            throw new NullPointerException();
        }
        if (recv instanceof String s) {
            return stringMethod(s, name, a);
        }
        if (recv instanceof Obj o) {
            Meth m = findMethod(o.cls, name, a);
            if (m != null) {
                return invoke(m, m.isStatic ? null : o, a);
            }
            switch (name) {
                case "equals": return recv == a[0];
                case "toString": return toStr(recv);
                case "hashCode": return System.identityHashCode(recv);
                default: throw new Unsupported("method " + name);
            }
        }
        if (recv == SCANNER) {
            switch (name) {
                case "nextLine": case "next": return "Hero";
                case "nextInt": return 10;
                case "nextDouble": return 1.5;
                case "nextLong": return 10L;
                case "nextBoolean": return Boolean.TRUE;
                case "hasNext": case "hasNextInt": case "hasNextLine": case "hasNextDouble": return Boolean.FALSE;
                case "close": return null;
                default: throw new Unsupported("Scanner." + name);
            }
        }
        if (recv instanceof Arr arr && name.equals("clone")) {
            return new Arr(arr.elem, arr.data.clone());
        }
        throw new Unsupported("call " + name);
    }

    private Object stringMethod(String s, String m, Object[] a) {
        switch (m) {
            case "length": return s.length();
            case "charAt": return s.charAt(toI(a[0]));
            case "isEmpty": return s.isEmpty();
            case "equals": return s.equals(a[0]);
            case "equalsIgnoreCase": return a[0] instanceof String o && s.equalsIgnoreCase(o);
            case "toUpperCase": return s.toUpperCase();
            case "toLowerCase": return s.toLowerCase();
            case "trim": return s.trim();
            case "substring": return a.length == 1 ? s.substring(toI(a[0])) : s.substring(toI(a[0]), toI(a[1]));
            case "indexOf": return s.indexOf(toStr(a[0]));
            case "contains": return s.contains(toStr(a[0]));
            case "startsWith": return s.startsWith(toStr(a[0]));
            case "endsWith": return s.endsWith(toStr(a[0]));
            case "concat": return s.concat(toStr(a[0]));
            case "compareTo": return s.compareTo((String) a[0]);
            case "replace": return s.replace(toStr(a[0]), toStr(a[1]));
            case "repeat": return s.repeat(toI(a[0]));
            case "toCharArray": {
                Object[] chars = new Object[s.length()];
                for (int i = 0; i < chars.length; i++) {
                    chars[i] = s.charAt(i);
                }
                return new Arr("char", chars);
            }
            default: throw new Unsupported("String." + m);
        }
    }

    private Object builtinConstant(String cls, String name) {
        switch (cls + "." + name) {
            case "Math.PI": return Math.PI;
            case "Math.E": return Math.E;
            case "Integer.MAX_VALUE": return Integer.MAX_VALUE;
            case "Integer.MIN_VALUE": return Integer.MIN_VALUE;
            case "Long.MAX_VALUE": return Long.MAX_VALUE;
            case "Double.MAX_VALUE": return Double.MAX_VALUE;
            default: throw new Unsupported(cls + "." + name);
        }
    }

    private Object callBuiltin(String cls, String name, Object[] a) {
        switch (cls + "." + name) {
            case "Math.abs": return a[0] instanceof Double d ? (Object) Math.abs(d) : a[0] instanceof Long l ? (Object) Math.abs(l) : (Object) Math.abs(toI(a[0]));
            case "Math.max": return minMax(a[0], a[1], true);
            case "Math.min": return minMax(a[0], a[1], false);
            case "Math.pow": return Math.pow(toD(a[0]), toD(a[1]));
            case "Math.sqrt": return Math.sqrt(toD(a[0]));
            case "Math.round": return Math.round(toD(a[0]));
            case "Math.floor": return Math.floor(toD(a[0]));
            case "Math.ceil": return Math.ceil(toD(a[0]));
            case "Math.random": return 0.5;
            case "Integer.parseInt": case "Integer.valueOf": return Integer.parseInt(toStr(a[0]));
            case "Integer.toString": return String.valueOf(toI(a[0]));
            case "Double.parseDouble": case "Double.valueOf": return Double.parseDouble(toStr(a[0]));
            case "Boolean.parseBoolean": return Boolean.parseBoolean(toStr(a[0]));
            case "String.valueOf": return toStr(a[0]);
            case "String.format": return format(a);
            case "Character.isDigit": return Character.isDigit((Character) a[0]);
            case "Character.isLetter": return Character.isLetter((Character) a[0]);
            case "Character.isUpperCase": return Character.isUpperCase((Character) a[0]);
            case "Character.isLowerCase": return Character.isLowerCase((Character) a[0]);
            case "Character.toUpperCase": return Character.toUpperCase((Character) a[0]);
            case "Character.toLowerCase": return Character.toLowerCase((Character) a[0]);
            case "Arrays.toString": {
                if (a[0] == null) {
                    return "null";
                }
                StringBuilder sb = new StringBuilder("[");
                Object[] data = ((Arr) a[0]).data;
                for (int i = 0; i < data.length; i++) {
                    sb.append(i == 0 ? "" : ", ").append(toStr(data[i]));
                }
                return sb.append(']').toString();
            }
            case "Arrays.sort": {
                Arrays.sort(((Arr) a[0]).data, (x, y) -> x instanceof String sx ? sx.compareTo((String) y) : Double.compare(toD(x), toD(y)));
                return null;
            }
            case "Arrays.fill": {
                Arr arr = (Arr) a[0];
                Arrays.fill(arr.data, coerce(arr.elem, a[1]));
                return null;
            }
            case "Arrays.copyOf": {
                Arr arr = (Arr) a[0];
                Object[] copy = new Object[toI(a[1])];
                for (int i = 0; i < copy.length; i++) {
                    copy[i] = i < arr.data.length ? arr.data[i] : defaultValue(arr.elem);
                }
                return new Arr(arr.elem, copy);
            }
            default: throw new Unsupported(cls + "." + name);
        }
    }

    private Object minMax(Object x, Object y, boolean max) {
        if (x instanceof Double || y instanceof Double) {
            return max ? Math.max(toD(x), toD(y)) : Math.min(toD(x), toD(y));
        }
        if (x instanceof Long || y instanceof Long) {
            return max ? Math.max(toL(x), toL(y)) : Math.min(toL(x), toL(y));
        }
        return max ? Math.max(toI(x), toI(y)) : Math.min(toI(x), toI(y));
    }

    // VALUES

    private static Object number(String s) {
        String u = s.replace("_", "");
        char last = Character.toLowerCase(u.charAt(u.length() - 1));
        try {
            if (last == 'l') {
                return Long.parseLong(u.substring(0, u.length() - 1));
            }
            if (last == 'f' || last == 'd') {
                return Double.parseDouble(u.substring(0, u.length() - 1));
            }
            if (u.contains(".") || u.contains("e") || u.contains("E")) {
                return Double.parseDouble(u);
            }
            return Integer.parseInt(u);
        } catch (NumberFormatException e) {
            throw new Unsupported("number " + s);
        }
    }

    private static Object defaultValue(String type) {
        switch (type) {
            case "int": case "short": case "byte": return 0;
            case "long": return 0L;
            case "double": case "float": return 0.0;
            case "boolean": return Boolean.FALSE;
            case "char": return '\0';
            default: return null;
        }
    }

    // CONVERTS VALUES
    private static Object coerce(String type, Object v) {
        if (type == null || !(v instanceof Number || v instanceof Character)) {
            return v;
        }
        switch (type) {
            case "int": case "Integer": return toI(v);
            case "short": return (int) (short) toI(v);
            case "byte": return (int) (byte) toI(v);
            case "long": case "Long": return toL(v);
            case "double": case "float": case "Double": case "Float": return toD(v);
            case "char": return v instanceof Character ? v : (Object) (char) toI(v);
            default: return v;
        }
    }

    private static int toI(Object v) { return v instanceof Character c ? c : ((Number) v).intValue(); }

    private static long toL(Object v) { return v instanceof Character c ? c : ((Number) v).longValue(); }

    private static double toD(Object v) { return v instanceof Character c ? c : ((Number) v).doubleValue(); }

    private Object arith(String op, Object a, Object b) {
        if (op.equals("+") && (a instanceof String || b instanceof String)) {
            return toStr(a) + toStr(b);
        }
        if (!(a instanceof Number || a instanceof Character) || !(b instanceof Number || b instanceof Character)) {
            throw new Unsupported("operator " + op);
        }
        if (a instanceof Double || b instanceof Double) {
            double x = toD(a), y = toD(b);
            switch (op) {
                case "+": return x + y;
                case "-": return x - y;
                case "*": return x * y;
                case "/": return x / y;
                default: return x % y;
            }
        }
        if (a instanceof Long || b instanceof Long) {
            long x = toL(a), y = toL(b);
            switch (op) {
                case "+": return x + y;
                case "-": return x - y;
                case "*": return x * y;
                case "/": return x / y;
                default: return x % y;
            }
        }
        int x = toI(a), y = toI(b);
        switch (op) {
            case "+": return x + y;
            case "-": return x - y;
            case "*": return x * y;
            case "/": return x / y;
            default: return x % y;
        }
    }

    private static Object negate(Object v) {
        if (v instanceof Double d) {
            return -d;
        }
        if (v instanceof Long l) {
            return -l;
        }
        return -toI(v);
    }

    private static Object step(Object v, int delta) {
        if (v instanceof Double d) {
            return d + delta;
        }
        if (v instanceof Long l) {
            return l + delta;
        }
        if (v instanceof Character c) {
            return (char) (c + delta);
        }
        return toI(v) + delta;
    }

    private static boolean sameValue(Object a, Object b) {
        if ((a instanceof Number || a instanceof Character) && (b instanceof Number || b instanceof Character)) {
            return toD(a) == toD(b);
        }
        return a != null && a.equals(b);
    }

    private static boolean sameThing(Object a, Object b) {
        if (a == null || b == null) {
            return a == b;
        }
        if ((a instanceof Number || a instanceof Character) && (b instanceof Number || b instanceof Character)) {
            return toD(a) == toD(b);
        }
        if (a instanceof Boolean) {
            return a.equals(b);
        }
        return a == b;                                 
    }

    private String toStr(Object v) {
        if (v instanceof Obj o) {
            Meth m = findMethod(o.cls, "toString", new Object[0]);
            if (m != null) {
                return toStr(invoke(m, o, new Object[0]));
            }
        }
        return toStrStatic(v);
    }

    private static String toStrStatic(Object v) {
        if (v instanceof Obj o) {
            return o.cls.name + "@1b6d3586";
        }
        if (v instanceof Arr a) {
            return "[" + (a.elem.equals("int") ? "I" : a.elem.equals("double") ? "D" : a.elem.equals("char") ? "C" : "Ljava.lang." + a.elem + ";") + "@15db9742";
        }
        return String.valueOf(v);
    }
}
