package symbol;

import node.Node;

import java.util.ArrayList;

/**
 * @Description 函数符号
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class FuncSymbol extends Symbol {
    public enum ReturnType {
        Int, Char, Void;
    }

    private ReturnType returnType;
    private ArrayList<Symbol> params;    // 参数符号列表

    public FuncSymbol(String name, int declLineNum, Node node,
                      ReturnType returnType, ArrayList<Symbol> params) {
        super(name, SymbolType.Func, declLineNum, node);
        this.returnType = returnType;
        this.params = params;
    }

    public ReturnType getReturnType() {
        return returnType;
    }

    public SymbolType transReturnType2Type() {
        if (returnType == ReturnType.Int) {
            return SymbolType.Int;
        } else if (returnType == ReturnType.Char) {
            return SymbolType.Char;
        } else {
            return null;
        }
    }

    public ArrayList<Symbol> getParams() {
        return params;
    }

    @Override
    public String toString() {
        return this.name + " " + this.returnType + this.type;
    }
}
