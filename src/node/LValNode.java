package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 左值表达式 LVal → Ident ['[' Exp ']']
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LValNode extends Node {

    private Token identToken;
    private Token lBrack;
    private ExpNode expNode;
    private Token rBrack;

    public LValNode(Token identToken, Token lBrack, ExpNode expNode, Token rbrack) {
        super(NodeType.LVal);
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.expNode = expNode;
        this.rBrack = rbrack;
    }

    public Token getIdentToken() {
        return identToken;
    }

    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            expNode.print();
            rBrack.print();
        }
        printNodeType();
    }
}
