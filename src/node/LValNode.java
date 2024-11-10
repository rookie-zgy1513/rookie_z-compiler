package node;

import error.ErrorUtil;
import ir.IrBuilder;
import ir.IrFactory;
import ir.IrSymbolTableStack;
import ir.IrUtil;
import ir.types.ArrayType;
import ir.types.CharType;
import ir.types.IntType;
import ir.types.PointerType;
import ir.types.ValueType;
import ir.values.GlobalVariable;
import ir.values.Value;
import ir.values.constants.ConstArray;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.constants.Constant;
import ir.values.instructions.Alloca;
import symbol.CharSymbol;
import symbol.FuncSymbol;
import symbol.NumSymbol;
import symbol.Symbol;
import symbol.SymbolTableStack;
import symbol.SymbolType;
import token.Token;

/**
 * @Description 左值表达式 LVal → Ident ['[' Exp ']']
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class LValNode extends Node {

    private Token identToken;
    private Token lBrack;
    private ExpNode expNode;
    private Token rBrack;

    public LValNode(Token identToken, Token lBrack, ExpNode expNode, Token rbrack) {
        super(NodeType.LVal);
        this.identToken = identToken;
        this.lBrack = lBrack;
        this.expNode = expNode;
        this.rBrack = rbrack;
    }

    public Token getIdentToken() {
        return identToken;
    }

    public int getDim() {
        Symbol symbol = SymbolTableStack.getSymbol(identToken.content, null);
        if (symbol == null || (symbol instanceof FuncSymbol)) {
            return -2;
        }
        int dim;
        if (symbol instanceof NumSymbol) {
            NumSymbol numSymbol = (NumSymbol) symbol;
            dim = (expNode != null) ? numSymbol.getDim() - 1 : numSymbol.getDim();
        } else {
            CharSymbol charSymbol = (CharSymbol) symbol;
            dim = (expNode != null) ? charSymbol.getDim() - 1 : charSymbol.getDim();
        }
        return Math.max(-1, dim);
    }

    public SymbolType getType() {
        Symbol symbol = SymbolTableStack.getSymbol(identToken.content, null);
        if (symbol == null) {
            return null;
        } else if (symbol instanceof FuncSymbol) {
            return ((FuncSymbol) symbol).transReturnType2Type();
        } else {
            return symbol.type;
        }
    }

    @Override
    public void print() {
        identToken.print();
        if (lBrack != null) {
            lBrack.print();
            expNode.print();
            rBrack.print();
        }
        printNodeType();
    }

    //  左值表达式 LVal → Ident ['[' Exp ']'] // c k
    @Override
    public void visit() {
        ErrorUtil.checkUndefinedError(identToken);
        if (expNode != null) {
            expNode.visit();
        }
    }

    @Override
    public void buildIr() {
        Value lvalValue = IrSymbolTableStack.getSymbol(identToken.content);
        assert lvalValue != null;

        if (lvalValue.getType() instanceof IntType || lvalValue.getType() instanceof CharType) {
            if (IrFactory.isBuildingConstExp) {
                IrFactory.synInt = lvalValue.getType() instanceof IntType ? ((ConstInt) lvalValue).getValue() : ((ConstChar) lvalValue).getValue();
            } else {
                IrFactory.synValue = lvalValue;
            }
        } else {
            ValueType valueType = IrUtil.getPointingTypeOfPointer(lvalValue);

            if (valueType instanceof IntType || valueType instanceof CharType) {
                if (IrFactory.isBuildingConstExp && lvalValue instanceof GlobalVariable) {
                    ConstInt initValue = (ConstInt) (((GlobalVariable) lvalValue).getInitValue());
                    IrFactory.synInt = initValue.getValue();
                } else {
                    IrFactory.synValue = lvalValue;
                }
            } else if (valueType instanceof PointerType) {
                Value fParamValue = IrBuilder.buildLoadInstruction(lvalValue, IrFactory.curBlock);
                if (expNode == null) {
                    IrFactory.synValue = fParamValue;
                } else {
                    expNode.buildIr();
                    if (IrFactory.synValue.getType() instanceof CharType) {
                        if (IrFactory.synValue instanceof ConstChar) {
                            IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                        } else {
                            IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                        }
                    }
                    Value indexValue = IrFactory.synValue;

                    Value ptrVal = IrBuilder.buildGetElementPtrInstruction(fParamValue, indexValue, IrFactory.curBlock);
                    if (IrUtil.getPointingTypeOfPointer(fParamValue) instanceof ArrayType) {
                        // System.out.println("can't delete");
                        ptrVal = IrBuilder.buildRankDownInstruction(ptrVal, IrFactory.curBlock);
                    }
                    IrFactory.synValue = ptrVal;
                }
            } else if (valueType instanceof ArrayType) {
                if (IrFactory.isBuildingConstExp) {
                    Constant initVal;
                    if (lvalValue instanceof GlobalVariable) {
                        initVal = ((GlobalVariable) lvalValue).getInitValue();
                    } else {
                        initVal = ((Alloca) lvalValue).getInitValue();
                    }
                    if (expNode != null) {
                        expNode.buildIr();
                        initVal = ((ConstArray) initVal).getElements().get(IrFactory.synInt);
                    }
                    IrFactory.synInt = ((ConstInt) initVal).getValue();
                } else {
                    if (expNode != null) {
                        expNode.buildIr();
                        lvalValue = IrBuilder.buildGetElementPtrInstruction(lvalValue, ConstInt.ZERO(), IrFactory.synValue, IrFactory.curBlock);
                    }

                    if (IrUtil.getPointingTypeOfPointer(lvalValue) instanceof ArrayType) {
                        lvalValue = IrBuilder.buildRankDownInstruction(lvalValue, IrFactory.curBlock);
                    }

                    IrFactory.synValue = lvalValue;
                }
            }

        }

    }

}
