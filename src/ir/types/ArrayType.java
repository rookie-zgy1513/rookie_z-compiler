package ir.types;

/**
 * @Description 数组类型————易错点
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class ArrayType extends ValueType {
    /**
     * 数组中基本元素的类型，即向下摘一维
     */
    private ValueType elementType;
    /**
     * 数组长度
     */
    private int len;
    /**
     * 数组所占空间大小（bit）
     */
    private int size;

    public ValueType getElementType() {
        return elementType;
    }

    public int getLen() {
        return len;
    }

    @Override
    public int getSize() {
        return size;
    }

    /**
     * 使用数组的第一维信息创建数组类型
     *
     * @param elementType 第一维类型（脱去一个[]）
     * @param len         元素数量
     */
    public ArrayType(ValueType elementType, int len) {
        this.elementType = elementType;
        this.len = len;
        this.size = len * elementType.getSize();
    }

    @Override
    public String toString() {
        return "[" + len + " x " + elementType + "]";
    }
}
