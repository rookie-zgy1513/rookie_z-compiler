package node;

import ir.IrFactory;
import ir.values.constants.ConstInt;
import token.Token;

/**
 * @Description 数值 Number → IntConst
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class NumberNode extends Node {

    private Token intConstToken;

    public NumberNode(Token intConstToken) {
        super(NodeType.Number);
        this.intConstToken = intConstToken;
    }

    public Token getIntConstToken() {
        return intConstToken;
    }

    @Override
    public void print() {
        intConstToken.print();
        printNodeType();
    }

    @Override
    public void visit() {

    }

    /**
     * 计算常数仅传递synInt
     * 计算非常数仅传递synValue
     */
    @Override
    public void buildIr() {
        int num = Integer.parseInt(intConstToken.content);
        if (IrFactory.isBuildingConstExp) {
            IrFactory.synInt = num;
        }
        IrFactory.synValue = new ConstInt(32, num);
    }
}
