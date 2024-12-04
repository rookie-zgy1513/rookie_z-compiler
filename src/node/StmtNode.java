package node;

import error.Error;
import error.ErrorHandler;
import error.ErrorType;
import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.IrUtil;
import ir.types.CharType;
import ir.types.IntType;
import ir.types.ValueType;
import ir.types.VoidType;
import ir.values.BasicBlock;
import ir.values.Function;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import symbol.SymbolTableStack;
import token.Token;

import java.util.ArrayList;

/**
 * @Description 语句 Stmt → LVal '=' Exp ';' // 每种类型的语句都要覆盖
 * | [Exp] ';' //有无Exp两种情况
 * | Block
 * | 'if' '(' Cond ')' Stmt [ 'else' Stmt ] // 1.有else 2.无else
 * | 'for' '(' [ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt // 1. 无缺省，1种情况 2.
 * ForStmt与Cond中缺省一个，3种情况 3. ForStmt与Cond中缺省两个，3种情况 4. ForStmt与Cond全部
 * 缺省，1种情况
 * | 'break' ';' | 'continue' ';'
 * | 'return' [Exp] ';' // 1.有Exp 2.无Exp
 * | LVal '=' 'getint''('')'';'
 * | LVal '=' 'getchar''('')'';'
 * | 'printf''('StringConst {','Exp}')'';' // 1.有Exp 2.无Exp
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class StmtNode extends Node {

    private StmtType type;
    private ArrayList<Token> tokens;
    private ArrayList<Node> nodes;
    private ArrayList<Boolean> condFlag;    // 首个forstmt，第二个Cond, 第三个forstmt
    private ValueType stmtReturnType;

    public StmtNode(StmtType type, ArrayList<Token> tokens, ArrayList<Node> nodes, ArrayList<Boolean> condFlag) {
        super(NodeType.Stmt);
        this.type = type;
        this.tokens = tokens;
        this.nodes = nodes;
        this.condFlag = condFlag;
    }

    public StmtType getType() {
        return type;
    }

    private LValNode getLValNode() {
        if (type == StmtType.LVALASSIGN || type == StmtType.LVALGETINT || type == StmtType.LVALGETCHR) {
            return (LValNode) nodes.get(0);
        }
        return null;
    }

    public void setStmtReturnType(ValueType stmtReturnType) {
        this.stmtReturnType = stmtReturnType;
    }

    private Token getPrintToken() {
        if (type == StmtType.PRINT) {
            return tokens.get(2);
        }
        return null;
    }

    // 获取str字符串中%d的数量
    private int getPrintNum(String str) {
        int result = 0;
        for (int i = 1; i < str.length() - 1; i++) {
            if ((str.charAt(i) == '%' && str.charAt(i + 1) == 'd') || (str.charAt(i) == '%' && str.charAt(i + 1) == 'c')
                //        || (str.charAt(i) == '%' && str.charAt(i + 1) == 's')
            ) {
                result++;
            }
        }
        return result;
    }

    @Override
    public void print() {
        int tokenPos = 0, nodePos = 0;
        switch (type) {
            // 'if' '(' Cond ')' Stmt [ 'else' Stmt ]
            case IF -> {
                // if (
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // Cond
                nodes.get(nodePos++).print();
                // )
                tokens.get(tokenPos++).print();
                // Stmt
                nodes.get(nodePos++).print();
                // else Stmt
                if (tokens.size() > 3) {
                    tokens.get(tokenPos).print();
                    nodes.get(nodePos).print();
                }
            }
            // 'for' '(' [ForStmt] ';' [Cond] ';' [forStmt] ')' Stmt
            case FOR -> {
                // 'for' '('
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos++).print();
                // [ForStmt]
                if (condFlag.get(0)) {
                    nodes.get(nodePos++).print();
                }
                // ;
                tokens.get(tokenPos++).print();
                // [Cond]
                if (condFlag.get(1)) {
                    nodes.get(nodePos++).print();
                }
                // ;
                tokens.get(tokenPos++).print();
                // [ForStmt]
                if (condFlag.get(2)) {
                    nodes.get(nodePos++).print();
                }
                // )
                tokens.get(tokenPos).print();
                // Stmt
                nodes.get(nodePos).print();
            }
            // 'break' ';' | 'continue' ';'
            case BREAK, CONTINUE -> {
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            // 'return' [Exp] ';'
            case RETURN -> {
                tokens.get(tokenPos++).print();
                if (!nodes.isEmpty()) {
                    nodes.get(nodePos).print();
                }
                tokens.get(tokenPos).print();
            }
            // 'printf''('FormatString{','Exp}')'';'
            case PRINT -> {
                // printf
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // FormatString
                tokens.get(tokenPos++).print();
                // {','Exp}
                for (; nodePos < nodes.size(); ) {
                    tokens.get(tokenPos++).print();
                    nodes.get(nodePos++).print();
                }
                tokens.get(tokenPos++).print();
                tokens.get(tokenPos).print();
            }
            // LVal '=' Exp ';'
            case LVALASSIGN -> {
                nodes.get(nodePos++).print();
                tokens.get(tokenPos++).print();
                nodes.get(nodePos).print();
                tokens.get(tokenPos).print();
            }
            //  [Exp] ';'
            case EXP -> {
                if (!nodes.isEmpty()) {
                    nodes.get(nodePos).print();
                }
                tokens.get(tokenPos).print();
            }
            // Block
            case BLOCK -> nodes.get(nodePos).print();

            // LVal '=' 'getint''('')'';'
            case LVALGETINT -> {
                nodes.get(nodePos).print();
                // =
                tokens.get(tokenPos++).print();
                // getint
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // )
                tokens.get(tokenPos++).print();
                // ;
                tokens.get(tokenPos).print();
            }

            // LVal '=' 'getchar''('')'';'
            case LVALGETCHR -> {
                nodes.get(nodePos).print();
                // =
                tokens.get(tokenPos++).print();
                // getchar
                tokens.get(tokenPos++).print();
                // (
                tokens.get(tokenPos++).print();
                // )
                tokens.get(tokenPos++).print();
                // ;
                tokens.get(tokenPos).print();
            }
        }
        printNodeType();
    }

    //  语句 Stmt → LVal '=' Exp ';' // h i
    //| [Exp] ';' // i
    //| Block
    //| 'if' '(' Cond ')' Stmt [ 'else' Stmt ] // j
    //| 'for' '(' [ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt // h
    //| 'break' ';' | 'continue' ';' // i m
    //| 'return' [Exp] ';' // f i
    //| LVal '=' 'getint''('')'';' // h i j
    //| LVal '=' 'getchar''('')'';' // h i j
    //| 'printf''('StringConst {','Exp}')'';' // i j l
    @Override
    public void visit() {

        switch (type) {
            //  LVal '=' Exp ';' // h i
            case LVALASSIGN, LVALGETINT, LVALGETCHR -> {
                ErrorUtil.handleConstAssignError(getLValNode().getIdentToken());
            }
            //| 'if' '(' Cond ')' Stmt [ 'else' Stmt ] // j
            //| 'for' '(' [ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt // h
            //| 'break' ';' | 'continue' ';' // i m
            case BREAK, CONTINUE -> {
                ErrorUtil.handleBreakContinueOutOfLoopError(tokens.get(0));
            }
            //| 'return' [Exp] ';' // f i
            case RETURN -> {
                if (!nodes.isEmpty()) {
                    ErrorUtil.handleVoidReturnError(tokens.get(0));
                }
            }

            //| 'printf''('StringConst {','Exp}')'';' // i j l
            case PRINT -> {
                Token printToken = getPrintToken();
                if (getPrintNum(printToken.content) != nodes.size()) {
                    ErrorHandler.addError(new Error(ErrorType.l, printToken.lineNum));
                }
            }
        }

        //  处理循环
        if (type == StmtType.FOR) {
            SymbolTableStack.enterLoop();
            if (condFlag.get(0)) {
                SymbolTableStack.nodePush(this);
            }
        }
        if (type == StmtType.BLOCK) {
            SymbolTableStack.nodePush(this);
        }
        for (Node node : nodes) {
            node.visit();
        }
        if (type == StmtType.BLOCK) {
            SymbolTableStack.pop();
        }
        if (type == StmtType.FOR) {
            if (condFlag.get(0)) {
                SymbolTableStack.pop();
            }
            SymbolTableStack.exitLoop();
        }
    }

    @Override
    public void buildIr() {
        switch (type) {
            // LVal '=' Exp ';'
            case LVALASSIGN -> buildLValAssignIr();
            // [Exp] ';'
            case EXP -> buildExpIr();
            // Block
            case BLOCK -> buildBlockIr();
            // 'if' '(' Cond ')' Stmt [ 'else' Stmt ]
            case IF -> buildIfIr();
            // 'for' '('[ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt
            case FOR -> buildForIr();
            // 'break' ';'
            case BREAK -> buildBreakIr();
            // 'continue' ';'
            case CONTINUE -> buildContinueIr();
            // 'return' [Exp] ';'
            case RETURN -> buildReturnIr();
            // LVal '=' 'getint''('')'';'
            case LVALGETINT -> buildLValGetintIr();
            // LVal '=' 'getchar''('')'';'
            case LVALGETCHR -> buildLValGetCharIr();
            // 'printf''('FormatString{,Exp}')'';'
            case PRINT -> buildPrintfIr();
        }
    }

    /**
     * LVal '=' Exp ';'
     */
    private void buildLValAssignIr() {
        nodes.get(0).buildIr();
        Value lVal = IrFactory.synValue;
        nodes.get(1).buildIr();
        if (IrUtil.getPointingTypeOfPointer(lVal) instanceof CharType && IrFactory.synValue.getType() instanceof IntType) {
            if (IrFactory.synValue instanceof ConstInt) {
                int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                IrFactory.synValue = new ConstChar(8, tmpInt);
            } else {
                IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
            }
        } else if (IrUtil.getPointingTypeOfPointer(lVal) instanceof IntType && IrFactory.synValue.getType() instanceof CharType) {
            if (IrFactory.synValue instanceof ConstChar) {
                IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
            } else {
                IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
            }
        }
        Value exp = IrFactory.synValue;
        // 向左值所处地址内存储Exp的内容
        IrBuilder.buildStoreInstruction(exp, lVal, IrFactory.curBlock);
    }

    /**
     * [Exp] ';'
     */
    private void buildExpIr() {
        if (!nodes.isEmpty()) {
            nodes.get(0).buildIr();
        }
    }

    /**
     * Block
     */
    private void buildBlockIr() {
        IrSymbolTableStack.push();
        ((BlockNode) nodes.get(0)).setBlockReturnType(this.stmtReturnType);
        nodes.get(0).buildIr();
        IrSymbolTableStack.pop();
    }

    /**
     * 'if' '(' Cond ')' Stmt [ 'else' Stmt ]
     */
    private void buildIfIr() {
        BasicBlock trueBranch = IrBuilder.buildBasicBlock(IrFactory.curFunction);
        BasicBlock nextBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);  // 结束if后跳转到的新块
        BasicBlock falseBranch = nextBlock;

        boolean hasElse = nodes.size() > 2;
        if (hasElse) {
            falseBranch = IrBuilder.buildBasicBlock(IrFactory.curFunction);
        }

        CondNode condNode = (CondNode) nodes.get(0);
        condNode.setTrueBranch(trueBranch);
        condNode.setFalseBranch(falseBranch);

        condNode.buildIr();

        // 在trueBranch里解析Stmt
        // 最后，应该跳转到nextBlock
        IrFactory.curBlock = trueBranch;
        ((StmtNode) nodes.get(1)).setStmtReturnType(this.stmtReturnType);
        nodes.get(1).buildIr();
        IrBuilder.buildBrInstruction(nextBlock, IrFactory.curBlock);

        // 如果有else，则在falseBranch里解析Stmt2
        // 最后，应该跳转到nextBlock
        if (hasElse) {
            IrFactory.curBlock = falseBranch;
            ((StmtNode) nodes.get(2)).setStmtReturnType(this.stmtReturnType);
            nodes.get(2).buildIr();
            IrBuilder.buildBrInstruction(nextBlock, IrFactory.curBlock);
        }

        IrFactory.curBlock = nextBlock;
    }

    /**
     * 'for' '('[ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt
     */
    private void buildForIr() {
        // 需要构建四个块：cond，loop，loopEnd, end
        BasicBlock condBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);  // 条件判断
        BasicBlock loopBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);  // 循环主体
        BasicBlock loopEndBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);   // 循环主题结束的[ForStmt]
        BasicBlock endBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);   // 下一个基本块
        int nodePos = 0;

        if (condFlag.get(0)) {
            IrSymbolTableStack.push();
            nodes.get(nodePos++).buildIr();
        }
        IrBuilder.buildBrInstruction(condBlock, IrFactory.curBlock);  // 进入CondBlock

        // 2.CondBlock
        IrFactory.curBlock = condBlock;
        // 存在Cond
        if (condFlag.get(1)) {
            CondNode condNode = (CondNode) nodes.get(nodePos++);
            condNode.setTrueBranch(loopBlock);
            condNode.setFalseBranch(endBlock);
            condNode.buildIr();
        }
        // 不存在Cond，直接跳转到loopBlock
        else {
            IrBuilder.buildBrInstruction(loopBlock, IrFactory.curBlock);
        }

        // 3.loopEndBlock
        IrFactory.curBlock = loopEndBlock;
        // 存在ForStmt2
        if (condFlag.get(2)) {
            nodes.get(nodePos++).buildIr();
        }
        // 解析完成后跳转到condBlock
        IrBuilder.buildBrInstruction(condBlock, IrFactory.curBlock);

        // 4.loopBlock
        IrFactory.curBlock = loopBlock;
        // 需要设置好loopEndBlock栈和endBlock栈
        IrFactory.loopEndBlockStack.push(loopEndBlock);
        IrFactory.endBlockStack.push(endBlock);
        // 解析Stmt
        ((StmtNode) nodes.get(nodePos)).setStmtReturnType(this.stmtReturnType);
        nodes.get(nodePos).buildIr();
        // 完成当前解析，弹栈
        IrFactory.loopEndBlockStack.pop();
        IrFactory.endBlockStack.pop();
        // loopBlock结束后跳转到自增块
        IrBuilder.buildBrInstruction(loopEndBlock, IrFactory.curBlock);
        if (condFlag.get(0)) {
            IrSymbolTableStack.pop();
        }
        // 5.endBlock
        IrFactory.curBlock = endBlock;
    }

    /**
     * 'break' ';'
     */
    private void buildBreakIr() {
        // 强制跳转至endBlock
        IrBuilder.buildBrInstruction(IrFactory.endBlockStack.peek(), IrFactory.curBlock);
        // break后的代码应该是失效的，因此新建一个块, 将其附着在新的Function上面，但该function不加入module，以达到丢弃这些代码的效果
        //IrFactory.curBlock = new BasicBlock("dead_block_break", new Function("dead_function_break", new VoidType(), new ArrayList<>(), false));
        IrFactory.curBlock = new BasicBlock();
    }

    /**
     * 'continue' ';'
     */
    private void buildContinueIr() {
        // 强制跳转至endLoopBlock
        IrBuilder.buildBrInstruction(IrFactory.loopEndBlockStack.peek(), IrFactory.curBlock);
        // continue后的代码应该是失效的，因此新建一个块, 将其附着在新的Function上面，但该function不加入module，以达到丢弃这些代码的效果
        //IrFactory.curBlock = new BasicBlock("dead_block_break", new Function("dead_function_break", new VoidType(), new ArrayList<>(), false));
        IrFactory.curBlock = new BasicBlock();
    }

    /**
     * 'return' [Exp] ';'
     */
    private void buildReturnIr() {
        Value returnExp = null;
        if (!nodes.isEmpty()) {
            nodes.get(0).buildIr();
            if (stmtReturnType instanceof CharType && IrFactory.synValue.getType() instanceof IntType) {
                if (IrFactory.synValue instanceof ConstInt) {
                    int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                    IrFactory.synValue = new ConstChar(8, tmpInt);
                } else {
                    IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
                }
            } else if (stmtReturnType instanceof IntType && IrFactory.synValue.getType() instanceof CharType) {
                if (IrFactory.synValue instanceof ConstChar) {
                    IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                } else {
                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                }
            }
            returnExp = IrFactory.synValue;
        }
        IrBuilder.buildRetInstruction(IrFactory.curBlock, returnExp);
    }

    /**
     * LVal '=' 'getint''('')'';'
     */
    private void buildLValGetintIr() {
        // 解析LVal
        nodes.get(0).buildIr();
        Value lVal = IrFactory.synValue;
        // 调用getint
        Value result = IrBuilder.buildCallInstruction(Function.getint, new ArrayList<>(), IrFactory.curBlock);
        // 将读到的值存入lVal
        if (IrUtil.getPointingTypeOfPointer(lVal) instanceof CharType && result.getType() instanceof IntType) {
            result = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
        } else if (IrUtil.getPointingTypeOfPointer(lVal) instanceof IntType && result.getType() instanceof CharType) {
            result = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
        }
        IrBuilder.buildStoreInstruction(result, lVal, IrFactory.curBlock);
    }

    private void buildLValGetCharIr() {
        // 解析LVal
        nodes.get(0).buildIr();
        Value lVal = IrFactory.synValue;
        // 调用getchar
        Value result = IrBuilder.buildCallInstruction(Function.getchar, new ArrayList<>(), IrFactory.curBlock);
        // 将读到的值存入lVal
        if (IrUtil.getPointingTypeOfPointer(lVal) instanceof CharType && result.getType() instanceof IntType) {
            result = IrBuilder.buildTruncInstruction(result, IrFactory.curBlock);
        } else if (IrUtil.getPointingTypeOfPointer(lVal) instanceof IntType && result.getType() instanceof CharType) {
            result = IrBuilder.buildZextInstruction(result, IrFactory.curBlock);
        }
        IrBuilder.buildStoreInstruction(result, lVal, IrFactory.curBlock);
    }

    /**
     * 'printf''('FormatString{,Exp}')'';'
     */
    // putstr形式
    private void buildPrintfIr() {
        ArrayList<Value> params = new ArrayList<>();
        for (Node expNode : nodes) {
            expNode.buildIr();
            params.add(IrFactory.synValue);
        }
        assert getPrintString() != null;
        String printString = getPrintString().content;
        ArrayList<String> spiltStrings = IrUtil.spiltPrintString(printString);

        int expIndex = 0;
        for (String spiltString : spiltStrings) {
            if (spiltString.equals("%d")) {
                Value param = params.get(expIndex);
                if (param.getType() instanceof CharType) {
                    if (param instanceof ConstChar) {
                        param = new ConstInt(32, ((ConstChar) param).getValue());
                    } else {
                        param = IrBuilder.buildZextInstruction(param, IrFactory.curBlock);
                    }
                }
                Value finalParam = param;
                IrBuilder.buildCallInstruction(Function.putint, new ArrayList<>() {{
                    add(finalParam);
                }}, IrFactory.curBlock);
                expIndex++;
            } else if (spiltString.equals("%c")) {
                Value param = params.get(expIndex);
                if (param.getType() instanceof CharType) {
                    if (param instanceof ConstChar) {
                        param = new ConstInt(32, ((ConstChar) param).getValue());
                    } else {
                        param = IrBuilder.buildZextInstruction(param, IrFactory.curBlock);
                    }
                }
                Value finalParam = param;
                IrBuilder.buildCallInstruction(Function.putch, new ArrayList<>() {{
                    add(finalParam);
                }}, IrFactory.curBlock);
                expIndex++;
            } else {
                // 全局变量[n x i8]*
                Value stringGlobalVariable = IrBuilder.buildGlobalConstString(spiltString);

                Value param = IrBuilder.buildRankDownInstruction(stringGlobalVariable, IrFactory.curBlock);
                IrBuilder.buildCallInstruction(Function.putstr, new ArrayList<>() {{
                    add(param);
                }}, IrFactory.curBlock);
            }
        }
    }

    private Token getPrintString() {
        if (type == StmtType.PRINT) {
            return tokens.get(2);
        }
        return null;
    }

}
