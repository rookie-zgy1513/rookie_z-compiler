package ir.types;

import java.util.Objects;

/**
 * @Description Value的基本类型
 * @Author RooKie_Z
 * @Date 2024/11/6
 */
public class ValueType {

    public int getSize() {
        return 0;
    }

    public boolean isI1() {
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ValueType)) return false;
        return this.getSize() == ((ValueType) o).getSize();
    }

}
