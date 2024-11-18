package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.components.MipsBlock;
import backend.instructions.MipsBinary;
import backend.operands.MipsImm;
import backend.operands.MipsOperand;
import ir.IrUtil;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;
import ir.values.constants.ConstInt;

/**
 * @Description <result> = trunc <ty> <value> to <ty2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Trunc extends Instruction {

    public Trunc(String name, BasicBlock parent, Value value) {
        super(name, new CharType(8), parent, value);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = trunc ");
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));
        stringBuilder.append(" to i8");
        return stringBuilder.toString();
    }

    /**
     * andi
     */
    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());

        MipsBlock block = MipsFactory.irBlock2MipsBlock(getParent());
        Value op1 = getOp(1);

        MipsOperand src1, src2;
        MipsOperand dst = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());

        // op1 op2均为常数 则直接move dst Imm(op1+op2)
        if (op1 instanceof ConstInt) {
            int imm1 = IrUtil.getValueOfConstInt(op1);
            MipsBuilder.buildMove(dst, new MipsImm(imm1 & 0xff), getParent());
        }
        // op1不为常数的场合 在buildOperand内要求op1不为常数即可
        else {
            src1 = MipsBuilder.buildOperand(op1, false, MipsFactory.curIrFunction, getParent());
            src2 = MipsBuilder.buildOperand(new ConstInt(32, 0xff), true, MipsFactory.curIrFunction, getParent());
            MipsBuilder.buildBinary(MipsBinary.BinaryType.AND, dst, src1, src2, getParent());
        }
    }

}
