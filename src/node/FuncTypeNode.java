package node;

import token.Token;

/**
 * @Description 函数类型 FuncType → 'void' | 'int' | 'char'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncTypeNode extends Node {

    private Token funcType;

    public FuncTypeNode(Token funcType) {
        super(NodeType.FuncType);
        this.funcType = funcType;
    }

    @Override
    public void print() {
        funcType.print();
        printNodeType();
    }
}
