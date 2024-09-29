package node;

import token.Token;

/**
 * @Description 函数定义 FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncDefNode extends Node {

    private FuncTypeNode funcTypeNode;
    private Token identToken;
    private Token lParen;
    private FuncFParamsNode funcFParamsNode;
    private Token rParent;
    private BlockNode blockNode;

    public FuncDefNode(FuncTypeNode funcTypeNode, Token identToken,
                       Token lParen, FuncFParamsNode funcFParamsNode, Token rParent,
                       BlockNode blockNode) {
        super(NodeType.FuncDef);
        this.funcTypeNode = funcTypeNode;
        this.identToken = identToken;
        this.lParen = lParen;
        this.funcFParamsNode = funcFParamsNode;
        this.rParent = rParent;
        this.blockNode = blockNode;
    }

    //FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
    @Override
    public void print() {
        funcTypeNode.print();
        identToken.print();
        lParen.print();
        if (funcFParamsNode != null) {
            funcFParamsNode.print();
        }
        rParent.print();
        blockNode.print();
        printNodeType();
    }
}
