package ir.types;

/**
 * @Description 基本块标签类型
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class LabelType extends ValueType {

    @Override
    public String toString() {
        return "label";
    }

    @Override
    public int getSize() {
        System.out.println("[LabelTypeSize] 非法获取Label类型的Size！");
        return 0;
    }

}
