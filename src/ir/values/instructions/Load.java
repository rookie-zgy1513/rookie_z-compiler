package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.operands.MipsOperand;
import ir.IrUtil;
import ir.types.CharType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description <result> = load <ty>, <ty>* <pointer>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Load extends Instruction {

    /**
     * ValueType为指针指向的类型
     *
     * @param pointer 操作数，为指针
     */
    public Load(String name, BasicBlock parent, Value pointer) {
        super(name, IrUtil.getPointingTypeOfPointer(pointer), parent, pointer);
    }

    /**
     * 获取指令中的地址操作数
     * @return  地址操作数的value对象
     */
    public Value getPointer(){
        return getOperands().get(0);
    }

    // %2 = load i32, i32* @c
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = load ");  // "%2 = load "
        stringBuilder.append(getType()).append(", ");          // "i32, "
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));   //"i32* @c"

        return stringBuilder.toString();
    }

    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());

        MipsOperand dst = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
        MipsOperand base = MipsBuilder.buildOperand(getOp(1), false, MipsFactory.curIrFunction, getParent());
        MipsOperand offset = MipsBuilder.buildImmOperand(0, true, MipsFactory.curIrFunction, getParent());
        boolean isByte = (getType() instanceof CharType) || (IrUtil.getPointingTypeOfPointer(getOp(1)) instanceof CharType);

        MipsBuilder.buildLoad(dst, base, offset, getParent(), isByte);
    }

}
