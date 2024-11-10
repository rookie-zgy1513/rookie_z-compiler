package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.types.IntType;
import ir.types.ValueType;
import ir.types.VoidType;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import symbol.FuncSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import token.Token;

import java.util.ArrayList;

/**
 * @Description 函数定义 FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncDefNode extends Node {

    private FuncTypeNode funcTypeNode;
    private Token identToken;
    private Token lParen;
    private FuncFParamsNode funcFParamsNode;
    private Token rParent;
    private BlockNode blockNode;

    public FuncDefNode(FuncTypeNode funcTypeNode, Token identToken,
                       Token lParen, FuncFParamsNode funcFParamsNode, Token rParent,
                       BlockNode blockNode) {
        super(NodeType.FuncDef);
        this.funcTypeNode = funcTypeNode;
        this.identToken = identToken;
        this.lParen = lParen;
        this.funcFParamsNode = funcFParamsNode;
        this.rParent = rParent;
        this.blockNode = blockNode;
        if (this.blockNode != null) {
            this.blockNode.setBlockReturnType(funcTypeNode.getReturnValueType());
        }
    }

    //FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
    @Override
    public void print() {
        funcTypeNode.print();
        identToken.print();
        lParen.print();
        if (funcFParamsNode != null) {
            funcFParamsNode.print();
        }
        rParent.print();
        blockNode.print();
        printNodeType();
    }

    //  函数定义 FuncDef → FuncType Ident '(' [FuncFParams] ')' Block // b g j
    @Override
    public void visit() {
        FuncSymbol.ReturnType returnType = funcTypeNode.getReturnType();
        if (ErrorUtil.checkDuplicateError(identToken)) {
            ArrayList<Symbol> params = new ArrayList<>();
            if (funcFParamsNode != null) {
                for (FuncFParamNode funcFParamNode : funcFParamsNode.getFuncFParamNodes()) {
                    params.add(ErrorUtil.transFuncFParam2Symbol(funcFParamNode));
                }
            }
            FuncSymbol funcSymbol = new FuncSymbol(identToken.content, identToken.lineNum, this, returnType, params);
            SymbolTableStack.addSymbolToPeek(funcSymbol);
        }
        if (returnType != FuncSymbol.ReturnType.Void) {
            ErrorUtil.handleNoReturnError(blockNode);
        } else {
            SymbolTableStack.setIfReturn(true);
        }

        SymbolTableStack.nodePush(this);

        if (funcFParamsNode != null) {
            funcFParamsNode.visit();
        }

        blockNode.visit();

        SymbolTableStack.setIfReturn(false);
        SymbolTableStack.pop();

    }

    @Override
    public void buildIr() {
        // 函数返回值类型
        ValueType returnType = funcTypeNode.getReturnValueType();

        // 构建函数类型
        IrFactory.curFunction = IrBuilder.buildFunction(identToken.content, returnType, new ArrayList<>(), false);
        // 新建符号表，作为函数符号表
        IrFactory.curFunction.setSymbolTable(IrSymbolTableStack.push());
        // 构建下属第一基本块
        IrFactory.curBlock = IrBuilder.buildBasicBlock(IrFactory.curFunction);

        if (funcFParamsNode != null) {
            funcFParamsNode.buildIr();
        }

        blockNode.buildIr();

        if (!ErrorUtil.endWithReturn(blockNode)) {
            if (returnType instanceof VoidType) {
                IrBuilder.buildRetInstruction(IrFactory.curBlock, null);
            } else if (returnType instanceof IntType) {
                IrBuilder.buildRetInstruction(IrFactory.curBlock, ConstInt.ZERO());
            } else {
                IrBuilder.buildRetInstruction(IrFactory.curBlock, ConstChar.ZERO());
            }
        }

        IrSymbolTableStack.pop();
    }
}
