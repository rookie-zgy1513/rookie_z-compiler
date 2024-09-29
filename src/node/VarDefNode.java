package node;

import token.Token;

/**
 * @Description 变量定义 VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class VarDefNode extends Node {

    private Token identToken;
    private Token lBracketToken;
    private ConstExpNode constExpNode;
    private Token rBracketToken;
    private Token assignToken;
    private InitValNode initValNode;

    public VarDefNode(Token identToken,
                      Token lBracketToken, ConstExpNode constExpNode, Token rBracketToken,
                      Token assignToken, InitValNode initValNode) {
        super(NodeType.VarDef);
        this.identToken = identToken;
        this.lBracketToken = lBracketToken;
        this.constExpNode = constExpNode;
        this.rBracketToken = rBracketToken;
        this.assignToken = assignToken;
        this.initValNode = initValNode;
    }

    //VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
    @Override
    public void print() {
        identToken.print();
        if (lBracketToken != null) {
            lBracketToken.print();
            constExpNode.print();
            rBracketToken.print();
        }
        if (assignToken != null) {
            assignToken.print();
            initValNode.print();
        }
        printNodeType();
    }
}
