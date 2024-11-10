package ir.values.constants;

import ir.types.IntType;

import java.util.ArrayList;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ConstInt extends Constant {

    private int value;

    public ConstInt(int bits, int value) {
        super(new IntType(bits), new ArrayList<>());
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    /**
     * 立即构建一个32位的0值ConstInt
     *
     * @return 构建的ConstInt
     */
    public static ConstInt ZERO() {
        return new ConstInt(32, 0);
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
