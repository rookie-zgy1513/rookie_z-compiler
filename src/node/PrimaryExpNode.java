package node;

import symbol.SymbolType;
import token.Token;

/**
 * @Description 基本表达式 PrimaryExp → '(' Exp ')' | LVal | Number | Character
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class PrimaryExpNode extends Node {
    private Token lParent;
    private ExpNode expNode;
    private Token rParent;
    private LValNode lValNode;
    private NumberNode numberNode;
    private CharacterNode characterNode;

    public PrimaryExpNode(Token lParent, ExpNode expNode, Token rParent, LValNode lValNode, NumberNode numberNode, CharacterNode characterNode) {
        super(NodeType.PrimaryExp);
        this.lParent = lParent;
        this.expNode = expNode;
        this.rParent = rParent;
        this.lValNode = lValNode;
        this.numberNode = numberNode;
        this.characterNode = characterNode;
    }

    public int getDim() {
        if (lParent != null) {
            return expNode.getDim();
        } else if (lValNode != null) {
            return lValNode.getDim();
        } else {
            return 0;
        }
    }

    public SymbolType getType() {
        if (lValNode != null) {
            return lValNode.getType();
        }
        return null;
    }

    @Override
    public void print() {
        if (lParent != null) {
            lParent.print();
            expNode.print();
            rParent.print();
        } else if (lValNode != null) {
            lValNode.print();
        } else if (numberNode != null) {
            numberNode.print();
        } else {
            characterNode.print();
        }
        printNodeType();
    }

    //  基本表达式 PrimaryExp → '(' Exp ')' | LVal | Number | Character// j
    @Override
    public void visit() {
        if (lParent != null) {
            expNode.visit();
        } else if (lValNode != null) {
            lValNode.visit();
        }
    }

}
