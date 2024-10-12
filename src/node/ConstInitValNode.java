package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 常量初值 ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' | StringConst
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstInitValNode extends Node {

    private ConstExpNode constExpNode;
    private Token lBrace;
    private ArrayList<ConstExpNode> constExpNodes;
    private ArrayList<Token> commas;
    private Token rBrace;
    private Token stringConstToken;

    public ConstInitValNode(ConstExpNode constExpNode,
                            Token lBrace, ArrayList<ConstExpNode> constExpNodes, ArrayList<Token> commas, Token rBrace,
                            Token stringConstToken) {
        super(NodeType.ConstInitVal);
        this.constExpNode = constExpNode;
        this.lBrace = lBrace;
        this.constExpNodes = constExpNodes;
        this.commas = commas;
        this.rBrace = rBrace;
        this.stringConstToken = stringConstToken;
    }

    //ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' | StringConst
    @Override
    public void print() {
        if (constExpNode != null) {
            constExpNode.print();
        } else if (stringConstToken != null) {
            stringConstToken.print();
        } else {
            if (lBrace != null) {
                lBrace.print();
                if (!constExpNodes.isEmpty()) {
                    constExpNodes.get(0).print();
                    if (!commas.isEmpty()) {
                        for (int i = 0; i < commas.size(); i++) {
                            commas.get(i).print();
                            constExpNodes.get(i + 1).print();
                        }
                    }
                }
                rBrace.print();
            }
        }
        printNodeType();
    }

    //  常量初值 ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' |
    //StringConst
    @Override
    public void visit() {
        if (lBrace != null) {
            if (!constExpNodes.isEmpty()) {
                for (ConstExpNode constExpNode : constExpNodes) {
                    constExpNode.visit();
                }
            }
        } else if (constExpNode != null) {
            constExpNode.visit();
        }
    }
}
