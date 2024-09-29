package node;

import token.Token;

/**
 * @Description 常量定义 ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstDefNode extends Node {

    private Token identToken;
    private Token lBrack;
    private ConstExpNode constExpNode;
    private Token rBrack;
    private Token assignToken;
    private ConstInitValNode constInitValNode;

    public ConstDefNode(Token identToken,
                        Token lBrack, ConstExpNode constExpNode, Token rBrack,
                        Token assignToken, ConstInitValNode constInitValNode) {
        super(NodeType.ConstDef);
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.constExpNode = constExpNode;
        this.rBrack = rBrack;
        this.assignToken = assignToken;
        this.constInitValNode = constInitValNode;
    }

    //ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            constExpNode.print();
            rBrack.print();
        }
        assignToken.print();
        constInitValNode.print();
        printNodeType();
    }
}
