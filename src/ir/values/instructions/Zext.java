package ir.values.instructions;

import backend.MipsBuilder;
import backend.MipsFactory;
import backend.operands.MipsOperand;
import ir.IrUtil;
import ir.types.IntType;
import ir.values.BasicBlock;
import ir.values.Value;

/**
 * @Description 类型转换 将ty类型的value转换为ty2类型
 * <result> = zext <ty> <value> to <ty2>
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class Zext extends Instruction {

    public Zext(String name, BasicBlock parent, Value value) {
        super(name, new IntType(32), parent, value);
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(getName()).append(" = zext ");
        stringBuilder.append(IrUtil.typeNameStr(getOperands().get(0)));
        stringBuilder.append(" to i32");
        return stringBuilder.toString();
    }

    /**
     * 由于要转换的i1 Value只可能是icmp产生的
     * 因此调用icmp的解析方法即可将其解析，并把解析结果与Zext结果进行对应
     * i8 亦同理
     */
    @Override
    public void buildMips() {
        MipsBuilder.buildComment(this.toString(), getParent());
        Value iLower = getOp(1);
        if (iLower instanceof Icmp) {
            ((Icmp) iLower).buildMipsAlter();
            // 将Zext结果与i1的解析结果页进行绑定
            MipsOperand op = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
            MipsOperand op1 = MipsBuilder.buildOperand(iLower, false, MipsFactory.curIrFunction, getParent());
            MipsBuilder.buildMove(op, op1, getParent());
            //MipsFactory.addOperandMapping(this, MipsFactory.irValue2MipsOp(iLower));
        } else {
            MipsOperand op = MipsBuilder.buildOperand(this, false, MipsFactory.curIrFunction, getParent());
            MipsOperand op1 = MipsBuilder.buildOperand(iLower, false, MipsFactory.curIrFunction, getParent());
            //MipsFactory.addOperandMapping(this, op);
            MipsBuilder.buildMove(op, op1, getParent());
        }
    }

}
