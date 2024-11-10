package ir.types;

/**
 * @Description Char变量
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class CharType extends ValueType {
    private final int bits;

    /**
     * @param bits 位数 8
     */
    public CharType(int bits) {
        this.bits = bits;
    }

    @Override
    public int getSize() {
        return bits / 8;
    }

    public int getBits() {
        return bits;
    }

    @Override
    public String toString() {
        return "i" + bits;
    }
}
