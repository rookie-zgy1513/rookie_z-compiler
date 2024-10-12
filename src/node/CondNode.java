package node;

/**
 * @Description 条件表达式 Cond → LOrExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class CondNode extends Node {
    private LOrExpNode lOrExpNode;

    public CondNode(LOrExpNode lOrExpNode) {
        super(NodeType.Cond);
        this.lOrExpNode = lOrExpNode;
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
}
