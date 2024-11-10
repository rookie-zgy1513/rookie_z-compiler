#!/bin/bash

# 获取测试数据序号
read test_case_number

# 进入testcases目录
# cd testcases

# 将llvm_ir.txt内容写入llvm_ir.ll
cat testcases/llvm_ir.txt > testcases/llvm_ir.ll

# 使用llvm-link链接llvm_ir.ll和lib.ll
llvm-link testcases/llvm_ir.ll testcases/lib.ll -S -o testcases/out.ll

# 使用lli执行out.ll并将输出重定向到output_llvm.txt

lli testcases/out.ll< 资料/code/testcase$test_case_number/in.txt > testcases/output_llvm.txt

# 比较output_llvm.txt和../资料/code/testcase{test_case_number}/ans.txt
diff -b testcases/output_llvm.txt 资料/code/testcase$test_case_number/ans.txt

# 检查比较结果
if [ $? -eq 0 ]; then
  echo "Test case $test_case_number passed."
else
  echo "Test case $test_case_number failed."
fi