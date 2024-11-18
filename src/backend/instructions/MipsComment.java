package backend.instructions;

import ir.values.instructions.Instruction;

/**
 * @Description 代码注释
 * @Author RooKie_Z
 * @Date 2024/11/16
 */
public class MipsComment extends MipsInstruction {

    private String comment;

    public MipsComment(String comment) {
        this.comment = comment;
    }

    @Override
    public String toString() {
        return "# " + comment + "\n";
    }

}
