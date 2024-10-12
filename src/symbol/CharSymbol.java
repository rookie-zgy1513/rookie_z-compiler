package symbol;

import node.Node;

/**
 * @Description ConstChar / Char
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public class CharSymbol extends Symbol {

    private int dim;        // 数组维数 0 1
    private String ifArray;

    public CharSymbol(String name, SymbolType type, int declLineNum, Node node, int dim) {
        super(name, type, declLineNum, node);
        this.dim = dim;
        if (dim > 0) {
            ifArray = "Array";
        } else {
            ifArray = "";
        }
    }

    public int getDim() {
        return dim;
    }

    @Override
    public String toString() {
        return this.name + " " + this.type + this.ifArray;
    }

}
