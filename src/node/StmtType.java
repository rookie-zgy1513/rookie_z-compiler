package node;

/**
 * @Description all StmtTypes
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public enum StmtType {
    BLOCK,
    IF,
    FOR,
    BREAK,
    CONTINUE,
    RETURN,
    PRINT,
    REPEAT,
    DO,
    LVALGETINT, // LVal '=' 'getint''('')'';'
    LVALGETCHR, // LVal '=' 'getchar''('')'';'
    LVALASSIGN, // LVal '=' Exp ';'
    EXP;        // [Exp] ';'
}
