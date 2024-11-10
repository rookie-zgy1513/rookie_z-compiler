package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.types.ArrayType;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.constants.ConstArray;
import ir.values.instructions.Alloca;
import symbol.CharSymbol;
import symbol.NumSymbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 常量定义 ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class ConstDefNode extends Node {

    private BTypeNode bTypeNode;
    private Token identToken;
    private Token lBrack;
    private ConstExpNode constExpNode;
    private Token rBrack;
    private Token assignToken;
    private ConstInitValNode constInitValNode;

    public ConstDefNode(BTypeNode bTypeNode, Token identToken,
                        Token lBrack, ConstExpNode constExpNode, Token rBrack,
                        Token assignToken, ConstInitValNode constInitValNode) {
        super(NodeType.ConstDef);
        this.bTypeNode = bTypeNode; // Ident's BTypr
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.constExpNode = constExpNode;
        this.rBrack = rBrack;
        this.assignToken = assignToken;
        this.constInitValNode = constInitValNode;
        if (this.constInitValNode != null) {
            this.constInitValNode.setValueType(this.bTypeNode);
        }
    }

    //ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            constExpNode.print();
            rBrack.print();
        }
        assignToken.print();
        constInitValNode.print();
        printNodeType();
    }

    //  常量定义 ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal // b k
    @Override
    public void visit() {
        // 先检查是否存在重复定义
        if (ErrorUtil.checkDuplicateError(identToken)) {
            int dim = (constExpNode != null) ? 1 : 0;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                NumSymbol numSymbol = new NumSymbol(identToken.content, SymbolType.ConstInt, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(numSymbol);
            } else {
                CharSymbol charSymbol = new CharSymbol(identToken.content, SymbolType.ConstChar, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(charSymbol);
            }
            if (constExpNode != null) {
                constExpNode.visit();
            }
            if (constInitValNode != null) {
                constInitValNode.visit();
            }
        }
    }

    @Override
    public void buildIr() {
        // 1.非数组常量
        // Ident '=' ConstInitVal
        // 仅记录在符号表中，不在中间代码进行声明
        if (constExpNode == null) {
            constInitValNode.buildIr();
            IrSymbolTableStack.addSymbolToPeek(identToken.content, IrFactory.synValue);
        } else {
            constExpNode.buildIr();
            int len = IrFactory.synInt;

            constInitValNode.setLen(len);
            constInitValNode.buildIr();

            if (IrSymbolTableStack.isBuildingGlobalSymbolTable()) {
                IrBuilder.buildGlobalVariable(identToken.content, true, (ConstArray) IrFactory.synValue);
            }
            // 局部常量数组
            // 需要手动进行store, gep和store
            // 下部会传入构造好的常量数组synValue，以及展平后的synArray
            else {
                // 首先分配数组空间
                // 数组类型 维数信息存储在其中
                ArrayType arrayType;
                if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                    arrayType = new ArrayType(new IntType(32), len);
                } else {
                    arrayType = new ArrayType(new CharType(8), len);
                }
                // 分配空间 同时传入初值
                Alloca arrayPointer = IrBuilder.buildAllocaInstruction(arrayType, IrFactory.curBlock, (ConstArray) IrFactory.synValue);
                // 将该符号与其对应指针存入符号表
                IrSymbolTableStack.addSymbolToPeek(identToken.content, arrayPointer);
                // 使用store和gep将展平后的内容数组存入数组
                IrBuilder.buildStoreWithArrayInitVal(arrayPointer, IrFactory.synValueArray, IrFactory.curBlock);
            }
        }
    }
}
