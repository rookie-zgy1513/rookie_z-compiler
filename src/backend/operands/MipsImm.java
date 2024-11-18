package backend.operands;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/11/16
 */
public class MipsImm extends MipsOperand {

    private int value;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public MipsImm(int value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "" + value;
    }

}
