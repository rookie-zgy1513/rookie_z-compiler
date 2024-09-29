package node;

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
}
