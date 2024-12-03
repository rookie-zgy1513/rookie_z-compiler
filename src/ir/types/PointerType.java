package ir.types;

/**
 * @Description 指针类型
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class PointerType extends ValueType {
    /**
     * 指向的类型
     */
    public ValueType pointingType;

    /**
     * @param pointingType 指针要指向的类型
     */
    public PointerType(ValueType pointingType) {
        this.pointingType = pointingType;
    }

    public ValueType getPointingType() {
        return pointingType;
    }

    @Override
    public String toString() {
        return pointingType + "*";
    }

    @Override
    public int getSize()
    {
        return 4;
    }

}
