package node;

import ir.types.CharType;
import ir.types.IntType;
import ir.types.ValueType;
import ir.types.VoidType;
import symbol.FuncSymbol;
import token.Token;
import token.TokenType;

/**
 * @Description 函数类型 FuncType → 'void' | 'int' | 'char'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class FuncTypeNode extends Node {

    private Token funcType;

    public FuncTypeNode(Token funcType) {
        super(NodeType.FuncType);
        this.funcType = funcType;
    }

    public FuncSymbol.ReturnType getReturnType() {
        if (funcType.type == TokenType.CHARTK) {
            return FuncSymbol.ReturnType.Char;
        } else if (funcType.type == TokenType.INTTK) {
            return FuncSymbol.ReturnType.Int;
        } else {
            return FuncSymbol.ReturnType.Void;
        }
    }

    public ValueType getReturnValueType() {
        if (funcType.type == TokenType.INTTK) {
            return new IntType(32);
        } else if (funcType.type == TokenType.CHARTK) {
            return new CharType(8);
        } else {
            return new VoidType();
        }
    }

    @Override
    public void print() {
        funcType.print();
        printNodeType();
    }

    @Override
    public void visit() {

    }

    @Override
    public void buildIr() {

    }
}
