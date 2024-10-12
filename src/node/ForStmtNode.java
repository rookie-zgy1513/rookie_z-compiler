package node;

import error.ErrorUtil;
import token.Token;

/**
 * @Description 语句 ForStmt → LVal '=' Exp
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ForStmtNode extends  Node{

    private LValNode lValNode;
    private Token assignToken;
    private ExpNode expNode;

    public ForStmtNode(LValNode lValNode, Token assignToken, ExpNode expNode) {
        super(NodeType.ForStmt);
        this.lValNode = lValNode;
        this.assignToken = assignToken;
        this.expNode = expNode;
    }

    //ForStmt → LVal '=' Exp
    @Override
    public void print() {
        lValNode.print();
        assignToken.print();
        expNode.print();
        printNodeType();
    }

    //  语句 ForStmt → LVal '=' Exp // h
    @Override
    public void visit() {
        ErrorUtil.handleConstAssignError(lValNode.getIdentToken());
        lValNode.visit();
        expNode.visit();
    }
}
