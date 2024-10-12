package symbol;

import node.Node;

/**
 * @Description 符号
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class Symbol {
    public String name;        // 符号名
    public SymbolType type;    // 符号类型
    public int declLineNum;    // 声明的行号
    public Node node;      // 加入符号表时，其对应的语法树中的成分

    public Symbol(String name, SymbolType type, int declLineNum, Node node) {
        this.name = name;
        this.type = type;
        this.declLineNum = declLineNum;
        this.node = node;
    }

    public int getSymbolDim() {
        if (this instanceof FuncSymbol) {
            return -2;
        } else if (this instanceof NumSymbol) {
             return ((NumSymbol)this).getDim();
        } else if (this instanceof CharSymbol) {
            return ((CharSymbol)this).getDim();
        } else {
            return -2;
        }
    }

    // 仅做调试用
    @Override
    public String toString () {
        return this.declLineNum + " " + this.name + " " + this.type;
    }
}
