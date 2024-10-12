package node;

import token.Token;

import java.util.ArrayList;

/**
 * @Description 函数形参表 FuncFParams → FuncFParam { ',' FuncFParam }
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncFParamsNode extends Node {

    private ArrayList<FuncFParamNode> funcFParamNodes;
    private ArrayList<Token> commas;

    public FuncFParamsNode(ArrayList<FuncFParamNode> funcFParamNodes, ArrayList<Token> commas) {
        super(NodeType.FuncFParams);
        this.funcFParamNodes = funcFParamNodes;
        this.commas = commas;
    }

    public ArrayList<FuncFParamNode> getFuncFParamNodes() {
        return funcFParamNodes;
    }

    //FuncFParams → FuncFParam { ',' FuncFParam }
    @Override
    public void print() {
        funcFParamNodes.get(0).print();
        if (!commas.isEmpty()) {
            for (int i = 0; i < commas.size(); i++) {
                commas.get(i).print();
                funcFParamNodes.get(i + 1).print();
            }
        }
        printNodeType();
    }

    @Override
    public void visit() {
        for (FuncFParamNode funcFParamNode : funcFParamNodes) {
            funcFParamNode.visit();
        }
    }
}
