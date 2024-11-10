package node;

import ir.types.ValueType;
import token.Token;

import java.util.ArrayList;

/**
 * @Description 语句块 Block → '{' { BlockItem } '}'
 * @Author RooKie_Z
 * @Date 2024/9/27
 */
public class BlockNode extends Node {

    private Token lbraceToken;
    private ArrayList<BlockItemNode> blockItemNodes;
    private Token rbraceToken;
    private ValueType blockReturnType;

    public BlockNode(Token lbraceToken, ArrayList<BlockItemNode> blockItemNodes, Token rbraceToken) {
        super(NodeType.Block);
        this.lbraceToken = lbraceToken;
        this.blockItemNodes = blockItemNodes;
        this.rbraceToken = rbraceToken;
    }

    public ArrayList<BlockItemNode> getBlockItemNodes() {
        return blockItemNodes;
    }

    public Token getRbraceToken() {
        return rbraceToken;
    }

    public void setBlockReturnType(ValueType blockReturnType) {
        this.blockReturnType = blockReturnType;
        for (BlockItemNode blockItemNode : blockItemNodes) {
            blockItemNode.setStmtReturnType(blockReturnType);
        }
    }

    //Block → '{' { BlockItem } '}'
    @Override
    public void print() {
        lbraceToken.print();
        if (!blockItemNodes.isEmpty()) {
            for (BlockItemNode blockItemNode : blockItemNodes) {
                blockItemNode.print();
            }
        }
        rbraceToken.print();
        printNodeType();
    }

    @Override
    public void visit() {
        for (BlockItemNode blockItemNode : blockItemNodes) {
            blockItemNode.visit();
        }
    }

    @Override
    public void buildIr() {
        for (BlockItemNode blockItemNode : blockItemNodes) {
            blockItemNode.buildIr();
        }
    }
}
