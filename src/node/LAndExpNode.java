package node;

import token.Token;

/**
 * @Description 逻辑与表达式 LAndExp → EqExp | LAndExp '&&' EqExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LAndExpNode extends Node {

    private LAndExpNode lAndExpNode;
    private Token andToken;
    private EqExpNode eqExpNode;

    public LAndExpNode(LAndExpNode lAndExpNode, Token andToken, EqExpNode eqExpNode) {
        super(NodeType.LAndExp);
        this.lAndExpNode = lAndExpNode;
        this.andToken = andToken;
        this.eqExpNode = eqExpNode;
    }

    //LAndExp → EqExp | LAndExp '&&' EqExp
    @Override
    public void print() {
        if (lAndExpNode == null) {
            eqExpNode.print();
        } else {
            lAndExpNode.print();
            andToken.print();
            eqExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (andToken == null) {
            eqExpNode.visit();
        } else {
            lAndExpNode.visit();
            eqExpNode.visit();
        }
    }
}
