package ir.values.constants;

import ir.types.ValueType;

/**
 * @Description ZeroInitializer
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ZeroInitializer extends Constant {

    public ZeroInitializer(ValueType type) {
        super(type);
    }

    @Override
    public String toString() {
        return "zeroinitializer";
    }
}
