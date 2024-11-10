package node;

import ir.values.BasicBlock;

/**
 * @Description 条件表达式 Cond → LOrExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class CondNode extends Node {
    private LOrExpNode lOrExpNode;

    private BasicBlock trueBranch;
    private BasicBlock falseBranch;

    public CondNode(LOrExpNode lOrExpNode) {
        super(NodeType.Cond);
        this.lOrExpNode = lOrExpNode;
    }

    public void setTrueBranch(BasicBlock trueBranch) {
        this.trueBranch = trueBranch;
    }

    public void setFalseBranch(BasicBlock falseBranch) {
        this.falseBranch = falseBranch;
    }

    //Cond → LOrExp
    @Override
    public void print() {
        lOrExpNode.print();
        printNodeType();
    }

    @Override
    public void visit() {
        lOrExpNode.visit();
    }

    @Override
    public void buildIr() {
        lOrExpNode.setTrueBranch(trueBranch);
        lOrExpNode.setFalseBranch(falseBranch);
        lOrExpNode.buildIr();
    }
}
