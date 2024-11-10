package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 变量声明 VarDecl → BType VarDef { ',' VarDef } ';'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class VarDeclNode extends Node {

    private BTypeNode bTypeNode;
    private ArrayList<VarDefNode> varDefNodes;
    private ArrayList<Token> commas;
    private Token semicnToken;

    public VarDeclNode(BTypeNode bTypeNode,
                       ArrayList<VarDefNode> varDefNodes, ArrayList<Token> commas,
                       Token semicnToken) {
        super(NodeType.VarDecl);
        this.bTypeNode = bTypeNode;
        this.varDefNodes = varDefNodes;
        this.commas = commas;
        this.semicnToken = semicnToken;
    }

    //VarDecl → BType VarDef { ',' VarDef } ';'
    @Override
    public void print() {
        bTypeNode.print();
        varDefNodes.get(0).print();
        for (int i = 0; i < commas.size(); i++) {
            commas.get(i).print();
            varDefNodes.get(i + 1).print();
        }
        semicnToken.print();
        printNodeType();
    }

    // 变量声明    VarDecl → BType VarDef { ',' VarDef } ';' // i
    @Override
    public void visit() {
        for (VarDefNode varDefNode : varDefNodes) {
            varDefNode.visit();
        }
    }

    @Override
    public void buildIr() {
        for (VarDefNode varDefNode : varDefNodes) {
            varDefNode.buildIr();
        }
    }
}
