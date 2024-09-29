package node;

import token.Token;

/**
 * @Description 一元表达式 UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class UnaryExpNode extends Node {

    private PrimaryExpNode primaryExpNode;
    private Token identToken;
    private Token lParent;
    private FuncRParamsNode funcRParamsNode;
    private Token rParent;
    private UnaryOpNode unaryOpNode;
    private UnaryExpNode unaryExpNode;

    public UnaryExpNode(PrimaryExpNode primaryExpNode, Token identToken,
                        Token lParent, FuncRParamsNode funcRParamsNode, Token rParent,
                        UnaryOpNode unaryOpNode, UnaryExpNode unaryExpNode) {
        super(NodeType.UnaryExp);
        this.primaryExpNode = primaryExpNode;
        this.identToken = identToken;
        this.lParent = lParent;
        this.funcRParamsNode = funcRParamsNode;
        this.rParent = rParent;
        this.unaryOpNode = unaryOpNode;
        this.unaryExpNode = unaryExpNode;
    }

    @Override
    public void print() {
        if (primaryExpNode != null) {
            primaryExpNode.print();
        } else if (identToken != null) {
            identToken.print();
            lParent.print();
            if (funcRParamsNode != null) {
                funcRParamsNode.print();
            }
            rParent.print();
        } else {
            unaryOpNode.print();
            unaryExpNode.print();
        }
        printNodeType();
    }
}
