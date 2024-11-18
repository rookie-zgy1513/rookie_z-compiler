package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.operands.MipsOperand;
import ir.IrUtil;
import ir.types.CharType;
import ir.types.VoidType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description store <ty> <value>, <ty>* <pointer>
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

    /**
     * 获取指令中的地址操作数
     *
     * @return 地址操作数的value对象
     */
    public Value getPointer() {
        return getOperands().get(1);
    }

    public Value getValue() {
        return getOperands().get(0);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("store ");
        IrUtil.appendParamList(stringBuilder, getOperands());

        return stringBuilder.toString();
    }

    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());

        MipsOperand src = MipsBuilder.buildOperand(getValue(), false, MipsFactory.curIrFunction, getParent());
        MipsOperand base = MipsBuilder.buildOperand(getPointer(), false, MipsFactory.curIrFunction, getParent());
        MipsOperand offset = MipsBuilder.buildImmOperand(0, true, MipsFactory.curIrFunction, getParent());
        boolean isByte = (getValue().getType() instanceof CharType) || (IrUtil.getPointingTypeOfPointer(getPointer()) instanceof CharType);

        MipsBuilder.buildStore(src, base, offset, getParent(), isByte);
    }

}
