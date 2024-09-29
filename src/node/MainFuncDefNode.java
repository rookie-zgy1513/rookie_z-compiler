package node;

import token.Token;

/**
 * @Description 主函数定义 MainFuncDef → 'int' 'main' '(' ')' Block
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class MainFuncDefNode extends Node {

    private Token intToken;
    private Token mainToken;
    private Token lParent;
    private Token rParent;
    private BlockNode blockNode;

    public MainFuncDefNode(Token intToken, Token mainToken,
                           Token lParent, Token rParent,
                           BlockNode blockNode) {
        super(NodeType.MainFuncDef);
        this.intToken = intToken;
        this.mainToken = mainToken;
        this.lParent = lParent;
        this.rParent = rParent;
        this.blockNode = blockNode;
    }

    //MainFuncDef → 'int' 'main' '(' ')' Block
    @Override
    public void print() {
        intToken.print();
        mainToken.print();
        lParent.print();
        rParent.print();
        blockNode.print();
        printNodeType();
    }
}
