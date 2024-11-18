package backend.instructions;

import backend.components.MipsFunction;

/**
 * @Description 函数调用，即jal
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsCall extends MipsInstruction {

    /**
     * 要调用的函数
     */
    private MipsFunction function;

    public MipsCall(MipsFunction function) {
        super();
        this.function = function;
    }

    @Override
    public String toString() {
        return "jal\t" + function.getName() + "\n";
    }

}
