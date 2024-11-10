package ir.values.instructions;

import ir.IrUtil;
import ir.types.VoidType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description
 * store <ty> <value>, <ty>* <pointer>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Store extends Instruction {

    /**
     * @param value   要存储的值
     * @param pointer 存储位置指针
     */
    public Store(String name, BasicBlock parent, Value value, Value pointer) {
        super(name, new VoidType(), parent, value, pointer);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("store ");
        IrUtil.appendParamList(stringBuilder, getOperands());

        return stringBuilder.toString();
    }

}
