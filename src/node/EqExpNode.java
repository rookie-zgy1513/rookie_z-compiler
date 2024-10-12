package node;

import token.Token;

/**
 * @Description 相等性表达式 EqExp → RelExp | EqExp ('==' | '!=') RelExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class EqExpNode extends Node{

    private EqExpNode eqExpNode;
    private Token judgeToken;
    private RelExpNode relExpNode;

    public EqExpNode(EqExpNode eqExpNode, RelExpNode relExpNode, Token judgeToken) {
        super(NodeType.EqExp);
        this.eqExpNode = eqExpNode;
        this.judgeToken = judgeToken;
        this.relExpNode = relExpNode;
    }

    //EqExp → RelExp | EqExp ('==' | '!=') RelExp
    @Override
    public void print() {
        if (judgeToken == null) {
            relExpNode.print();
        } else {
            eqExpNode.print();
            judgeToken.print();
            relExpNode.print();
        }
        printNodeType();
    }

    @Override
    public void visit() {
        if (judgeToken == null) {
            relExpNode.visit();
        } else {
            eqExpNode.visit();
            relExpNode.visit();
        }
    }
}
