package node;

import token.Token;

/**
 * @Description 数值 Number → IntConst
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class NumberNode extends Node{

    private Token intConstToken;

    public NumberNode(Token intConstToken) {
        super(NodeType.Number);
        this.intConstToken = intConstToken;
    }

    public Token getIntConstToken() {
        return intConstToken;
    }

    @Override
    public void print() {
        intConstToken.print();
        printNodeType();
    }

    @Override
    public void visit() {

    }
}
