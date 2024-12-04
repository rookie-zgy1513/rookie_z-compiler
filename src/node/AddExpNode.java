package node;

import ir.IrBuilder;
import ir.IrFactory;
import ir.types.CharType;
import ir.values.Value;
import ir.values.constants.ConstChar;
import ir.values.constants.ConstInt;
import symbol.SymbolType;
import token.Token;
import token.TokenType;

/**
 * @Description 加减表达式 AddExp → MulExp | AddExp ('+' | '−') MulExp
 * @Author RooKie_Z
 * @Date 2024/9/26
 */
public class AddExpNode extends Node {

    private AddExpNode addExpNode;
    private Token opToken;
    private MulExpNode mulExpNode;

    public AddExpNode(AddExpNode addExpNode, Token opToken, MulExpNode mulExpNode) {
        super(NodeType.AddExp);
        this.addExpNode = addExpNode;
        this.opToken = opToken;
        this.mulExpNode = mulExpNode;
    }

    public int getDim() {
        return mulExpNode.getDim();
    }

    public SymbolType getType() {
        return mulExpNode.getType();
    }

    // AddExp → MulExp | AddExp ('+' | '−') MulExp
    @Override
    public void print() {
        if (opToken == null) {
            mulExpNode.print();
        } else {
            addExpNode.print();
            opToken.print();
            mulExpNode.print();
        }
        printNodeType();
    }

    //  加减表达式 AddExp → MulExp | AddExp ('+' | '−') MulExp
    @Override
    public void visit() {
        if (opToken == null) {
            mulExpNode.visit();
        } else {
            addExpNode.visit();
            mulExpNode.visit();
        }
    }

    @Override
    public void buildIr() {
        if (IrFactory.isBuildingConstExp) {
            if (opToken == null) {
                mulExpNode.buildIr();
            } else {
                addExpNode.buildIr();
                int ans = IrFactory.synInt;
                mulExpNode.buildIr();

                if (opToken.type == TokenType.MINU) {
                    ans -= IrFactory.synInt;
                } else {
                    ans += IrFactory.synInt;
                }
                IrFactory.synInt = ans;
            }
            IrFactory.synValue = new ConstInt(32, IrFactory.synInt);
        } else {
            if (opToken == null) {
                mulExpNode.buildIr();
            } else {
                addExpNode.buildIr();
                if (IrFactory.synValue.getType() instanceof CharType) {
                    if (IrFactory.synValue instanceof ConstChar) {
                        IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
                Value op1 = IrFactory.synValue;
                mulExpNode.buildIr();
                if (IrFactory.synValue.getType() instanceof CharType) {
                    if (IrFactory.synValue instanceof ConstChar) {
                        IrFactory.synValue = new ConstInt(32, ((ConstChar) IrFactory.synValue).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildZextInstruction(IrFactory.synValue, IrFactory.curBlock);
                    }
                }
                Value op2 = IrFactory.synValue;

                if (opToken.type == TokenType.MINU) {
                    if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() - ((ConstInt) op2).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildSubInstruction(op1, op2, IrFactory.curBlock);
                    }
                } else {
                    if (op1 instanceof ConstInt && op2 instanceof ConstInt) {
                        IrFactory.synValue = new ConstInt(32, ((ConstInt) op1).getValue() + ((ConstInt) op2).getValue());
                    } else {
                        IrFactory.synValue = IrBuilder.buildAddInstruction(op1, op2, IrFactory.curBlock);
                    }
                }
            }
        }
    }

}
