package backend.operands;

import java.util.Objects;

/**
 * @Description 仿Ir的虚拟寄存器，作为寄存器分配前的初步转换，来检验语法的正确性
 * @Author RooKie_Z
 * @Date 2024/11/16
 */
public class MipsVirtualReg extends MipsOperand {

    private static int nameCnt = 0;

    private String name;

    private int getNameCnt() {
        return nameCnt++;
    }

    public MipsVirtualReg() {
        this.name = "v" + getNameCnt();
    }

    /**
     * 虚拟寄存器都需要着色
     */
    @Override
    public boolean needsColor() {
        return true;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MipsVirtualReg virtualReg = (MipsVirtualReg) o;
        return Objects.equals(name, virtualReg.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

}
