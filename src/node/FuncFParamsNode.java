package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.values.Value;
import ir.values.instructions.Alloca;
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

    @Override
    public void buildIr() {
        for (int i = 0; i < funcFParamNodes.size(); i++) {
            IrFactory.intInt = i;
            funcFParamNodes.get(i).buildIr();
        }

        // 之前已经将参数加入了function对象
        // 使用刚刚解析好的函数参数，来构建SSA形式的参数加载语句
        ArrayList<Value> args = IrFactory.curFunction.getArgValues();
        for (int i = 0; i < funcFParamNodes.size(); i++) {
            Value arg = args.get(i);
            Alloca alloca = IrBuilder.buildAllocaInstruction(arg.getType(), IrFactory.curBlock);
            IrBuilder.buildStoreInstruction(arg, alloca, IrFactory.curBlock);
            // 在符号表中记录形参，其对应value为alloca，之后调用的时候要load
            IrSymbolTableStack.addSymbolToPeek(funcFParamNodes.get(i).getIdentToken().content, alloca);
        }
    }
}
