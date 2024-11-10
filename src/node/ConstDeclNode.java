package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 常量声明 ConstDecl → 'const' BType ConstDef { ',' ConstDef } ';'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstDeclNode extends Node {

    private Token constToken;
    private BTypeNode bTypeNode;
    private ArrayList<Token> commas;
    private ArrayList<ConstDefNode> constDefNodes;
    private Token semicnToken;

    public ConstDeclNode(Token constToken, BTypeNode bTypeNode,
                         ArrayList<ConstDefNode> constDefNodes, ArrayList<Token> commas,
                         Token semicnToken) {
        super(NodeType.ConstDecl);
        this.constToken = constToken;
        this.bTypeNode = bTypeNode;
        this.constDefNodes = constDefNodes;
        this.commas = commas;
        this.semicnToken = semicnToken;
    }

    //ConstDecl → 'const' BType ConstDef { ',' ConstDef } ';'
    @Override
    public void print() {
        constToken.print();
        bTypeNode.print();
        constDefNodes.get(0).print();
        for (int i = 0; i < commas.size(); i++) {
            commas.get(i).print();
            constDefNodes.get(i + 1).print();
        }
        semicnToken.print();
        printNodeType();
    }

    //  ConstDecl → 'const' BType ConstDef { ',' ConstDef } ';' // i
    @Override
    public void visit() {
        for (ConstDefNode constDefNode : constDefNodes) {
            constDefNode.visit();
        }
    }

    @Override
    public void buildIr() {
        for (ConstDefNode constDefNode : constDefNodes) {
            constDefNode.buildIr();
        }
    }
}
