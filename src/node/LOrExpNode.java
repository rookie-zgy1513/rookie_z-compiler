package node;

import token.Token;

/**
 * @Description 逻辑或表达式 LOrExp → LAndExp | LOrExp '||' LAndExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LOrExpNode extends Node{

    private LOrExpNode lOrExpNode;
    private Token orToken;
    private LAndExpNode lAndExpNode;
    public LOrExpNode(LOrExpNode lOrExpNode, LAndExpNode lAndExpNode, Token orToken) {
        super(NodeType.LOrExp);
        this.lOrExpNode = lOrExpNode;
        this.lAndExpNode = lAndExpNode;
        this.orToken = orToken;
    }

    //LOrExp → LAndExp | LOrExp '||' LAndExp
    @Override
    public void print() {
        if (orToken == null) {
            lAndExpNode.print();
        } else {
            lOrExpNode.print();
            orToken.print();
            lAndExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (orToken == null) {
            lAndExpNode.visit();
        } else {
            lOrExpNode.visit();
            lAndExpNode.visit();
        }
    }
}
