package symbol;

import node.Node;

import java.util.*;

/**
 * @Description 栈式符号表
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class SymbolTableStack {

    private Stack<SymbolTable> stack;
    private static TreeMap<Integer, ArrayList<Symbol>> visitResults = new TreeMap<>();
    private static Integer regionIndex = 1;

    private SymbolTableStack() {
        this.stack = new Stack<>();
    }

    private static SymbolTableStack instance = new SymbolTableStack();

    public static SymbolTableStack getInstance() {
        return instance;
    }

    // ====================== 栈操作=======================

    public static SymbolTable peek() {
        if (instance.stack.empty()) {
            return null;
        }
        return instance.stack.peek();
    }

    public static void stackPush(SymbolTable symbolTable) {
        if (!instance.stack.empty()) {
            peek().addSon(symbolTable);
        }
        instance.stack.push(symbolTable);
    }

    public static void nodePush(Node node) {
        regionIndex++;
        stackPush(new SymbolTable(peek(), node, regionIndex));
    }

    public static void pop() {
        instance.stack.pop();
    }

    public static void addSymbolToPeek(Symbol symbol) {
        peek().addSymbol(symbol);
        Integer index = peek().getRegionIndex();
        if (!visitResults.containsKey(index)) {
            ArrayList<Symbol> symbols = new ArrayList<>();
            symbols.add(symbol);
            visitResults.put(index, symbols);
            //System.out.println("成功向符号表中添加元素 " + index + " " + symbol);
        } else {
            visitResults.get(index).add(symbol);
            //System.out.println("成功向符号表中添加元素 " + index + " " + symbol);
        }
    }

    public static TreeMap<Integer, ArrayList<Symbol>> getVisitResults() {
        return visitResults;
    }

    public static void outputResult() {
        for (Map.Entry<Integer, ArrayList<Symbol>> entry : visitResults.entrySet()) {
            Integer key = entry.getKey();
            ArrayList<Symbol> symbols = entry.getValue();
            for (Symbol symbol : symbols) {
                System.out.println(key + "  - " + symbol);
            }
        }
    }

    // ================= 栈查找 =================
    // 检测栈顶符号表是否包含指定名称的元素
    public static boolean peekHasSymbol(String name) {
        return peek().hasSymbol(name);
    }

    // 在整个栈内查找并返回第一个指定名称指定类型的元素
    public static Symbol getSymbol(String name, SymbolType symbolType) {
        Symbol symbol;
        for (int i = instance.stack.size() - 1; i >= 0; i--) {
            symbol = instance.stack.get(i).getSymbol(name, symbolType);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    // 检查整个栈内是否包含指定名称的元素
    public static boolean stackHasSymbol(String name) {
        for (SymbolTable symbolTable : instance.stack) {
            if (symbolTable.hasSymbol(name)) {
                return true;
            }
        }
        return false;
    }

    public static boolean stackHasSymbolSameType(String name, SymbolType symbolType) {
        for (int i = instance.stack.size() - 1; i >= 0; i--) {
            Symbol symbol = instance.stack.get(i).getSymbol(name, null);
            if (symbol != null) {
                if (symbolType == SymbolType.Const) {
                    return symbol.type.isConst();
                } else {
                    return symbol.type == symbolType;
                }
            }
        }
        return false;
    }

    // ================= 循环工具 =================

    // 记录当前所在的循环深度
    private int loopDepth = 0;

    public static boolean inLoop() {
        return instance.loopDepth > 0;
    }

    public static void enterLoop() {
        instance.loopDepth++;
    }

    public static void exitLoop() {
        instance.loopDepth = instance.loopDepth > 0 ? instance.loopDepth - 1 : 0;
    }

    // ================= 函数工具 =================

    // 记录当前是否在一个无返回值的函数内部
    private boolean noReturn = false;

    public static boolean ifNoReturn() {
        return instance.noReturn;
    }

    public static void setIfReturn(boolean inVoidFunc) {
        instance.noReturn = inVoidFunc;
    }

}
