package ir.values.constants;

import ir.types.CharType;

import java.util.ArrayList;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ConstChar extends Constant {

    private int value;

    public ConstChar(int bits, int value) {
        super(new CharType(bits), new ArrayList<>());
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    /**
     * 立即构建一个32位的0值ConstChar
     *
     * @return 构建的ConstChar
     */
    public static ConstChar ZERO() {
        return new ConstChar(8, 0);
    }

    @Override
    public String toString() {
        return "" + value;
    }
}
