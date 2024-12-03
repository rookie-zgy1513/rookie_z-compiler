package utils;

/**
 * @Description 输入输出流控制
 * @Author RooKie_Z
 * @Date 2024/9/17
 */

public class Config {
    // 项目根路径
    private static final String workingDir = System.getProperty("user.dir");

    // ============== 输出配置开关 ================、
    // 是否进行本地测试（false提交时用，true本地测试用）
    public static boolean atLocal = true;
    // 是否输出词法分析结果
    public static boolean outputLexer = true;
    // 是否输出语法分析结果
    public static boolean outputParser = true;
    // 是否输出语义分析结果
    public static boolean outputVisitor = true;
    // 是否输出错误处理结果
    public static boolean outputErrors = true;
    // 是否输出中间代码
    public static boolean outputIr = true;
    // 是否输出Mips
    public static boolean outputMips = true;

    // ============== 优化配置开关 ================
    public static boolean openMem2Reg = true;
    public static boolean openPeepHole = true;
    //数据流窥孔目前还是一堆BUG😭
    public static boolean openDataFlowPeepHole = false;
    public static boolean openGVL = true;
    public static boolean openADCE = true;
    public static boolean openURE = true;

    // ============== 本地测试路径 ================
    // 输入文件路径
    public static String localInputFilePath = workingDir + "/testcases/testfile6.txt";
    // 词法分析输出文件路径
    public static String localOutputLexerFilePath = workingDir + "/testcases/lexer.txt";
    // 语法分析输出文件路径
    public static String localOutputParserPath = workingDir + "/testcases/parser.txt";
    // 语义分析输出文件路径
    public static String localOutputVisitorPath = workingDir + "/testcases/symbol.txt";
    // 错误处理输出文件路径
    public static String localOutputErrorFilePath = workingDir + "/testcases/error.txt";
    // LLVM生成输出文件路径
    public static String localOutputIRFilePath = workingDir + "/testcases/llvm_ir.txt";
    // MIPS生成输出文件路径
    public static String localOutputMIPSFilePath = workingDir + "/testcases/mips.txt";


    // ============== 在线评测路径 ================
    // 输入文件路径
    public static String inputFilePath = "testfile.txt";
    // 词法分析输出文件路径————lexer now
    public static String outputLexerFilePath = "lexer.txt";
    // 语法分析输出文件路径————parser now
    public static String outputParserFilePath = "parser.txt";
    // 语义分析输出文件路径————visitor now
    public static String outputVisitorFilePath = "symbol.txt";
    // 错误处理输出文件路径
    public static String outputErrorFilePath = "error.txt";
    // LLVM输出文件路径
    public static String outputIRFilePath = "llvm_ir.txt";
    // MIPS输出文件路径
    public static String outputMIPSFilePath = "mips.txt";

    // =============== 控制台相关输出开关 ==================
    // 是否在控制台输出词法分析的tokens
    public static boolean debuggingTokens = false;
}
