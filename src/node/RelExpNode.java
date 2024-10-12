package node;

import token.Token;

/**
 * @Description 关系表达式 RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class RelExpNode extends Node {

    private RelExpNode relExpNode;
    private Token relToken;
    private AddExpNode addExpNode;

    public RelExpNode(RelExpNode relExpNode, Token relToken, AddExpNode addExpNode) {
        super(NodeType.RelExp);
        this.relExpNode = relExpNode;
        this.relToken = relToken;
        this.addExpNode = addExpNode;
    }

    //RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
    @Override
    public void print() {
        if (relExpNode == null) {
            addExpNode.print();
        } else {
            relExpNode.print();
            relToken.print();
            addExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (relToken == null) {
            addExpNode.visit();
        } else {
            relExpNode.visit();
            addExpNode.visit();
        }
    }
}
