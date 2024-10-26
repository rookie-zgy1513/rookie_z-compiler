package frontend;

import error.Error;
import error.ErrorHandler;
import error.ErrorType;
import node.*;
import token.Token;
import token.TokenType;
import utils.Config;
import utils.Phases;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * @Description 在生日的高铁上写的语法分析程序
 * @Author RooKie_Z
 * @Date 2024/9/28
 */
public class Parser implements Phases {

    private final HashMap<TokenType, ErrorType> mismatchErrors = new HashMap<>() {{
        put(TokenType.SEMICN, ErrorType.i);
        put(TokenType.RPARENT, ErrorType.j);
        put(TokenType.RBRACK, ErrorType.k);
    }};

    // lexer结果
    private final ArrayList<Token> tokens;
    private final int maxLength;
    private int pos;
    private Token currentToken;
    private CompUnitNode result;
    private int posPinned = 0;

    public Parser(ArrayList<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
        this.maxLength = tokens.size() - 1;
        this.currentToken = (tokens.isEmpty()) ? null : tokens.get(pos);
    }

    @Override
    public void process() {
        if (!tokens.isEmpty()) {
            result = CompUnit();
        } else {
            result = null;
        }
    }

    @Override
    public void outputResult() {
        if (Config.outputParser) {
            result.print();
        }
    }

    public CompUnitNode getParsingResult() {
        return result;
    }

    //通过依次匹配理想语法成分来避免回溯
    public Token matchToken(TokenType tokenType) {
        if (currentToken.type == tokenType) {
            Token tmp = currentToken;
            if (pos < maxLength) {
                pos++;
                currentToken = tokens.get(pos);
            }
            return tmp;
        } else if (tokenType == TokenType.SEMICN || tokenType == TokenType.RPARENT || tokenType == TokenType.RBRACK) {
            int lineNum = tokens.get(pos - 1).lineNum;
            String str = tokenType.getStr();
            ErrorType errorType = mismatchErrors.get(tokenType);

            ErrorHandler.addError(new Error(errorType, lineNum));
            return new Token(str, lineNum, tokenType);
        }
        return null;
    }

    public boolean peek(int peekDis, TokenType tokenType) {
        if (pos + peekDis <= maxLength) {
            Token token = (peekDis == 0) ? currentToken : tokens.get(pos + peekDis);
            return token.type == tokenType;
        }
        return false;
    }

    public void pinToken() {
        posPinned = pos;
    }

    public void reflow() {
        pos = posPinned;
        currentToken = tokens.get(pos);
    }

    //开始进行递归下降分析，结合FIRST集和预读回溯法进行拆解

    // CompUnit → {Decl} {FuncDef} MainFuncDef
    // MainFuncDef  int main()
    // FuncDef      char/int/void f()
    // Decl         [const] int/char var =
    public CompUnitNode CompUnit() {
        ArrayList<DeclNode> declNodes = new ArrayList<>();
        ArrayList<FuncDefNode> funcDefNodes = new ArrayList<>();
        MainFuncDefNode mainFuncDefNode;

        // Decl，判断2个token后是否为(
        while (!peek(2, TokenType.LPARENT)) {
            declNodes.add(Decl());
        }

        //FuncDef
        while (!peek(1, TokenType.MAINTK)) {
            funcDefNodes.add(FuncDef());
        }

        // MainFuncDef
        mainFuncDefNode = MainFuncDef();
        return new CompUnitNode(declNodes, funcDefNodes, mainFuncDefNode);
    }

    //  Decl → ConstDecl | VarDecl
    public DeclNode Decl() {
        ConstDeclNode constDeclNode = null;
        VarDeclNode varDeclNode = null;
        if (currentToken.type == TokenType.CONSTTK) {
            constDeclNode = ConstDecl();
        } else {
            varDeclNode = VarDecl();
        }
        return new DeclNode(constDeclNode, varDeclNode);
    }

    // FuncDef → FuncType Ident '(' [FuncFParams] ')' Block
    public FuncDefNode FuncDef() {
        FuncTypeNode funcTypeNode = FuncType();
        Token identToken = matchToken(TokenType.IDENFR);
        Token lParent = matchToken(TokenType.LPARENT);
        FuncFParamsNode funcFParamsNode = null;
        if (currentToken.type == TokenType.INTTK || currentToken.type == TokenType.CHARTK || currentToken.type == TokenType.DOUBLETK) {
            funcFParamsNode = FuncFParams();
        }
        Token rParent = matchToken(TokenType.RPARENT);
        BlockNode blockNode = Block();
        return new FuncDefNode(funcTypeNode, identToken, lParent, funcFParamsNode, rParent, blockNode);
    }

    //MainFuncDef -> int main() Block
    public MainFuncDefNode MainFuncDef() {
        Token intToken = matchToken(TokenType.INTTK);
        Token mainToken = matchToken(TokenType.MAINTK);
        Token lParent = matchToken(TokenType.LPARENT);
        Token rParent = matchToken(TokenType.RPARENT);
        BlockNode blockNode = Block();
        return new MainFuncDefNode(intToken, mainToken, lParent, rParent, blockNode);
    }

    //ConstDecl → 'const' BType ConstDef { ',' ConstDef } ';'
    public ConstDeclNode ConstDecl() {
        Token constToken = matchToken(TokenType.CONSTTK);
        BTypeNode bTypeNode = BType();
        ArrayList<Token> commas = new ArrayList<>();
        ArrayList<ConstDefNode> constDefNodes = new ArrayList<>();
        constDefNodes.add(ConstDef(bTypeNode));
        while (currentToken.type == TokenType.COMMA) {
            commas.add(matchToken(TokenType.COMMA));
            constDefNodes.add(ConstDef(bTypeNode));
        }
        Token semicnToken = matchToken(TokenType.SEMICN);
        return new ConstDeclNode(constToken, bTypeNode, constDefNodes, commas, semicnToken);
    }

    // VarDecl → BType VarDef { ',' VarDef } ';'
    public VarDeclNode VarDecl() {
        BTypeNode bTypeNode = BType();
        ArrayList<VarDefNode> varDefNodes = new ArrayList<>();
        ArrayList<Token> commas = new ArrayList<>();
        varDefNodes.add(VarDef(bTypeNode));
        while (currentToken.type == TokenType.COMMA) {
            commas.add(matchToken(TokenType.COMMA));
            varDefNodes.add(VarDef(bTypeNode));
        }
        Token semicnToken = matchToken(TokenType.SEMICN);
        return new VarDeclNode(bTypeNode, varDefNodes, commas, semicnToken);
    }

    //函数类型 FuncType → 'void' | 'int' | 'char'
    public FuncTypeNode FuncType() {
        Token type;
        if (currentToken.type == TokenType.INTTK) {
            type = matchToken(TokenType.INTTK);
        } else if (currentToken.type == TokenType.CHARTK) {
            type = matchToken(TokenType.CHARTK);
        } else if (currentToken.type == TokenType.DOUBLETK) {
            type = matchToken(TokenType.DOUBLETK);
        } else {
            type = matchToken(TokenType.VOIDTK);
        }
        return new FuncTypeNode(type);
    }

    //BType → 'int' | 'char' 
    public BTypeNode BType() {
        Token token = null;
        if (currentToken.type == TokenType.INTTK) {
            token = matchToken(TokenType.INTTK);
        } else if (currentToken.type == TokenType.CHARTK) {
            token = matchToken(TokenType.CHARTK);
        } else if (currentToken.type == TokenType.DOUBLETK) {
            token = matchToken(TokenType.DOUBLETK);
        }
        return new BTypeNode(token);
    }

    // ConstDef → Ident [ '[' ConstExp ']' ] '=' ConstInitVal
    public ConstDefNode ConstDef(BTypeNode bTypeNode) {
        Token identToken = matchToken(TokenType.IDENFR);
        Token lBrack = null;
        ConstExpNode constExpNode = null;
        Token rBrack = null;
        if (currentToken.type == TokenType.LBRACK) {
            lBrack = matchToken(TokenType.LBRACK);
            constExpNode = ConstExp();
            rBrack = matchToken(TokenType.RBRACK);
        }
        Token assignToken = matchToken(TokenType.ASSIGN);
        ConstInitValNode constInitValNode = ConstInitVal();
        return new ConstDefNode(bTypeNode, identToken, lBrack, constExpNode, rBrack, assignToken, constInitValNode);
    }

    //ConstInitVal → ConstExp | '{' [ ConstExp { ',' ConstExp } ] '}' | StringConst
    public ConstInitValNode ConstInitVal() {
        ConstExpNode constExpNode = null;
        Token lBrace = null;
        ArrayList<ConstExpNode> constExpNodes = new ArrayList<>();
        ArrayList<Token> commas = new ArrayList<>();
        Token rBrace = null;
        Token stringConstToken = null;

        if (currentToken.type == TokenType.LBRACE) {
            lBrace = matchToken(TokenType.LBRACE);
            if (currentToken.type != TokenType.RBRACE) {
                constExpNodes.add(ConstExp());
                while (currentToken.type == TokenType.COMMA) {
                    commas.add(matchToken(TokenType.COMMA));
                    constExpNodes.add(ConstExp());
                }
            }
            rBrace = matchToken(TokenType.RBRACE);
        } else if (currentToken.type == TokenType.STRCON) {
            stringConstToken = matchToken(TokenType.STRCON);
        } else {
            constExpNode = ConstExp();
        }
        return new ConstInitValNode(constExpNode, lBrace, constExpNodes, commas, rBrace, stringConstToken);
    }

    //ConstExp → AddExp
    public ConstExpNode ConstExp() {
        AddExpNode addExpNode = AddExp();
        return new ConstExpNode(addExpNode);
    }

    // VarDef → Ident [ '[' ConstExp ']' ] | Ident [ '[' ConstExp ']' ] '=' InitVal
    public VarDefNode VarDef(BTypeNode bTypeNode) {
        Token identToken = matchToken(TokenType.IDENFR);
        Token lBracketToken = null;
        ConstExpNode constExpNode = null;
        Token rBracketToken = null;
        Token assignToken = null;
        InitValNode initValNode = null;
        if (currentToken.type == TokenType.LBRACK) {
            lBracketToken = matchToken(TokenType.LBRACK);
            constExpNode = ConstExp();
            rBracketToken = matchToken(TokenType.RBRACK);
        }
        if (currentToken.type == TokenType.ASSIGN) {
            assignToken = matchToken(TokenType.ASSIGN);
            initValNode = InitVal();
        }
        return new VarDefNode(bTypeNode, identToken, lBracketToken, constExpNode, rBracketToken, assignToken, initValNode);
    }

    //InitVal → Exp | '{' [ Exp { ',' Exp } ] '}' | StringConst
    public InitValNode InitVal() {
        ExpNode expNode = null;
        Token lBrace = null;
        ArrayList<ExpNode> expNodes = new ArrayList<>();
        ArrayList<Token> commas = new ArrayList<>();
        Token rBrace = null;
        Token stringConstToken = null;

        if (currentToken.type == TokenType.LBRACE) {
            lBrace = matchToken(TokenType.LBRACE);
            if (currentToken.type != TokenType.RBRACE) {
                expNodes.add(Exp());
                while (currentToken.type == TokenType.COMMA) {
                    commas.add(matchToken(TokenType.COMMA));
                    expNodes.add(Exp());
                }
            }
            rBrace = matchToken(TokenType.RBRACE);
        } else if (currentToken.type == TokenType.STRCON) {
            stringConstToken = matchToken(TokenType.STRCON);
        } else {
            expNode = Exp();
        }
        return new InitValNode(expNode, lBrace, expNodes, commas, rBrace, stringConstToken);
    }

    //FuncFParams → FuncFParam { ',' FuncFParam }
    public FuncFParamsNode FuncFParams() {
        ArrayList<FuncFParamNode> funcFParamNodes = new ArrayList<>();
        ArrayList<Token> commas = new ArrayList<>();
        funcFParamNodes.add(FuncFParam());
        while (currentToken.type == TokenType.COMMA) {
            commas.add(matchToken(TokenType.COMMA));
            funcFParamNodes.add(FuncFParam());
        }
        return new FuncFParamsNode(funcFParamNodes, commas);
    }

    //FuncFParam → BType Ident ['[' ']']
    public FuncFParamNode FuncFParam() {
        BTypeNode bTypeNode = BType();
        Token identToken = matchToken(TokenType.IDENFR);
        Token lBrack = null;
        Token rBrack = null;
        if (currentToken.type == TokenType.LBRACK) {
            lBrack = matchToken(TokenType.LBRACK);
            rBrack = matchToken(TokenType.RBRACK);
        }
        return new FuncFParamNode(bTypeNode, identToken, lBrack, rBrack);
    }

    //Block → '{' { BlockItem } '}'
    public BlockNode Block() {
        Token lbraceToken = matchToken(TokenType.LBRACE);
        ArrayList<BlockItemNode> blockItemNodes = new ArrayList<>();
        Token rbraceToken = null;
        while (currentToken.type != TokenType.RBRACE) {
            blockItemNodes.add(BlockItem());
        }
        rbraceToken = matchToken(TokenType.RBRACE);
        return new BlockNode(lbraceToken, blockItemNodes, rbraceToken);
    }

    //BlockItem → Decl | Stmt
    public BlockItemNode BlockItem() {
        DeclNode declNode = null;
        StmtNode stmtNode = null;

        if (currentToken.type == TokenType.CONSTTK || currentToken.type == TokenType.INTTK || currentToken.type == TokenType.CHARTK || currentToken.type == TokenType.DOUBLETK) {
            declNode = Decl();
        } else {
            stmtNode = Stmt();
        }
        return new BlockItemNode(declNode, stmtNode);
    }
/*语句 Stmt → LVal '=' Exp ';' // i
            | [Exp] ';' // i
            | Block
            | 'if' '(' Cond ')' Stmt [ 'else' Stmt ] // j
            | 'for' '(' [ForStmt] ';' [Cond] ';' [ForStmt] ')' Stmt
            | 'break' ';' | 'continue' ';' // i
            | 'return' [Exp] ';' // i
            | LVal '=' 'getint''('')'';' // i j
            | LVal '=' 'getchar''('')'';' // i j
            | 'printf''('StringConst {','Exp}')'';' // i j
*/

    public StmtNode Stmt() {
        StmtType type;
        ArrayList<Token> tokens = new ArrayList<>();
        ArrayList<Node> nodes = new ArrayList<>();
        ArrayList<Boolean> condFlag = new ArrayList<>(Arrays.asList(false, false, false));

        switch (currentToken.type) {
            case LBRACE -> {
                //Block
                nodes.add(Block());
                type = StmtType.BLOCK;
            }
            case IFTK -> {
                //IF
                tokens.add(matchToken(TokenType.IFTK));
                tokens.add(matchToken(TokenType.LPARENT));
                nodes.add(Cond());
                tokens.add(matchToken(TokenType.RPARENT));
                nodes.add(Stmt());
                if (currentToken.type == TokenType.ELSETK) {
                    tokens.add(matchToken(TokenType.ELSETK));
                    nodes.add(Stmt());
                }
                type = StmtType.IF;
            }
            case REPEATTK -> {
                //REPEAT
                tokens.add(matchToken(TokenType.REPEATTK));
                nodes.add(Stmt());
                // until (
                tokens.add(matchToken(TokenType.UNTILTK));
                tokens.add(matchToken(TokenType.LPARENT));
                // cond
                nodes.add(Cond());
                // ) ;
                tokens.add(matchToken(TokenType.RPARENT));
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.REPEAT;
            }
            case DOTK -> {
                //DO
                tokens.add(matchToken(TokenType.DOTK));
                nodes.add(Stmt());
                // while (
                tokens.add(matchToken(TokenType.WHILETK));
                tokens.add(matchToken(TokenType.LPARENT));
                // cond
                nodes.add(Cond());
                // ) ;
                tokens.add(matchToken(TokenType.RPARENT));
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.DO;
            }
            case FORTK -> {
                //'for' '(' [ForStmt] ';' [Cond] ';' [forStmt] ')' Stmt
                tokens.add(matchToken(TokenType.FORTK));
                tokens.add(matchToken(TokenType.LPARENT));

                //First ForStmt
                if (currentToken.type != TokenType.SEMICN) {
                    nodes.add(ForStmt());
                    condFlag.set(0, true);
                }
                tokens.add(matchToken(TokenType.SEMICN));
                if (currentToken.type != TokenType.SEMICN) {
                    //Cond
                    nodes.add(Cond());
                    condFlag.set(1, true);
                }
                tokens.add(matchToken(TokenType.SEMICN));
                //Second Forstmt
                if (currentToken.type != TokenType.RPARENT) {
                    nodes.add(ForStmt());
                    condFlag.set(2, true);
                }
                tokens.add(matchToken(TokenType.RPARENT));

                nodes.add(Stmt());
                type = StmtType.FOR;
            }
            case BREAKTK -> {
                // 'break' ';'
                tokens.add(matchToken(TokenType.BREAKTK));
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.BREAK;
            }
            case CONTINUETK -> {
                // 'continue' ';'
                tokens.add(matchToken(TokenType.CONTINUETK));
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.CONTINUE;
            }
            case RETURNTK -> {
                //  'return' [Exp] ';' // f i
                // 警惕J问题造成的空指针
                tokens.add(matchToken(TokenType.RETURNTK));
                if (ExpNode.judgeExpFirstSet(currentToken.type)) {
                    nodes.add(Exp());
                }
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.RETURN;
            }
            case PRINTFTK -> {
                //'printf''('StringConst {','Exp}')'';'
                tokens.add(matchToken(TokenType.PRINTFTK));
                tokens.add(matchToken(TokenType.LPARENT));
                tokens.add(matchToken(TokenType.STRCON));
                while (currentToken.type == TokenType.COMMA) {
                    tokens.add(matchToken(TokenType.COMMA));
                    nodes.add(Exp());
                }
                tokens.add(matchToken(TokenType.RPARENT));
                tokens.add(matchToken(TokenType.SEMICN));
                type = StmtType.PRINT;
            }
            default -> {
                // 最喜欢的一集
                // 余下四种情况：
                //  LVal '=' Exp ';'
                //  [Exp] ';'
                //  LVal '=' 'getint''('')'';'
                //  LVal '=' 'getchar''('')'';'

                if (currentToken.type == TokenType.SEMICN) {
                    //直接匹配，最喜欢的一集
                    tokens.add(matchToken(TokenType.SEMICN));
                    type = StmtType.EXP;
                } else {
                    pinToken();
                    LValNode lValNode = LVal();
                    if (currentToken.type == TokenType.ASSIGN) {
                        nodes.add(lValNode);
                        tokens.add(matchToken(TokenType.ASSIGN));
                        //  LVal '=' 'getint''('')'';'
                        //  LVal '=' 'getchar''('')'';'
                        if (currentToken.type == TokenType.GETINTTK) {
                            tokens.add(matchToken(TokenType.GETINTTK));
                            tokens.add(matchToken(TokenType.LPARENT));
                            tokens.add(matchToken(TokenType.RPARENT));
                            tokens.add(matchToken(TokenType.SEMICN));
                            type = StmtType.LVALGETINT;
                        } else if (currentToken.type == TokenType.GETCHARTK) {
                            tokens.add(matchToken(TokenType.GETCHARTK));
                            tokens.add(matchToken(TokenType.LPARENT));
                            tokens.add(matchToken(TokenType.RPARENT));
                            tokens.add(matchToken(TokenType.SEMICN));
                            type = StmtType.LVALGETCHR;
                        } else {
                            // LVal '=' Exp ';'
                            nodes.add(Exp());
                            tokens.add(matchToken(TokenType.SEMICN));
                            type = StmtType.LVALASSIGN;
                        }
                    } else {
                        reflow();
                        ExpNode expNode = Exp();
                        nodes.add(expNode);
                        tokens.add(matchToken(TokenType.SEMICN));
                        type = StmtType.EXP;
                    }
                }
            }
        }
        return new StmtNode(type, tokens, nodes, condFlag);
    }

    // LVal → Ident ['[' Exp ']']
    public LValNode LVal() {
        Token identToken = matchToken(TokenType.IDENFR);
        Token lBrack = null;
        ExpNode expNode = null;
        Token rBrack = null;

        if (currentToken.type == TokenType.LBRACK) {
            lBrack = matchToken(TokenType.LBRACK);
            expNode = Exp();
            rBrack = matchToken(TokenType.RBRACK);
        }

        return new LValNode(identToken, lBrack, expNode, rBrack);
    }

    //ForStmt → LVal '=' Exp
    public ForStmtNode ForStmt() {
        LValNode lValNode = LVal();
        Token assignToken = matchToken(TokenType.ASSIGN);
        ExpNode expNode = Exp();
        return new ForStmtNode(lValNode, assignToken, expNode);
    }

    //Cond → LOrExp
    public CondNode Cond() {
        LOrExpNode lOrExpNode = LOrExp();
        return new CondNode(lOrExpNode);
    }

    //Exp → AddExp
    public ExpNode Exp() {
        AddExpNode addExpNode = AddExp();
        return new ExpNode(addExpNode);
    }

    // AddExp → MulExp | AddExp ('+' | '−') MulExp
    public AddExpNode AddExp() {
        AddExpNode addExpNode = null;
        Token opToken = null;
        MulExpNode mulExpNode = MulExp();

        while (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINU) {
            addExpNode = new AddExpNode(addExpNode, opToken, mulExpNode);
            opToken = matchToken(currentToken.type);
            mulExpNode = MulExp();
        }
        return new AddExpNode(addExpNode, opToken, mulExpNode);
    }

    //PrimaryExp → '(' Exp ')' | LVal | Number | Character
    public PrimaryExpNode PrimaryExp() {
        Token lParent = null;
        ExpNode expNode = null;
        Token rParent = null;
        LValNode lValNode = null;
        NumberNode numberNode = null;
        CharacterNode characterNode = null;

        if (currentToken.type == TokenType.LPARENT) {
            lParent = matchToken(TokenType.LPARENT);
            expNode = Exp();
            rParent = matchToken(TokenType.RPARENT);
        } else if (currentToken.type == TokenType.INTCON || currentToken.type == TokenType.HEXCON || currentToken.type == TokenType.FLOATCON) {
            numberNode = Number();
        } else if (currentToken.type == TokenType.CHRCON) {
            characterNode = Character();
        } else {
            lValNode = LVal();
        }
        return new PrimaryExpNode(lParent, expNode, rParent, lValNode, numberNode, characterNode);
    }

    public NumberNode Number() {
        Token intConstToken = null;
        Token hexConstToken = null;
        Token floatConstToken = null;

        if (currentToken.type == TokenType.INTCON) {
            intConstToken = matchToken(TokenType.INTCON);
        } else if (currentToken.type == TokenType.FLOATCON) {
            floatConstToken = matchToken(TokenType.FLOATCON);
        } else {
            hexConstToken = matchToken(TokenType.HEXCON);
        }
        return new NumberNode(intConstToken, hexConstToken, floatConstToken);
    }

    public CharacterNode Character() {
        Token charConstToken = matchToken(TokenType.CHRCON);
        return new CharacterNode(charConstToken);
    }

    //UnaryExp → PrimaryExp | Ident '(' [FuncRParams] ')' | UnaryOp UnaryExp
    public UnaryExpNode UnaryExp() {
        PrimaryExpNode primaryExpNode = null;
        Token identToken = null;
        Token lParent = null;
        FuncRParamsNode funcRParamsNode = null;
        Token rParent = null;
        UnaryOpNode unaryOpNode = null;
        UnaryExpNode unaryExpNode = null;
        if (currentToken.type == TokenType.IDENFR && peek(1, TokenType.LPARENT)) {
            identToken = matchToken(TokenType.IDENFR);
            lParent = matchToken(TokenType.LPARENT);
            if (ExpNode.judgeExpFirstSet(currentToken.type)) {
                funcRParamsNode = FuncRParams();
            }
            rParent = matchToken(TokenType.RPARENT);
        } else if (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINU || currentToken.type == TokenType.NOT) {
            unaryOpNode = UnaryOp();
            unaryExpNode = UnaryExp();
        } else {
            primaryExpNode = PrimaryExp();
        }
        return new UnaryExpNode(primaryExpNode, identToken, lParent, funcRParamsNode, rParent, unaryOpNode, unaryExpNode);
    }

    //UnaryOp → '+' | '−' | '!'
    public UnaryOpNode UnaryOp() {
        Token opToken;
        if (currentToken.type == TokenType.PLUS || currentToken.type == TokenType.MINU || currentToken.type == TokenType.NOT) {
            opToken = matchToken(currentToken.type);
        } else {
            // 没有op默认'+'号
            opToken = matchToken(TokenType.PLUS);
        }
        return new UnaryOpNode(opToken);
    }

    //FuncRParams → Exp { ',' Exp }
    public FuncRParamsNode FuncRParams() {
        ArrayList<ExpNode> expNodes = new ArrayList<>();
        ArrayList<Token> commas = new ArrayList<>();
        expNodes.add(Exp());
        while (currentToken.type == TokenType.COMMA) {
            commas.add(matchToken(TokenType.COMMA));
            expNodes.add(Exp());
        }
        return new FuncRParamsNode(expNodes, commas);
    }

    //MulExp → UnaryExp | MulExp ('*' | '/' | '%') UnaryExp
    public MulExpNode MulExp() {
        UnaryExpNode unaryExpNode = UnaryExp();
        Token opToken = null;
        MulExpNode mulExpNode = null;

        while (currentToken.type == TokenType.MULT || currentToken.type == TokenType.DIV || currentToken.type == TokenType.MOD) {
            mulExpNode = new MulExpNode(unaryExpNode, opToken, mulExpNode);
            opToken = matchToken(currentToken.type);
            unaryExpNode = UnaryExp();
        }

        return new MulExpNode(unaryExpNode, opToken, mulExpNode);
    }

    //RelExp → AddExp | RelExp ('<' | '>' | '<=' | '>=') AddExp
    public RelExpNode RelExp() {
        RelExpNode relExpNode = null;
        Token relToken = null;
        AddExpNode addExpNode = AddExp();

        while (currentToken.type == TokenType.LSS || currentToken.type == TokenType.GRE || currentToken.type == TokenType.LEQ || currentToken.type == TokenType.GEQ) {
            relExpNode = new RelExpNode(relExpNode, relToken, addExpNode);
            relToken = matchToken(currentToken.type);
            addExpNode = AddExp();
        }
        return new RelExpNode(relExpNode, relToken, addExpNode);
    }

    //EqExp → RelExp | EqExp ('==' | '!=') RelExp
    public EqExpNode EqExp() {
        EqExpNode eqExpNode = null;
        Token judgeToken = null;
        RelExpNode relExpNode = RelExp();

        while (currentToken.type == TokenType.EQL || currentToken.type == TokenType.NEQ) {
            eqExpNode = new EqExpNode(eqExpNode, relExpNode, judgeToken);
            judgeToken = matchToken(currentToken.type);
            relExpNode = RelExp();
        }
        return new EqExpNode(eqExpNode, relExpNode, judgeToken);
    }

    //LAndExp → EqExp | LAndExp '&&' EqExp
    public LAndExpNode LAndExp() {
        LAndExpNode lAndExpNode = null;
        Token andToken = null;
        EqExpNode eqExpNode = EqExp();

        while (currentToken.type == TokenType.AND) {
            lAndExpNode = new LAndExpNode(lAndExpNode, andToken, eqExpNode);
            andToken = matchToken(currentToken.type);
            eqExpNode = EqExp();
        }
        return new LAndExpNode(lAndExpNode, andToken, eqExpNode);
    }

    //LOrExp → LAndExp | LOrExp '||' LAndExp
    public LOrExpNode LOrExp() {
        LOrExpNode lOrExpNode = null;
        Token orToken = null;
        LAndExpNode lAndExpNode = LAndExp();

        while (currentToken.type == TokenType.OR) {
            lOrExpNode = new LOrExpNode(lOrExpNode, lAndExpNode, orToken);
            orToken = matchToken(currentToken.type);
            lAndExpNode = LAndExp();
        }
        return new LOrExpNode(lOrExpNode, lAndExpNode, orToken);
    }
}
