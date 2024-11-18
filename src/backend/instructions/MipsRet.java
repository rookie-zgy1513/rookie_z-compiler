package backend.instructions;

import backend.components.MipsFunction;
import backend.operands.RegType;

/**
 * @Description 返回语句，即jr
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsRet extends MipsInstruction {

    // 所属的函数
    private MipsFunction function;

    public MipsRet(MipsFunction function) {
        this.function = function;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int stackSize = function.getTotalStackSize();
        // 返回前将SP复位
        if (stackSize != 0) {
            sb.append("addiu\t$sp, \t$sp,\t").append(stackSize).append("\n");
        }
        // 主函数直接结束运行
        if (function.getName().equals("main")) {
            sb.append("\tli\t$v0,\t10\n");
            sb.append("\tsyscall\n\n");
        }
        // 非主函数，需要恢复现场
        else {
            // 在返回之前回复寄存器寄存器
            int stackOffset = -4;
            for (RegType regType : function.getRegsNeedSaving()) {
                sb.append("\t").append("lw\t").append(regType).append(",\t").append(stackOffset).append("($sp)\n");
                stackOffset -= 4;
            }
            // 跳转返回
            sb.append("\tjr\t$ra\n");
        }

        return sb.toString();
    }

}
