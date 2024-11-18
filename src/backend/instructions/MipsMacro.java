package backend.instructions;

/**
 * @Description 宏调用或者注释
 * @Author RooKie_Z
 * @Date 2024/11/17
 */
public class MipsMacro extends MipsInstruction {

    private String content;

    public MipsMacro(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return content + "\n";
    }

}
