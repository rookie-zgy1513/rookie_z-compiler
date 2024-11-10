package ir.values.constants;

import ir.IrUtil;
import ir.types.ArrayType;
import ir.types.CharType;

/**
 * @Description char s[10] = "Hello";
 * \@s = dso_local global [10 x i8] c"Hello\00\00\00\00", align 1
 * @Author RooKie_Z
 * @Date 2024/11/9
 */
public class ConstString extends Constant {

    private String content;

    public ConstString(String content) {
        super(new ArrayType(new CharType(8), IrUtil.getPrintStringLen(content) + 1));
        this.content = content;
    }

    public String getContent() {
        return content.replace("\\0a", "\\n");
    }

    @Override
    public String toString() {
        return " c\"" + content + "\\00\"";
    }
}
