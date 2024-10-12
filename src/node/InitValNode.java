package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 变量初值 InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class InitValNode extends Node {

    private ExpNode expNode;
    private Token lBrace;
    private ArrayList<ExpNode> expNodes;
    private ArrayList<Token> commas;
    private Token rBrace;
    private Token stringConstToken;

    public InitValNode(ExpNode expNode, Token lBrace, ArrayList<ExpNode> expNodes, ArrayList<Token> commas, Token rBrace, Token stringConstToken) {
        super(NodeType.InitVal);
        this.expNode = expNode;
        this.lBrace = lBrace;
        this.expNodes = expNodes;
        this.commas = commas;
        this.rBrace = rBrace;
        this.stringConstToken = stringConstToken;
    }

    // InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
    @Override
    public void print() {
        if (expNode != null) {
            expNode.print();
        } else if (stringConstToken != null) {
            stringConstToken.print();
        } else {
            if (lBrace != null) {
                lBrace.print();
                if (!expNodes.isEmpty()) {
                    expNodes.get(0).print();
                    if (!commas.isEmpty()) {
                        for (int i = 0; i < commas.size(); i++) {
                            commas.get(i).print();
                            expNodes.get(i + 1).print();
                        }
                    }
                }
                rBrace.print();
            }
        }
        printNodeType();
    }

    //  变量初值 InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
    @Override
    public void visit() {
        if (lBrace != null) {
            if (!expNodes.isEmpty()) {
                for (ExpNode expNode : expNodes) {
                    expNode.visit();
                }
            }
        } else if (expNode != null) {
            expNode.visit();
        }
    }
}
