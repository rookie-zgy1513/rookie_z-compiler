package node;

import ir.IrFactory;
import ir.values.constants.ConstInt;

/**
 * @Description 常量表达式 ConstExp → AddExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class ConstExpNode extends Node{

    private AddExpNode addExpNode;

    public ConstExpNode(AddExpNode addExpNode) {
        super(NodeType.ConstExp);
        this.addExpNode = addExpNode;
    }

    //ConstExp → AddExp
    @Override
    public void print() {
        addExpNode.print();
        printNodeType();
    }

    // 常量表达式 ConstExp → AddExp 注：使用的 Ident 必须是常量
    @Override
    public void visit() {
        addExpNode.visit();
    }

    @Override
    public void buildIr() {
        IrFactory.isBuildingConstExp = true;
        addExpNode.buildIr();
        IrFactory.isBuildingConstExp = false;

        IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
    }
}
