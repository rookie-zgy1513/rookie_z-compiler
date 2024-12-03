package opt;

import backend.components.MipsBlock;
import backend.components.MipsFunction;
import backend.components.MipsModule;
import backend.instructions.MipsBinary;
import backend.instructions.MipsBranch;
import backend.instructions.MipsCall;
import backend.instructions.MipsComment;
import backend.instructions.MipsInstruction;
import backend.instructions.MipsLoad;
import backend.instructions.MipsMove;
import backend.instructions.MipsRet;
import backend.instructions.MipsStore;
import backend.operands.MipsImm;
import backend.operands.MipsLabel;
import backend.operands.MipsOperand;
import backend.operands.MipsRealReg;
import backend.reg.BlockLiveVarInfo;
import backend.utils.Pair;
import utils.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Objects;

/**
 * @Description 窥孔优化
 * @Author RooKie_Z
 * @Date 2024/11/28
 */
public class Peephole {

    private final MipsModule mipsModule = MipsModule.getInstance();

    /**
     * 上一轮中有没有进行优化
     * 如果有，则表明下一轮还有可能继续优化，因此优化不会停止
     */
    private boolean canOpt;

    public void pass() {
        canOpt = true;
        while (canOpt) {
            canOpt = false;
            for (MipsFunction function : mipsModule.getFunctions()) {
                ArrayList<MipsBlock> mipsBlocks = function.getMipsBlocks();
                int length = mipsBlocks.size();
                for (int i = 0; i < length; i++) {
                    addSub2Mov(mipsBlocks.get(i));
                    moveSamePlace(mipsBlocks.get(i));
                    moveOverlap(mipsBlocks.get(i));
                    MipsBlock nextBlock = (i < length - 1) ? mipsBlocks.get(i + 1) : null;
                    deleteUselessBranch(mipsBlocks.get(i), nextBlock);
                    storeLoad2Move(mipsBlocks.get(i));
                }
            }
            if (Config.openDataFlowPeepHole) {
                dataFlowPeephole();
            }
        }
    }

    /**
     * 处理无意义的加减法，即对于如下形式的指令：
     * add/sub r0, r0, 0 -> del
     * add/sub r0, r1, 0 -> move r0, r1
     */
    private void addSub2Mov(MipsBlock block) {
        LinkedList<MipsInstruction> newInstructions = new LinkedList<>();

        for (MipsInstruction instruction : block.getInstructions()) {
            boolean doOpt = false;
            if (instruction instanceof MipsBinary) {
                MipsBinary.BinaryType type = ((MipsBinary) instruction).getType();
                if (type == MipsBinary.BinaryType.SUBU || type == MipsBinary.BinaryType.ADDU) {
                    MipsOperand src2 = instruction.getSrc(2);
                    // 且最后一个操作数是0
                    if (src2 instanceof MipsImm && ((MipsImm) src2).getValue() == 0) {
                        MipsOperand dst = instruction.getDst();
                        MipsOperand src1 = instruction.getSrc(1);
                        doOpt = true;
                        // add/sub r0, r1, 0 -> move r0, r1
                        if (!dst.equals(src1)) {
                            MipsMove move = new MipsMove(dst, src1);
                            newInstructions.add(move);
                        }
                        // add/sub r0, r0, 0 -> del, 直接删除
                    }
                }
            }
            if (!doOpt) {
                newInstructions.add(instruction);
            } else {
                canOpt = true;
            }
        }
        block.setInstructions(newInstructions);
    }

    /**
     * 处理的是 mov 指令源和目的寄存器相同的情况
     * mov r0, r0 => null
     */
    private void moveSamePlace(MipsBlock block) {
        LinkedList<MipsInstruction> newInstructions = new LinkedList<>();

        for (MipsInstruction instruction : block.getInstructions()) {
            boolean doOpt = false;
            if (instruction instanceof MipsMove) {
                MipsOperand dst = instruction.getDst();
                MipsOperand src = instruction.getSrc(1);

                if (dst.equals(src)) {
                    doOpt = true;
                }
            }

            if (!doOpt) {
                newInstructions.add(instruction);
            } else {
                canOpt = true;
            }
        }

        block.setInstructions(newInstructions);
    }

    /**
     * 处理对同一个dst的连续mov，即对于如下形式的指令：
     * mov r0, r1
     * mov r0, r2
     * ...
     * mov r0, rk
     * -> mov r0, rk
     * 在前一步中，我们已经消除了move r0, r0的情况，因此这里可以放心地直接保留最后一条move指令
     */
    private void moveOverlap(MipsBlock block) {
        LinkedList<MipsInstruction> newInstructions = new LinkedList<>();
        LinkedList<MipsInstruction> oldInstructions = block.getInstructions();
        int len = oldInstructions.size();

        for (int i = 0; i < len; i++) {
            boolean doOpt = false;

            MipsInstruction instruction = oldInstructions.get(i);
            if (i < len - 1) {
                // 找出一堆连续的，dst相同的，move指令
                if (instruction instanceof MipsMove) {
                    // q是最后一个满足dst(q) == dst(i)的move指令的下标
                    int q = i + 1;
                    MipsOperand dst = oldInstructions.get(i).getDst();
                    MipsInstruction tail = oldInstructions.get(q);
                    while (q < len && tail instanceof MipsMove && tail.getDst().equals(dst)) {
                        q++;
                        tail = oldInstructions.get(q);
                    }
                    q--;
                    if (q > i) {
                        doOpt = true;
                        // 仅需插入最后一条move即可
                        newInstructions.add(oldInstructions.get(q));
                        i = q;
                    }
                }
            }

            if (!doOpt) {
                newInstructions.add(instruction);
            } else {
                canOpt = true;
            }
        }

        block.setInstructions(newInstructions);
    }

    /**
     * 处理向同一个地址的存储+加载的store+load对，即对于如下形式的指令：
     * store a, memory
     * load b, sameMemory
     * ->
     * move b, a
     */
    private void storeLoad2Move(MipsBlock block) {
        LinkedList<MipsInstruction> newInstructions = new LinkedList<>();
        LinkedList<MipsInstruction> oldInstructions = block.getInstructions();
        int len = oldInstructions.size();

        for (int i = 0; i < len; i++) {
            boolean doOpt = false;

            if (i < len - 1) {
                MipsInstruction instruction1 = oldInstructions.get(i);
                MipsInstruction instruction2 = oldInstructions.get(i + 1);
                // store + load && isByte equal
                if (instruction1 instanceof MipsStore && instruction2 instanceof MipsLoad) {
                    MipsOperand addr1 = ((MipsStore) instruction1).getBase();
                    MipsOperand offset1 = ((MipsStore) instruction1).getOffset();
                    MipsOperand addr2 = ((MipsLoad) instruction2).getBase();
                    MipsOperand offset2 = ((MipsLoad) instruction2).getOffset();
                    boolean isByte1 = ((MipsStore) instruction1).isByte();
                    boolean isByte2 = ((MipsLoad) instruction2).isByte();
                    if (addr1.equals(addr2) && offset1.equals(offset2) && (isByte1 == isByte2)) {
                        doOpt = true;
                        MipsOperand src = ((MipsStore) instruction1).getSrc();
                        MipsOperand dst = instruction2.getDst();
                        MipsMove move = new MipsMove(dst, src);
                        newInstructions.add(move);
                        i++;
                    }
                }
            }
            if (!doOpt) {
                newInstructions.add(oldInstructions.get(i));
            } else {
                canOpt = true;
            }
        }

        block.setInstructions(newInstructions);
    }

    private void deleteUselessBranch(MipsBlock block, MipsBlock nextBlock) {
        LinkedList<MipsInstruction> newInstructions = new LinkedList<>();

        for (MipsInstruction instruction : block.getInstructions()) {
            boolean doOpt = false;
            if (instruction instanceof MipsBranch) {
                boolean hasNoCond = ((MipsBranch) instruction).hasNoCond();
                boolean isNear = ((MipsBranch) instruction).getTarget().equals(nextBlock);
                if (isNear && hasNoCond) {
                    doOpt = true;
                }
            }
            if (!doOpt) {
                newInstructions.add(instruction);
            } else {
                canOpt = true;
            }
        }

        block.setInstructions(newInstructions);
    }

    //---------------------数据流窥孔---------------------

    /**
     * 这个数数据流窥孔的最重要的分析方法，它以基本块为单位进行分析
     * 最终我们获得的是一个 writerToReader 的映射，这个映射可以根据一个写指令去查询最后一次的与之相关的读指令
     * 之所以这个映射有用，是因为我们在数据流窥孔中会删除写指令或者改变写指令，
     * 而一旦改变，后面的读指令也应当发生改变，只有当写指令与读指令的距离小于窥孔的直径的时候，才是可以更改的
     *
     * @param mipsBlock 当前块
     * @return 两个映射
     */
    private Pair<HashMap<MipsOperand, MipsInstruction>, HashMap<MipsInstruction, MipsInstruction>> getLiveRangeInBlock(MipsBlock mipsBlock) {
        // 这个记录的是每个操作数与它最后一次被写的指令之间的映射
        HashMap<MipsOperand, MipsInstruction> lastWriter = new HashMap<>();
        // 这个记录的是 key = writer，value = reader 的映射
        // key -> value 记录的是一个写了某个寄存器的指令到其后读了某个寄存器的指令之间的映射
        // 因为 writerToReader 会持续更新，所以本质是记录着写指令到最后一条相关的读指令之间的映射
        HashMap<MipsInstruction, MipsInstruction> writerToReader = new HashMap<>();

        // 开始遍历每一条指令
        for (MipsInstruction instruction : mipsBlock.getInstructions()) {
            // 不同于 use 和 def，write 和 read 的范围更加大
            ArrayList<MipsOperand> writeRegs = instruction.getWriteRegs();
            ArrayList<MipsOperand> readRegs = instruction.getReadRegs();

            // 这里遍历每一个需要用到的寄存器，然后填写 writerToReader
            for (MipsOperand readReg : readRegs) {
                if (lastWriter.containsKey(readReg)) {
                    writerToReader.put(lastWriter.get(readReg), instruction);
                }
            }

            for (MipsOperand writeReg : writeRegs) {
                lastWriter.put(writeReg, instruction);
            }

            boolean hasSideEffect = instruction instanceof MipsBranch ||
                    instruction instanceof MipsCall ||
                    instruction instanceof MipsStore ||
                    instruction instanceof MipsRet ||
                    instruction instanceof MipsComment;

            writerToReader.put(instruction, hasSideEffect ? instruction : null);
        }

        return new Pair<>(lastWriter, writerToReader);
    }

    /*
     * 底下的这些属性都是为了避免繁琐的传参设计的，其实会一直发生变化
     */
    /**
     * 当前指令作为写指令的时候，所相关的最后一条读指令
     */
    private MipsInstruction lastReader = null;
    /**
     * 当前指令是否会对 sp 造成影响
     */
    private boolean notWriteSp = true;

    /**
     * 下一条指令的节点
     */
    private MipsInstruction nextInstruction = null;

    private void dataFlowPeephole() {
        for (MipsFunction function : MipsModule.getInstance().getFunctions()) {
            HashMap<MipsBlock, BlockLiveVarInfo> liveInfoMap = BlockLiveVarInfo.liveAnalysis(function);

            for (MipsBlock mipsBlock : function.getMipsBlocks()) {
                // liveOut 中存着出口活跃的寄存器
                HashSet<MipsOperand> liveOut = liveInfoMap.get(mipsBlock).getLiveOut();
                Pair<HashMap<MipsOperand, MipsInstruction>, HashMap<MipsInstruction, MipsInstruction>> retPair = getLiveRangeInBlock(mipsBlock);
                // lastWriter 可以根据寄存器查找上一个写者（最后一次写这个寄存器的指令）
                HashMap<MipsOperand, MipsInstruction> lastWriter = retPair.getFirst();
                // 将当前指令作为写指令，writerToReader 可以根据当前指令查询最后一次的读指令
                HashMap<MipsInstruction, MipsInstruction> writerToReader = retPair.getSecond();
                LinkedList<MipsInstruction> instructions = mipsBlock.getInstructions();
                LinkedList<MipsInstruction> newInstructions = new LinkedList<>();
                int size = instructions.size();
                for (int i = 0; i < size; i++) {
                    boolean doOpt = false;
                    MipsInstruction curInstr = instructions.get(i);
                    // 这个是判断当前指令写的寄存器是不是最后一次被写
                    boolean isLastWriter = curInstr.getDefRegs().stream().allMatch(def -> lastWriter.get(def).equals(curInstr));
                    // 这个用来指示当前指令写的寄存器是否在 liveOut 中
                    boolean writeRegInLiveOut = curInstr.getDefRegs().stream().anyMatch(liveOut::contains);
                    // 当前指令是否有条件
                    boolean hasNoCond = !(curInstr instanceof MipsBranch) || ((MipsBranch) curInstr).hasNoCond();

                    // 这里是数据流窥孔的精髓，我们考虑删除的指令必须被限定在基本块内，然后再被限定在窥孔内
                    // 其他的指令我们并不考虑
                    if (!(writeRegInLiveOut && isLastWriter) && hasNoCond) {
                        // 进行一波对于指令的提前分析
                        lastReader = writerToReader.get(curInstr);
                        notWriteSp = curInstr.getDefRegs().stream().noneMatch(def -> def.equals(MipsRealReg.SP));
                        nextInstruction = (i < size - 1) ? instructions.get(i + 1) : null;
                        boolean deleteFlag = false;
                        // 正式开始分析
                        if (deleteUselessLastWriter()) {
                            doOpt = true;
                            deleteFlag = true;
                        }
                        if (movDeleteReplace(curInstr) && !deleteFlag) {
                            doOpt = true;
                        }
                    }
                    if (!doOpt) {
                        newInstructions.add(curInstr);
                    } else {
                        canOpt = true;
                    }
                }
                mipsBlock.setInstructions(newInstructions);
            }
        }
    }

    /**
     * 这个用于删除没有用的写指令
     * some instruction contains a
     * live out doesn't contain a
     * 当一个指令写的寄存器没有被读，那么就是没用的
     * 除此之外还要看是否会改变 sp 指针，这种深远影响是不行的
     */
    private boolean deleteUselessLastWriter() {
        return lastReader == null && notWriteSp;
    }

    /**
     * mov a, b
     * some instruction(use a)
     * =>
     * some instruction(use b)
     */
    private boolean movDeleteReplace(MipsInstruction curInstruction) {
        if (nextInstruction == null) {
            return false;
        }

        if (curInstruction instanceof MipsMove) {
            MipsMove mipsMove = (MipsMove) curInstruction;
            // 我们不替换立即数和标签，是因为替换的风险很大
            MipsOperand mipsSrc = mipsMove.getSrc(1);
            if (mipsSrc instanceof MipsImm || mipsSrc instanceof MipsLabel) {
                return false;
            }

            // 检验是否是可以替换的
            boolean nextHasSideEffect =
                    nextInstruction instanceof MipsCall ||
                            nextInstruction instanceof MipsRet ||
                            nextInstruction instanceof MipsComment;

            if (!Objects.equals(lastReader, nextInstruction) || nextHasSideEffect) {
                return false;
            }

            // 替换指令中的读寄存器
            MipsOperand mipsDst = mipsMove.getDst();
            nextInstruction.replaceUseReg(mipsDst, mipsSrc);

            return true;
        }

        return false;
    }

}
