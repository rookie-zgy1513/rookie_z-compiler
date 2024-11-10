package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 函数实参表 FuncRParams → Exp { ',' Exp }
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class FuncRParamsNode extends Node {

    private ArrayList<ExpNode> expNodes;
    private ArrayList<Token> commas;

    public FuncRParamsNode(ArrayList<ExpNode> expNodes, ArrayList<Token> commas) {
        super(NodeType.FuncRParams);
        this.expNodes = expNodes;
        this.commas = commas;
    }

    public ArrayList<ExpNode> getExpNodes() {
        return expNodes;
    }

    @Override
    public void print() {
        expNodes.get(0).print();
        for (int i = 0; i < commas.size(); i++) {
            commas.get(i).print();
            expNodes.get(i + 1).print();
        }
        printNodeType();
    }


    @Override
    public void visit() {
        for (ExpNode expNode : expNodes) {
            expNode.visit();
        }
    }

    @Override
    public void buildIr() {

    }
}
