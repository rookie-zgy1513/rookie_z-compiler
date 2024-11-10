package ir.types;

/**
 * @Description 函数类型
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class FuncType extends ValueType {
    @Override
    public int getSize() {
        System.out.println("[FunctionTypeSize] 非法获取Function类型的Size！");
        return 0;
    }
}
