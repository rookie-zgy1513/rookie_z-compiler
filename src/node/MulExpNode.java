package node;

import symbol.SymbolType;
import token.Token;

/**
 * @Description 乘除模表达式 MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class MulExpNode extends Node {

    private UnaryExpNode unaryExpNode;
    private Token opToken;
    private MulExpNode mulExpNode;

    public MulExpNode(UnaryExpNode unaryExpNode, Token opToken, MulExpNode mulExpNode) {
        super(NodeType.MulExp);
        this.unaryExpNode = unaryExpNode;
        this.opToken = opToken;
        this.mulExpNode = mulExpNode;
    }

    public int getDim() {
        return unaryExpNode.getDim();
    }

    public SymbolType getType() {
        return unaryExpNode.getType();
    }

    // MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
    @Override
    public void print() {
        if (opToken == null) {
            unaryExpNode.print();
        } else {
            mulExpNode.print();
            opToken.print();
            unaryExpNode.print();
        }
        printNodeType();
    }

    //  乘除模表达式 MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
    @Override
    public void visit() {
        if (opToken == null) {
            unaryExpNode.visit();
        } else {
            mulExpNode.visit();
            unaryExpNode.visit();
        }
    }

}
