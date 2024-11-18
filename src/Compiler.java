import backend.MipsBuilder;
import error.ErrorHandler;
import ir.IrBuilder;
import ir.values.Module;
import node.CompUnitNode;
import token.Token;

import java.util.ArrayList;
import frontend.*;
import utils.IO;

/**
 * @Description 万恶之源
 * @Author RooKie_Z
 * @Date 2024/9/17
 */
public class Compiler {
    public String inputText = "";

    private Lexer lexer = null;
    private Parser parser = null;
    private Visitor visitor = null;
    private IrBuilder irBuilder = null;
    private MipsBuilder mipsBuilder = null;
    private ArrayList<Token> lexerResult = null;
    private CompUnitNode AST = null;
    private Module irModule = null;                     // 中间代码生成结果 AST
    private boolean hasError = false;

    public void lexicalAnalysing(){
        System.out.println("======开始[词法分析]=====");
        if(inputText == null){
            System.out.println("文件读入失败");
            return;
        }
        lexer = new Lexer(inputText);
        lexer.process();
        lexer.outputResult();
        lexerResult = lexer.getTokenResult();
        System.out.println("=====[词法分析]完成!=====");
    }

    public void semanticAnalysing(){
        System.out.println("=====开始[语义分析&&错误处理]=====");
        visitor = new Visitor(AST);
        visitor.process();
        visitor.outputResult();
        // 记录是否有错误
        hasError = ErrorHandler.hasError();
        System.out.println("======[语义分析&&错误处理]完成=====");
    }

    public void parsableAnalysing(){
        System.out.println("======开始[语法分析]====");
        parser = new Parser(lexerResult);
        parser.process();
        parser.outputResult();
        AST = parser.getParsingResult();
        System.out.println("=====[语法分析]完成!=====");
    }

    public void irBuilding() {
        System.out.println("=====[LLVM生成]开始=====");
        irBuilder = new IrBuilder(AST);
        irBuilder.process();
        irBuilder.outputResult();
        irModule = irBuilder.getIrModule();
        System.out.println("=====[LLVM生成]完成=====");
    }

    public void mipsBuilding() {
        System.out.println("=====[Mips生成]开始=====");
        mipsBuilder = new MipsBuilder(irModule);
        mipsBuilder.process();
        mipsBuilder.outputResult();
        System.out.println("=====[Mips生成]完成=====");
    }

    public void compiling() {
        System.out.println("开始[编译]");
        inputText = IO.read();
        lexicalAnalysing();
        System.out.println("=======完成[词法分析]，结果见lexer.txt!======");
        parsableAnalysing();
        semanticAnalysing();
        System.out.println("=======完成[语法分析]，结果见parser.txt!======");
        if (hasError) {
            System.out.println("=======存在词法错误或语法错误，详见error.txt!======");
        } else {
            System.out.println("=======恭喜，无词法或语法错误!======");
            irBuilding();
            mipsBuilding();
        }
    }

    public static void main(String[] args) {
        Compiler compiler = new Compiler();
        compiler.compiling();
    }
}
