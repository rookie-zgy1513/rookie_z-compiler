package node;

/**
 * @Description 声明 Decl → ConstDecl | VarDecl
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class DeclNode extends Node {

    private ConstDeclNode constDeclNode;
    private VarDeclNode varDeclNode;

    public DeclNode(ConstDeclNode constDeclNode, VarDeclNode varDeclNode) {
        super(NodeType.Decl);
        this.constDeclNode = constDeclNode;
        this.varDeclNode = varDeclNode;
    }

    //Decl → ConstDecl | VarDecl
    @Override
    public void print() {
        if (constDeclNode != null) {
            constDeclNode.print();
        }
        if (varDeclNode != null) {
            varDeclNode.print();
        }
    }

    @Override
    public void visit() {
        if (constDeclNode != null) {
            constDeclNode.visit();
        }
        if (varDeclNode != null) {
            varDeclNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (constDeclNode != null) {
            constDeclNode.buildIr();
        }
        if (varDeclNode != null) {
            varDeclNode.buildIr();
        }
    }
}
