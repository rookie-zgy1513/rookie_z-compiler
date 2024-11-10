package ir.values.constants;

import ir.IrUtil;
import ir.types.ArrayType;

import java.util.ArrayList;

/**
 * @Description
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ConstArray extends Constant {

    public final ArrayList<Constant> elements = new ArrayList<>();

    /**
     * 常量数组初始化
     * @param arr   数组中元素的列表
     */
    public ConstArray(ArrayList<Constant> arr) {
        super(new ArrayType(arr.get(0).getType(), arr.size()), new ArrayList<>() {{
            addAll(arr);
        }});
        elements.addAll(arr);
    }

    /**
     * 获取存储的常量数组
     */
    public ArrayList<Constant> getElements(){
        return elements;
    }

    @Override
    public String toString(){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("[");
        for(Constant element : elements){
            stringBuilder.append(element.getType()).append(" ").append(element).append(", ");
        }
        // 删除最后的‘，’
        IrUtil.cutTailComma(stringBuilder);
        stringBuilder.append("]");
        return stringBuilder.toString();
    }
}
