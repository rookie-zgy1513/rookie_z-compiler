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

    public NumberNode(Token intConstToken, Token hexConstToken) {
        super(NodeType.Number);
        this.intConstToken = intConstToken;
        this.hexConstToken = hexConstToken;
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
        }
        printNodeType();
    }
}
