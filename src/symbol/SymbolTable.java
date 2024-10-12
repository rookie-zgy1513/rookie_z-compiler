package symbol;

import node.Node;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.TreeMap;

/**
 * @Description 作用域的符号表
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class SymbolTable {

    private final TreeMap<String, Symbol> symbolMap;    //TreeMap提高检索速度
    private final SymbolTable fatherSymbolTable;    // 所属的父符号表
    private final ArrayList<SymbolTable> sonSymbolTables;   // 所有子符号表
    private final Node node;    // 由此语法树成分开始新建此符号表
    private Integer regionIndex;

    public SymbolTable(SymbolTable fatherSymbolTable, Node node, Integer regionIndex) {
        this.symbolMap = new TreeMap<>();
        this.fatherSymbolTable = fatherSymbolTable;
        this.sonSymbolTables = new ArrayList<>();
        this.node = node;
        this.regionIndex = regionIndex;
    }

    private static final SymbolTable rootSymbolTable = new SymbolTable(null, null, 1);

    public static SymbolTable getRootSymbolTable() {
        return rootSymbolTable;
    }

    public void addSymbol(Symbol symbol) {
        symbolMap.put(symbol.name, symbol);
    }

    public boolean hasSymbol(String name) {
        return symbolMap.containsKey(name);
    }

    //  同时查找Symbol的Type
    public boolean hasSymbolSameType(String name, SymbolType symbolType) {
        if (!symbolMap.containsKey(name)) {
            return false;
        }
        Symbol symbol = symbolMap.get(name);
        return symbol != null && symbol.type == symbolType;
    }

    // 获取指定名称指定类型的符号, symbolType为空时不检索类型
    public Symbol getSymbol(String name, SymbolType symbolType) {
        if (!symbolMap.containsKey(name)) {
            return null;
        }
        Symbol symbol = symbolMap.get(name);
        if (symbolType == null) {
            return symbol;
        } else {
            if (symbol != null && symbol.type == symbolType) {
                return symbol;
            }
            return null;
        }
    }

    public void addSon(SymbolTable symbolTable) {
        sonSymbolTables.add(symbolTable);
    }

    public void setRegionIndex(Integer regionIndex) {
        this.regionIndex = regionIndex;
    }

    public Integer getRegionIndex() {
        return regionIndex;
    }

    public void bfsPrintSymbols(SymbolTable root) {
        if (root == null) {
            return;
        }
        Integer index = 1;

        Queue<SymbolTable> queue = new LinkedList<>();

        root.setRegionIndex(index);
        queue.add(root);


        while (!queue.isEmpty()) {

            SymbolTable currentTable = queue.poll();

            index = currentTable.getRegionIndex();
            for (Symbol symbol : currentTable.symbolMap.values()) {
                System.out.println("Depth: " + regionIndex + ", Symbol: " + symbol);
            }
            index++;

            for (SymbolTable sonTable : currentTable.sonSymbolTables) {
                sonTable.setRegionIndex(index);
                queue.add(sonTable);
            }
        }
    }
}
