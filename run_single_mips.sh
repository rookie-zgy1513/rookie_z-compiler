#!/bin/bash

# 获取测试数据序号
read test_case_number

# 进入testcases目录
# cd testcases

# cp 资料/code/testcase$test_case_number/testfile.txt testcases/testfile6.txt

# /Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home/bin/java -Dfile.encoding=UTF-8 -jar /Users/zhengguangyi/Desktop/编译原理/my_compiler/rookie_z-compiler/rookie_z-compiler.jar


MARS_JAR_FILE="/Users/zhengguangyi/Desktop/编译原理/MARS-2024.jar"
MIPS_FILE="testcases/mips.txt"
INPUT_FILE="资料/code/testcase$test_case_number/in.txt"
OUTPUT_FILE="testcases/output_mips.txt"
INST_STAT_FILE="InstructionStatistics.txt"

# Check if the input file exists
if [[ ! -f "$INPUT_FILE" ]]; then
    echo "Input file $INPUT_FILE does not exist."
    exit 1
fi
echo "Input file $INPUT_FILE exists."

if [[ ! -f "$MARS_JAR_FILE" ]]; then
    echo "MARS Jar file $MARS_JAR_FILE does not exist."
    exit 1
fi
echo "MARS Jar file $MARS_JAR_FILE exists."

if [[ ! -f "$MIPS_FILE" ]]; then
    echo "MIPS file $MIPS_FILE does not exist. create MIPS file"
    exit 1
fi
echo "MIPS file $MIPS_FILE exists."


# Execute the program and redirect input/output
echo "Executing the program with input from input.txt..."
java -jar $MARS_JAR_FILE $MIPS_FILE < $INPUT_FILE | sed '1,2d' > $OUTPUT_FILE
exit_code=$?

echo "================= 🛡️ Exit Code 🛡️ =================="
echo $exit_code
echo "================= 🌟 Std Input 🌟 =================="
cat $INPUT_FILE
echo ""
echo "================= 🚀 Std Output 🚀 ================="
cat $OUTPUT_FILE
echo ""
echo "================= ✅ Ans Check  ✅ ================="
# 比较output_llvm.txt和../资料/code/testcase{test_case_number}/ans.txt
diff -b <(sed '/^\s*$/d' $OUTPUT_FILE) <(sed '/^\s*$/d' 资料/code/testcase$test_case_number/ans.txt)
# 检查比较结果
if [ $? -eq 0 ]; then
  echo "Test case $test_case_number passed."
else
  echo "Test case $test_case_number failed."
fi
echo ""
echo "================= 📝 Instr Stat 📝 ================="
cat $INST_STAT_FILE
echo "~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"

if [[ $exit_code -eq 0 ]]; then
    echo "Program executed successfully. Output redirected to output.txt."
else
    echo "Error executing the program. Exit code: $exit_code"
    exit 1
fi

# Indicate completion
echo "Program execution completed."
