package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.types.ArrayType;
import ir.types.CharType;
import ir.types.IntType;
import ir.values.constants.ConstArray;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.constants.Constant;
import ir.values.constants.ZeroInitializer;
import ir.values.instructions.Alloca;
import symbol.CharSymbol;
import symbol.NumSymbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 变量定义 VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class VarDefNode extends Node {

    private BTypeNode bTypeNode;
    private Token identToken;
    private Token lBracketToken;
    private ConstExpNode constExpNode;
    private Token rBracketToken;
    private Token assignToken;
    private InitValNode initValNode;

    public VarDefNode(BTypeNode bTypeNode, Token identToken,
                      Token lBracketToken, ConstExpNode constExpNode, Token rBracketToken,
                      Token assignToken, InitValNode initValNode) {
        super(NodeType.VarDef);
        this.bTypeNode = bTypeNode;
        this.identToken = identToken;
        this.lBracketToken = lBracketToken;
        this.constExpNode = constExpNode;
        this.rBracketToken = rBracketToken;
        this.assignToken = assignToken;
        this.initValNode = initValNode;
        if (this.initValNode != null) {
            this.initValNode.setValueType(this.bTypeNode);
        }
    }

    //VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
    @Override
    public void print() {
        identToken.print();
        if (lBracketToken != null) {
            lBracketToken.print();
            constExpNode.print();
            rBracketToken.print();
        }
        if (assignToken != null) {
            assignToken.print();
            initValNode.print();
        }
        printNodeType();
    }

    //  变量定义 VarDef → Ident [ '[' ConstExp ']' ] |
    //  Ident [ '[' ConstExp ']' ] '=' InitVal // b k
    @Override
    public void visit() {
        // 先检查是否存在重复定义
        if (ErrorUtil.checkDuplicateError(identToken)) {
            int dim = (constExpNode != null) ? 1 : 0;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                NumSymbol numSymbol = new NumSymbol(identToken.content, SymbolType.Int, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(numSymbol);
            } else {
                CharSymbol charSymbol = new CharSymbol(identToken.content, SymbolType.Char, identToken.lineNum, this, dim);
                SymbolTableStack.addSymbolToPeek(charSymbol);
            }
            if (constExpNode != null) {
                constExpNode.visit();
            }
            if (initValNode != null) {
                initValNode.visit();
            }
        }
    }

    @Override
    public void buildIr() {
        // 非数组变量
        if (constExpNode == null) {
            // 全局非数组
            if (IrSymbolTableStack.isBuildingGlobalSymbolTable()) {
                Constant initVal;

                if (initValNode != null) {
                    IrFactory.isBuildingConstExp = true;
                    initValNode.buildIr();
                    IrFactory.isBuildingConstExp = false;
                    if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                        initVal = (ConstInt) IrFactory.synValue;
                    } else {
                        if (IrFactory.synValue.getType() instanceof IntType) {
                            int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                            IrFactory.synValue = new ConstChar(8, tmpInt);
                        }
                        initVal = (ConstChar) IrFactory.synValue;
                    }
                } else {
                    if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                        initVal = ConstInt.ZERO();
                    } else {
                        initVal = ConstChar.ZERO();
                    }
                }
                IrBuilder.buildGlobalVariable(identToken.content, false, initVal);
            } else {
                Alloca alloca;
                if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                    alloca = IrBuilder.buildAllocaInstruction(new IntType(32), IrFactory.curBlock);
                } else {
                    alloca = IrBuilder.buildAllocaInstruction(new CharType(8), IrFactory.curBlock);
                }
                IrSymbolTableStack.addSymbolToPeek(identToken.content, alloca);

                if (initValNode != null) {
                    initValNode.buildIr();
                    if (bTypeNode.getBTypeToken().type == TokenType.CHARTK && IrFactory.synValue.getType() instanceof IntType) {
                        if (IrFactory.synValue instanceof ConstInt) {
                            int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                            IrFactory.synValue = new ConstChar(8, tmpInt);
                        } else {
                            IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
                        }
                    }
                    IrBuilder.buildStoreInstruction(IrFactory.synValue, alloca, IrFactory.curBlock);
                }
            }
        } else {
            constExpNode.buildIr();
            int len = IrFactory.synInt;

            ArrayType arrayType;
            if (bTypeNode.getBTypeToken().type == TokenType.INTTK) {
                arrayType = new ArrayType(new IntType(32), len);
            } else {
                arrayType = new ArrayType(new CharType(8), len);
            }

            if (IrSymbolTableStack.isBuildingGlobalSymbolTable()) {
                // 有初始值
                // 处理类似于全局数组常量，直接使用ConstArray进行初始化
                // ConstArray通过synValue传递上来
                if (initValNode != null) {
                    initValNode.setLen(len);
                    // 全局变量初始化一定为constExp
                    IrFactory.isBuildingConstExp = true;
                    initValNode.buildIr();
                    IrFactory.isBuildingConstExp = false;
                    IrBuilder.buildGlobalVariable(identToken.content, false, (ConstArray) IrFactory.synValue);
                }
                // 无初始值,使用ZeroInitializer
                else {
                    ZeroInitializer zeroInitializer = new ZeroInitializer(arrayType);
                    IrBuilder.buildGlobalVariable(identToken.content, false, zeroInitializer);
                }
            } else {
                // 分配空间
                Alloca arrayPointer = IrBuilder.buildAllocaInstruction(arrayType, IrFactory.curBlock);
                // 加入符号表
                IrSymbolTableStack.addSymbolToPeek(identToken.content, arrayPointer);

                if (initValNode != null) {
                    initValNode.setLen(len);
                    initValNode.buildIr();

                    IrBuilder.buildStoreWithArrayInitVal(arrayPointer, IrFactory.synValueArray, IrFactory.curBlock);
                }
            }
        }
    }
}
