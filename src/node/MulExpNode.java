package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.CharType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import ir.values.instructions.Mul;
import ir.values.instructions.Sdiv;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 乘除模表达式 MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class MulExpNode extends Node {

    private UnaryExpNode unaryExpNode;
    private Token opToken;
    private MulExpNode mulExpNode;

    public MulExpNode(UnaryExpNode unaryExpNode, Token opToken, MulExpNode mulExpNode) {
        super(NodeType.MulExp);
        this.unaryExpNode = unaryExpNode;
        this.opToken = opToken;
        this.mulExpNode = mulExpNode;
    }

    public int getDim() {
        return unaryExpNode.getDim();
    }

    public SymbolType getType() {
        return unaryExpNode.getType();
    }

    // MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
    @Override
    public void print() {
        if (opToken == null) {
            unaryExpNode.print();
        } else {
            mulExpNode.print();
            opToken.print();
            unaryExpNode.print();
        }
        printNodeType();
    }

    //  乘除模表达式 MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
    @Override
    public void visit() {
        if (opToken == null) {
            unaryExpNode.visit();
        } else {
            mulExpNode.visit();
            unaryExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (IrFactory.isBuildingConstExp) {
            if (opToken == null) {
                unaryExpNode.buildIr();
            } else {
                mulExpNode.buildIr();
                int ans = IrFactory.synInt;
                unaryExpNode.buildIr();
                if (opToken.type == TokenType.MULT) {
                    ans *= IrFactory.synInt;
                } else if (opToken.type == TokenType.DIV) {
                    ans /= IrFactory.synInt;
                } else if (opToken.type == TokenType.MOD) {
                    ans %= IrFactory.synInt;
                } else if (opToken.type == TokenType.POW) {
                    int b = IrFactory.synInt;
                    ans += b;
                    int res = 1;
                    for (int i = 1; i <= b; i++) {
                        res *= ans;
                    }
                    ans = (b == 0) ? 1 : res;
                }
                IrFactory.synInt = ans;
            }
            IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
        } else {
            if (opToken == null) {
                unaryExpNode.buildIr();
            } else {
                mulExpNode.buildIr();
                if (IrFactory.synValue.getType() instanceof CharType) {
                    if (IrFactory.synValue instanceof ConstChar) {
                        IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
                Value op1 = IrFactory.synValue;
                unaryExpNode.buildIr();
                if (IrFactory.synValue.getType() instanceof CharType) {
                    if (IrFactory.synValue instanceof ConstChar) {
                        IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
                Value op2 = IrFactory.synValue;

                if (opToken.type == TokenType.MULT) {
                    if ((op1 instanceof ConstInt && ((ConstInt) op1).getValue() == 0) || (op2 instanceof ConstInt && ((ConstInt) op2).getValue() == 0)) {
                        IrFactory.synValue = new ConstInt(32, 0);
                    } else if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() * ((ConstInt) op2).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildMulInstruction(op1, op2, IrFactory.curBlock);
                    }
                } else if (opToken.type == TokenType.DIV) {
                    if ((op1 instanceof ConstInt && ((ConstInt) op1).getValue() == 0) || (op2 instanceof ConstInt && ((ConstInt) op2).getValue() == 0)) {
                        IrFactory.synValue = new ConstInt(32, 0);
                    } else if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() / ((ConstInt) op2).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildSdivInstruction(op1, op2, IrFactory.curBlock);
                    }
                }
                // 取模可以替换为以下公式
                // x % y = x - ( x / y ) * y
                else if (opToken.type == TokenType.MOD) {
                    if (op2 instanceof ConstInt && ((ConstInt) op2).getValue() == 1) {
                        IrFactory.synValue = IrBuilder.buildSremInstruction(op1, op2, IrFactory.curBlock);
                    } else if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() % ((ConstInt) op2).getValue());
                    } else if (op1.equals(op2)) {
                        IrFactory.synValue = new ConstInt(32, 0);
                    } else if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() % ((ConstInt) op2).getValue());
                    }
                    // 不能优化，则直接替换为公式
                    else {
                        Sdiv div = IrBuilder.buildSdivInstruction(op1, op2, IrFactory.curBlock);
                        Mul mul = IrBuilder.buildMulInstruction(div, op2, IrFactory.curBlock);
                        IrFactory.synValue = IrBuilder.buildSubInstruction(op1, mul, IrFactory.curBlock);
                    }
                } else if (opToken.type == TokenType.POW) {
                    if (op2 instanceof ConstInt) {
                        if (op1 instanceof ConstInt) {
                            int a = ((ConstInt) op1).getValue();
                            int b = ((ConstInt) op2).getValue();
                            int ans = 1;
                            int res = a + b;
                            for (int i = 1; i <= b; i++) {
                                ans *= res;
                            }
                            IrFactory.synValue = new ConstInt(32, ans);
                        } else {
                            int b = ((ConstInt) op2).getValue();
                            if (b == 0) {
                                IrFactory.synValue = new ConstInt(32, 1);
                            } else {
                                IrFactory.synValue = IrBuilder.buildAddInstruction(op1, op2, IrFactory.curBlock);
                                Value op3 = IrFactory.synValue;
                                for (int i = 1; i < b; i++) {
                                    IrFactory.synValue = IrBuilder.buildMulInstruction(IrFactory.synValue, op3, IrFactory.curBlock);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

}
