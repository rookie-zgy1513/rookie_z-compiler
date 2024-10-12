package node;

/**
 * @Description 语句块项 BlockItem → Decl | Stmt
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class BlockItemNode extends Node {

    private DeclNode declNode;
    private StmtNode stmtNode;

    public BlockItemNode(DeclNode declNode, StmtNode stmtNode) {
        super(NodeType.BlockItem);
        this.declNode = declNode;
        this.stmtNode = stmtNode;
    }

    public StmtNode getStmtNode() {
        return stmtNode;
    }

    //BlockItem → Decl | Stmt
    @Override
    public void print() {
        if (declNode != null) {
            declNode.print();
        } else {
            if (stmtNode != null) {
                stmtNode.print();
            }
        }
    }

    @Override
    public void visit() {
        if (declNode != null) {
            declNode.visit();
        } else {
            stmtNode.visit();
        }
    }
}
