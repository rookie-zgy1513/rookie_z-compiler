package node;

import error.Error;
import error.ErrorHandler;
import error.ErrorType;
import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.types.CharType;
import ir.types.IntType;
import ir.types.PointerType;
import ir.types.ValueType;
import ir.values.Function;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.instructions.Icmp;
import symbol.FuncSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

import java.util.ArrayList;

import static symbol.SymbolType.*;

/**
 * @Description 一元表达式 UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class UnaryExpNode extends Node {

    private PrimaryExpNode primaryExpNode;
    private Token identToken;
    private Token lParent;
    private FuncRParamsNode funcRParamsNode;
    private Token rParent;
    private UnaryOpNode unaryOpNode;
    private UnaryExpNode unaryExpNode;

    public UnaryExpNode(PrimaryExpNode primaryExpNode, Token identToken,
                        Token lParent, FuncRParamsNode funcRParamsNode, Token rParent,
                        UnaryOpNode unaryOpNode, UnaryExpNode unaryExpNode) {
        super(NodeType.UnaryExp);
        this.primaryExpNode = primaryExpNode;
        this.identToken = identToken;
        this.lParent = lParent;
        this.funcRParamsNode = funcRParamsNode;
        this.rParent = rParent;
        this.unaryOpNode = unaryOpNode;
        this.unaryExpNode = unaryExpNode;
    }

    public int getDim() {
        if (primaryExpNode != null) {
            return primaryExpNode.getDim();
        } else if (identToken != null) {
            FuncSymbol symbol = (FuncSymbol) SymbolTableStack.getSymbol(identToken.content, SymbolType.Func);
            if (symbol == null) {
                return -2;
            } else if (symbol.getReturnType() == FuncSymbol.ReturnType.Void) {
                return -1;
            } else {
                return 0;
            }
        } else {
            return unaryExpNode.getDim();
        }
    }

    public SymbolType getType() {
        if (primaryExpNode != null) {
            return primaryExpNode.getType();
        }
        return null;
    }

    public int getParaSize() {
        if (funcRParamsNode != null) {
            return funcRParamsNode.getExpNodes().size();
        } else {
            return 0;
        }
    }

    public boolean checkSameType(SymbolType typeP, SymbolType typeR) {
        if (typeP == Int || typeP == ConstInt) {
            return (typeR == Int || typeR == ConstInt);
        } else if (typeP == Char || typeP == ConstChar) {
            return (typeR == Char || typeR == ConstChar);
        } else {
            return false;
        }
    }

    public boolean checkParamsIllegal(FuncSymbol funcSymbol) {
        if (funcRParamsNode == null) {
            return funcSymbol.getParams().isEmpty();
        } else {
            ArrayList<Symbol> fParams = funcSymbol.getParams();
            ArrayList<ExpNode> expNodes = funcRParamsNode.getExpNodes();
            if (fParams.size() != expNodes.size()) {
                ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                return false;
            }
            Symbol fParam;
            ExpNode rParam;
            int rParamDim, fParamDim;
            System.out.println(fParams.size());
            for (int i = 0; i < fParams.size(); i++) {
                fParam = fParams.get(i);
                rParam = expNodes.get(i);
                rParamDim = rParam.getDim();
                fParamDim = fParam.getSymbolDim();
                System.out.println(rParam.getType() + " " + rParamDim + " " + fParam.type + " " + fParamDim);
                if (rParamDim != -2 && fParamDim != rParamDim) {
                    return false;
                } else if (rParamDim == 1 && fParamDim == 1) {
                    SymbolType typeR = rParam.getType();
                    System.out.println(typeR + " " + fParam.type);
                    if (!checkSameType(fParam.type, typeR)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }

    @Override
    public void print() {
        if (primaryExpNode != null) {
            primaryExpNode.print();
        } else if (identToken != null) {
            identToken.print();
            lParent.print();
            if (funcRParamsNode != null) {
                funcRParamsNode.print();
            }
            rParent.print();
        } else {
            unaryOpNode.print();
            unaryExpNode.print();
        }
        printNodeType();
    }

    //  错误大户
    //  一元表达式 UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
    //// c d e j
    @Override
    public void visit() {
        if (primaryExpNode != null) {
            primaryExpNode.visit();
        }
        //  c d e j
        //  Ident '(' [FuncRParams] ')'
        else if (identToken != null) {
            if (ErrorUtil.checkUndefinedError(identToken)) {
                FuncSymbol symbol = (FuncSymbol) SymbolTableStack.getSymbol(identToken.content, SymbolType.Func);
                if (symbol == null) {
                    ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                } else if (symbol.getParams().size() != getParaSize()) {
                    ErrorHandler.addError(new Error(ErrorType.d, identToken.lineNum));
                } else if (!checkParamsIllegal(symbol)) {
                    ErrorHandler.addError(new Error(ErrorType.e, identToken.lineNum));
                }
            }
            if (funcRParamsNode != null) {
                funcRParamsNode.visit();
            }
        } else {
            unaryExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (IrFactory.isBuildingConstExp) {
            if (primaryExpNode != null) {
                primaryExpNode.buildIr();
            } else if (unaryOpNode != null) {
                // UnaryOp → '+' | '−' | '!'
                unaryExpNode.buildIr();
                if (unaryOpNode.getOpToken().type == TokenType.MINU) {
                    IrFactory.synInt = -IrFactory.synInt;
                } else if (unaryOpNode.getOpToken().type == TokenType.NOT) {
                    IrFactory.synInt = (IrFactory.synInt == 0) ? 1 : 0;
                }
            }
            IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
        } else {
            if (primaryExpNode != null) {
                primaryExpNode.buildIr();
            } else if (unaryOpNode != null) {
                unaryExpNode.buildIr();
                if (unaryOpNode.getOpToken().type == TokenType.MINU) {
                    if (IrFactory.synValue.getType() instanceof CharType) {
                        if (IrFactory.synValue instanceof ConstChar) {
                            IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                        } else {
                            IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                        }
                    }
                    IrFactory.synValue = IrBuilder.buildSubInstruction(ir.values.constants.ConstInt.ZERO(), IrFactory.synValue, IrFactory.curBlock);
                }
                // !value <=> value == 0
                else if (unaryOpNode.getOpToken().type == TokenType.NOT) {
                    // 这里得到的还是i1类型的值，需要转换为i32
                    if (IrFactory.synValue.getType() instanceof CharType) {
                        if (IrFactory.synValue instanceof ConstChar) {
                            IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                        } else {
                            IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                        }
                    }
                    IrFactory.synValue = IrBuilder.buildIcmpInstruction(
                            ir.values.constants.ConstInt.ZERO(), IrFactory.synValue,
                            Icmp.CondType.EQL, IrFactory.curBlock);
                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);  // TODO
                }
            }
            // Ident '(' [FuncRParams] ')'
            else if (identToken != null) {
                Function function = (Function) IrSymbolTableStack.getSymbol(identToken.content);
                assert function != null;
                ArrayList<Value> argRValues = new ArrayList<>();  // 实参列表
                // 带实参
                if (funcRParamsNode != null) {
                    ArrayList<Value> argFValues = function.getArgValues();  // 形参列表
                    ArrayList<ExpNode> expNodes = funcRParamsNode.getExpNodes();    // 实参的node形式
                    // 逐个参数进行解析
                    for (int i = 0; i < expNodes.size(); i++) {
                        ValueType fType = argFValues.get(i).getType();  // 形参要求的类型

                        // 如果形参要求指针类型，那么后续synValue第一次是指针类型时，不进行加载
                        if (fType instanceof PointerType) {
                            IrFactory.isBuildingPointerRParam = true;
                        }
                        expNodes.get(i).buildIr();
                        if (fType.getClass() != IrFactory.synValue.getType().getClass()) {
                            if (fType instanceof CharType && IrFactory.synValue.getType() instanceof IntType) {
                                if (IrFactory.synValue instanceof ConstInt) {
                                    int tmpInt = ((ConstInt) IrFactory.synValue).getValue() & 0xff;
                                    IrFactory.synValue = new ConstChar(8, tmpInt);
                                } else {
                                    IrFactory.synValue = IrBuilder.buildTruncInstruction(IrFactory.synValue, IrFactory.curBlock);
                                }
                            } else if (fType instanceof IntType && IrFactory.synValue.getType() instanceof CharType) {
                                if (IrFactory.synValue instanceof ConstChar) {
                                    IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                                } else {
                                    IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                                }
                            }
                        }
                        argRValues.add(IrFactory.synValue);   // 将解析完成的实参加入列表
                        IrFactory.isBuildingPointerRParam = false;
                    }
                }

                IrFactory.synValue = IrBuilder.buildCallInstruction(function, argRValues, IrFactory.curBlock);
                if (IrFactory.synValue.getType() instanceof CharType) {
                    if (IrFactory.synValue instanceof ConstChar) {
                        IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
            }
        }
    }

}
