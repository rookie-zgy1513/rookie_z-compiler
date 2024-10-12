package symbol;

/**
 * @Description 枚举符号类型
 * @Author RooKie_Z
 * @Date 2024/10/11
 */
public enum SymbolType {
    Int(1),       // 整型
    Char(2),      // 字符型
    Const(4),     // 常量标志
    Func(8),      // 函数
    ConstInt(Int.getValue() | Const.getValue()),  // 常量整型
    ConstChar(Char.getValue() | Const.getValue()); // 常量字符

    private int value;
    private SymbolType type;

    SymbolType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public boolean isConst() {
        return (value & Const.getValue()) != 0;
    }

    public boolean isSameParamType(SymbolType type) {
        if (this.type == Int || this.type == ConstInt) {
            return (type.type == Int || type.type == ConstInt);
        } else if (this.type == Char || this.type == ConstChar) {
            return (type.type == Char || type.type == ConstChar);
        } else {
            return false;
        }
    }
}
