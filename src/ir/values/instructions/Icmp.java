package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.instructions.MipsCondType;
import backend.operands.MipsImm;
import backend.operands.MipsOperand;
import ir.IrUtil;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;
import ir.values.constants.ConstInt;

/**
 * @Description <result> = icmp <cond> <ty> <op1>, <op2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Icmp extends Instruction {

    public enum CondType {
        /**
         * == equal
         */
        EQL("==", "eq"),
        /**
         * != not equal
         */
        NEQ("!=", "ne"),

        /**
         * <= less or equal
         */
        LEQ("<=", "sle"),

        /**
         * < less than
         */
        LSS("<", "slt"),

        /**
         * >= greater or equal
         */
        GEQ(">=", "sge"),

        /**
         * > greater than
         */
        GRE(">", "sgt");

        private String string;
        private String irString;

        CondType(String string, String irString) {
            this.string = string;
            this.irString = irString;
        }

        @Override
        public String toString() {
            return this.irString;
        }
    }

    private CondType condType;

    public CondType getCondType() {
        return condType;
    }

    /**
     * @param condType icmp语句的类型
     * @param op1      操作数1
     * @param op2      操作数2
     */
    public Icmp(String name, BasicBlock parent, CondType condType, Value op1, Value op2) {
        super(name, new IntType(1), parent, op1, op2);
        this.condType = condType;
    }

    // %5 = icmp ne i32 0, %4
    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = icmp ");  // "%5 = icmp "
        stringBuilder.append(condType).append(" ");          // "ne "
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0))).append(", ");   // "i32 0, "
        stringBuilder.append(getOperands().get(1).getName());   // "%4"

        return stringBuilder.toString();
    }

    /**
     * 采用伪指令
     */
    @Override
    public void buildMips() {
    }

    public void buildMipsAlter() {
        MipsBuilder.buildComment(this.toString(), getParent());

        MipsCondType mipsCondType = MipsCondType.IrCondType2MipsCondType(condType);
        Value op1 = getOp(1), op2 = getOp(2);

        // 均为常数的场合，我们直接进行比较，得到结果（0或者1）即可
        // 比较的结果生成MipsImm并记录，不必生成目标代码
        if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
            int val1 = IrUtil.getValueOfConstInt(op1);
            int val2 = IrUtil.getValueOfConstInt(op2);
            MipsOperand mipsOperand = new MipsImm(MipsCondType.doCondCompare(mipsCondType, val1, val2));
            MipsFactory.addOperandMapping(this, mipsOperand);
        }
        // 存在非常数
        else {
            MipsOperand dst = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
            MipsOperand src1 = MipsBuilder.buildOperand(op1, false, MipsFactory.curIrFunction, getParent());
            MipsOperand src2 = MipsBuilder.buildOperand(op2, false, MipsFactory.curIrFunction, getParent());
            MipsBuilder.buildCompare(mipsCondType, dst, src1, src2, getParent());
        }
    }

}
