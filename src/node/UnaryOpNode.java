package node;

import token.Token;

/**
 * @Description 单目运算符 UnaryOp → '+' | '−' | '!'
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class UnaryOpNode extends Node {

    private Token opToken;

    public UnaryOpNode(Token opToken) {
        super(NodeType.UnaryOp);
        this.opToken = opToken;
    }

    public Token getOpToken() {
        return opToken;
    }

    @Override
    public void print() {
        opToken.print();
        printNodeType();
    }

    @Override
    public void visit() {

    }

    @Override
    public void buildIr() {

    }
}
