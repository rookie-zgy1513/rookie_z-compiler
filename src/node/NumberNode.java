package node;

import token.Token;

/**
 * @Description 数值 Number → IntConst
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class NumberNode extends Node{

    private Token intConstToken;
    private Token hexConstToken;
    private Token floatConstToken;

    public NumberNode(Token intConstToken, Token hexConstToken, Token floatConstToken) {
        super(NodeType.Number);
        this.intConstToken = intConstToken;
        this.hexConstToken = hexConstToken;
        this.floatConstToken = floatConstToken;
    }

    public Token getIntConstToken() {
        return intConstToken;
    }

    public Token getHexConstToken() {
        return hexConstToken;
    }


    @Override
    public void print() {
        if (intConstToken != null) {
            intConstToken.print();
        }
        if (hexConstToken != null) {
            hexConstToken.print();
        } if (floatConstToken != null) {
            floatConstToken.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {

    }
}
