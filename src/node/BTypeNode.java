package node;

import token.Token;

/**
 * @Description BType
 * @Author RooKie_Z
 * @Date 2024/9/25
 */
public class BTypeNode extends Node {
    private Token BTypeToken;

    public BTypeNode(Token BTypeToken) {
        super(NodeType.BType);
        this.BTypeToken = BTypeToken;
    }

    public Token getBTypeToken() {
        return BTypeToken;
    }

    @Override
    public void print() {
        BTypeToken.print();
    }

    @Override
    public void visit() {

    }

    @Override
    public void buildIr() {

    }
}
