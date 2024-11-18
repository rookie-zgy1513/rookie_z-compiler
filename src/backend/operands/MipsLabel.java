package backend.operands;

import java.util.Objects;

/**
 * @Description 标签类型，用于处理全局变量
 * @Author RooKie_Z
 * @Date 2024/11/16
 */
public class MipsLabel extends MipsOperand {

    private String name;

    public MipsLabel(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MipsLabel label = (MipsLabel) o;
        return Objects.equals(name, label.name);
    }

    @Override
    public String toString() {
        return name;
    }

}
