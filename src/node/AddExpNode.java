package node;

import symbol.SymbolType;
import token.Token;

/**
 * @Description 加减表达式 AddExp → MulExp | AddExp ('+' | '−') MulExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class AddExpNode extends Node{

    private AddExpNode addExpNode;
    private Token opToken;
    private MulExpNode mulExpNode;
    public AddExpNode(AddExpNode addExpNode, Token opToken, MulExpNode mulExpNode) {
        super(NodeType.AddExp);
        this.addExpNode = addExpNode;
        this.opToken = opToken;
        this.mulExpNode = mulExpNode;
    }

    public int getDim() {
        return mulExpNode.getDim();
    }

    public SymbolType getType() {
        return mulExpNode.getType();
    }

    // AddExp → MulExp | AddExp ('+' | '−') MulExp
    @Override
    public void print() {
        if (opToken == null) {
            mulExpNode.print();
        } else {
            addExpNode.print();
            opToken.print();
            mulExpNode.print();
        }
        printNodeType();
    }

    //  加减表达式 AddExp → MulExp | AddExp ('+' | '−') MulExp
    @Override
    public void visit() {
        if (opToken == null) {
            mulExpNode.visit();
        } else {
            addExpNode.visit();
            mulExpNode.visit();
        }
    }

}
