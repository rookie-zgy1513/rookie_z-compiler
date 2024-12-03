; ModuleID = 'llvm-link'
source_filename = "llvm-link"
target datalayout = "e-m:o-i64:64-i128:128-n32:64-S128-Fn32"
target triple = "arm64-apple-macosx14.0.0"

@a = dso_local global [10 x i32] [i32 0, i32 1, i32 2, i32 3, i32 4, i32 5, i32 6, i32 7, i32 8, i32 9]
@PRINT_STRING_0 = dso_local constant [3 x i8] c", \00"
@PRINT_STRING_1 = dso_local constant [2 x i8] c"\0A\00"
@.str = private unnamed_addr constant [3 x i8] c"%c\00", align 1
@.str.1 = private unnamed_addr constant [3 x i8] c"%d\00", align 1
@.str.2 = private unnamed_addr constant [4 x i8] c"%d:\00", align 1
@.str.3 = private unnamed_addr constant [4 x i8] c" %d\00", align 1
@.str.4 = private unnamed_addr constant [2 x i8] c"\0A\00", align 1
@.str.5 = private unnamed_addr constant [3 x i8] c"%s\00", align 1

define dso_local i32 @fib(i32 %arg0) {
b0:
  %i6 = icmp eq i32 %arg0, 1
  br i1 %i6, label %b3, label %b4

b3:                                               ; preds = %b0
  ret i32 1

b4:                                               ; preds = %b0
  %i10 = icmp eq i32 %arg0, 2
  br i1 %i10, label %b7, label %b8

b7:                                               ; preds = %b4
  ret i32 2

b8:                                               ; preds = %b4
  %i12 = sub i32 %arg0, 1
  %i13 = call i32 @fib(i32 %i12)
  %i15 = sub i32 %arg0, 2
  %i16 = call i32 @fib(i32 %i15)
  %i17 = add i32 %i13, %i16
  ret i32 %i17
}

define dso_local i32 @main() {
b0:
  %i5 = call i32 @getint()
  %i7 = call i32 @getint()
  %i11 = mul i32 %i5, %i7
  %i12 = sub i32 0, %i11
  %i13 = call i32 @fib(i32 4)
  %i14 = mul i32 %i12, %i13
  %i15 = add i32 %i14, 0
  %i16 = getelementptr [10 x i32], ptr @a, i32 0, i32 1
  %i17 = load i32, ptr %i16, align 4
  %i18 = mul i32 %i17, 1
  %i19 = add i32 %i15, %i18
  %i20 = sdiv i32 1, 2
  %i21 = sub i32 %i19, %i20
  %i22 = sdiv i32 %i21, 5
  %i24 = mul i32 7, 5923
  %i25 = sdiv i32 %i24, 56
  %i26 = mul i32 %i25, 56
  %i27 = sub i32 %i24, %i26
  %i28 = mul i32 %i27, 57
  %i29 = call i32 @fib(i32 5)
  %i30 = add i32 %i29, 2
  %i31 = call i32 @fib(i32 %i30)
  %i32 = sub i32 %i28, %i31
  %i33 = add i32 1, 2
  %i34 = sdiv i32 89, 2
  %i35 = mul i32 %i34, 36
  %i36 = sub i32 %i35, 53
  %i37 = sdiv i32 %i36, 1
  %i38 = mul i32 %i37, 6
  %i39 = sub i32 %i33, %i38
  %i40 = mul i32 45, 56
  %i41 = sdiv i32 %i40, 85
  %i42 = sub i32 %i41, 56
  %i43 = mul i32 35, 56
  %i44 = sdiv i32 %i43, 4
  %i45 = add i32 %i42, %i44
  %i46 = sub i32 %i45, 9
  %i47 = mul i32 2, %i46
  %i48 = sub i32 %i39, %i47
  %i49 = add i32 %i32, %i48
  %i52 = sub i32 0, 6
  %i54 = getelementptr [10 x i32], ptr @a, i32 0, i32 0
  %i55 = getelementptr [10 x i32], ptr @a, i32 0, i32 0
  %i56 = load i32, ptr %i55, align 4
  %i59 = mul i32 %i22, %i22
  %i60 = add i32 %i56, %i59
  store i32 %i60, ptr %i54, align 4
  %i62 = getelementptr [10 x i32], ptr @a, i32 0, i32 1
  %i63 = getelementptr [10 x i32], ptr @a, i32 0, i32 1
  %i64 = load i32, ptr %i63, align 4
  %i67 = mul i32 %i22, %i22
  %i68 = add i32 %i64, %i67
  store i32 %i68, ptr %i62, align 4
  %i70 = getelementptr [10 x i32], ptr @a, i32 0, i32 2
  %i71 = getelementptr [10 x i32], ptr @a, i32 0, i32 2
  %i72 = load i32, ptr %i71, align 4
  %i75 = mul i32 %i22, %i22
  %i76 = add i32 %i72, %i75
  store i32 %i76, ptr %i70, align 4
  %i78 = getelementptr [10 x i32], ptr @a, i32 0, i32 3
  %i79 = getelementptr [10 x i32], ptr @a, i32 0, i32 3
  %i80 = load i32, ptr %i79, align 4
  %i83 = mul i32 %i22, %i22
  %i84 = add i32 %i80, %i83
  store i32 %i84, ptr %i78, align 4
  %i86 = getelementptr [10 x i32], ptr @a, i32 0, i32 4
  %i87 = getelementptr [10 x i32], ptr @a, i32 0, i32 4
  %i88 = load i32, ptr %i87, align 4
  %i91 = mul i32 %i22, %i22
  %i92 = add i32 %i88, %i91
  store i32 %i92, ptr %i86, align 4
  %i94 = getelementptr [10 x i32], ptr @a, i32 0, i32 5
  %i95 = getelementptr [10 x i32], ptr @a, i32 0, i32 5
  %i96 = load i32, ptr %i95, align 4
  %i99 = mul i32 %i22, %i22
  %i100 = add i32 %i96, %i99
  store i32 %i100, ptr %i94, align 4
  %i102 = getelementptr [10 x i32], ptr @a, i32 0, i32 6
  %i103 = getelementptr [10 x i32], ptr @a, i32 0, i32 6
  %i104 = load i32, ptr %i103, align 4
  %i107 = mul i32 %i22, %i22
  %i108 = add i32 %i104, %i107
  store i32 %i108, ptr %i102, align 4
  %i110 = getelementptr [10 x i32], ptr @a, i32 0, i32 7
  %i111 = getelementptr [10 x i32], ptr @a, i32 0, i32 7
  %i112 = load i32, ptr %i111, align 4
  %i115 = mul i32 %i22, %i22
  %i116 = add i32 %i112, %i115
  store i32 %i116, ptr %i110, align 4
  %i118 = getelementptr [10 x i32], ptr @a, i32 0, i32 8
  %i119 = getelementptr [10 x i32], ptr @a, i32 0, i32 8
  %i120 = load i32, ptr %i119, align 4
  %i123 = mul i32 %i22, %i22
  %i124 = add i32 %i120, %i123
  store i32 %i124, ptr %i118, align 4
  %i126 = getelementptr [10 x i32], ptr @a, i32 0, i32 9
  %i127 = getelementptr [10 x i32], ptr @a, i32 0, i32 9
  %i128 = load i32, ptr %i127, align 4
  %i131 = mul i32 %i22, %i22
  %i132 = add i32 %i128, %i131
  store i32 %i132, ptr %i126, align 4
  br label %b135

b135:                                             ; preds = %b137, %b0
  %p169 = phi i32 [ 0, %b0 ], [ %i148, %b137 ]
  %i140 = icmp slt i32 %p169, 10
  br i1 %i140, label %b136, label %b138

b136:                                             ; preds = %b135
  %i142 = getelementptr [10 x i32], ptr @a, i32 0, i32 %p169
  %i143 = load i32, ptr %i142, align 4
  call void @putint(i32 %i143)
  %i145 = getelementptr [3 x i8], ptr @PRINT_STRING_0, i32 0, i32 0
  call void @putstr(ptr %i145)
  %i148 = add i32 %p169, 1
  br label %b137

b137:                                             ; preds = %b136
  br label %b135

b138:                                             ; preds = %b135
  %i153 = getelementptr [2 x i8], ptr @PRINT_STRING_1, i32 0, i32 0
  call void @putstr(ptr %i153)
  call void @putint(i32 %p169)
  %i156 = getelementptr [3 x i8], ptr @PRINT_STRING_0, i32 0, i32 0
  call void @putstr(ptr %i156)
  call void @putint(i32 %i49)
  %i159 = getelementptr [3 x i8], ptr @PRINT_STRING_0, i32 0, i32 0
  call void @putstr(ptr %i159)
  call void @putint(i32 %i52)
  %i162 = getelementptr [2 x i8], ptr @PRINT_STRING_1, i32 0, i32 0
  call void @putstr(ptr %i162)
  ret i32 0
}

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define i32 @getchar() #0 {
  %1 = alloca i8, align 1
  %2 = call i32 (ptr, ...) @scanf(ptr noundef @.str, ptr noundef %1)
  %3 = load i8, ptr %1, align 1
  %4 = sext i8 %3 to i32
  ret i32 %4
}

declare i32 @scanf(ptr noundef, ...) #1

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define i32 @getint() #0 {
  %1 = alloca i32, align 4
  %2 = call i32 (ptr, ...) @scanf(ptr noundef @.str.1, ptr noundef %1)
  br label %3

3:                                                ; preds = %6, %0
  %4 = call i32 @getchar()
  %5 = icmp ne i32 %4, 10
  br i1 %5, label %6, label %7

6:                                                ; preds = %3
  br label %3, !llvm.loop !5

7:                                                ; preds = %3
  %8 = load i32, ptr %1, align 4
  ret i32 %8
}

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define i32 @getarray(ptr noundef %0) #0 {
  %2 = alloca ptr, align 8
  %3 = alloca i32, align 4
  %4 = alloca i32, align 4
  store ptr %0, ptr %2, align 8
  %5 = call i32 (ptr, ...) @scanf(ptr noundef @.str.1, ptr noundef %3)
  store i32 0, ptr %4, align 4
  br label %6

6:                                                ; preds = %16, %1
  %7 = load i32, ptr %4, align 4
  %8 = load i32, ptr %3, align 4
  %9 = icmp slt i32 %7, %8
  br i1 %9, label %10, label %19

10:                                               ; preds = %6
  %11 = load ptr, ptr %2, align 8
  %12 = load i32, ptr %4, align 4
  %13 = sext i32 %12 to i64
  %14 = getelementptr inbounds i32, ptr %11, i64 %13
  %15 = call i32 (ptr, ...) @scanf(ptr noundef @.str.1, ptr noundef %14)
  br label %16

16:                                               ; preds = %10
  %17 = load i32, ptr %4, align 4
  %18 = add nsw i32 %17, 1
  store i32 %18, ptr %4, align 4
  br label %6, !llvm.loop !7

19:                                               ; preds = %6
  %20 = load i32, ptr %3, align 4
  ret i32 %20
}

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define void @putint(i32 noundef %0) #0 {
  %2 = alloca i32, align 4
  store i32 %0, ptr %2, align 4
  %3 = load i32, ptr %2, align 4
  %4 = call i32 (ptr, ...) @printf(ptr noundef @.str.1, i32 noundef %3)
  ret void
}

declare i32 @printf(ptr noundef, ...) #1

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define void @putch(i32 noundef %0) #0 {
  %2 = alloca i32, align 4
  store i32 %0, ptr %2, align 4
  %3 = load i32, ptr %2, align 4
  %4 = call i32 (ptr, ...) @printf(ptr noundef @.str, i32 noundef %3)
  ret void
}

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define void @putarray(i32 noundef %0, ptr noundef %1) #0 {
  %3 = alloca i32, align 4
  %4 = alloca ptr, align 8
  %5 = alloca i32, align 4
  store i32 %0, ptr %3, align 4
  store ptr %1, ptr %4, align 8
  %6 = load i32, ptr %3, align 4
  %7 = call i32 (ptr, ...) @printf(ptr noundef @.str.2, i32 noundef %6)
  store i32 0, ptr %5, align 4
  br label %8

8:                                                ; preds = %19, %2
  %9 = load i32, ptr %5, align 4
  %10 = load i32, ptr %3, align 4
  %11 = icmp slt i32 %9, %10
  br i1 %11, label %12, label %22

12:                                               ; preds = %8
  %13 = load ptr, ptr %4, align 8
  %14 = load i32, ptr %5, align 4
  %15 = sext i32 %14 to i64
  %16 = getelementptr inbounds i32, ptr %13, i64 %15
  %17 = load i32, ptr %16, align 4
  %18 = call i32 (ptr, ...) @printf(ptr noundef @.str.3, i32 noundef %17)
  br label %19

19:                                               ; preds = %12
  %20 = load i32, ptr %5, align 4
  %21 = add nsw i32 %20, 1
  store i32 %21, ptr %5, align 4
  br label %8, !llvm.loop !8

22:                                               ; preds = %8
  %23 = call i32 (ptr, ...) @printf(ptr noundef @.str.4)
  ret void
}

; Function Attrs: noinline nounwind optnone ssp uwtable(sync)
define void @putstr(ptr noundef %0) #0 {
  %2 = alloca ptr, align 8
  store ptr %0, ptr %2, align 8
  %3 = load ptr, ptr %2, align 8
  %4 = call i32 (ptr, ...) @printf(ptr noundef @.str.5, ptr noundef %3)
  ret void
}

attributes #0 = { noinline nounwind optnone ssp uwtable(sync) "frame-pointer"="non-leaf" "no-trapping-math"="true" "stack-protector-buffer-size"="8" "target-cpu"="apple-m1" "target-features"="+aes,+altnzcv,+ccdp,+ccidx,+complxnum,+crc,+dit,+dotprod,+flagm,+fp-armv8,+fp16fml,+fptoint,+fullfp16,+jsconv,+lse,+neon,+pauth,+perfmon,+predres,+ras,+rcpc,+rdm,+sb,+sha2,+sha3,+specrestrict,+ssbs,+v8.1a,+v8.2a,+v8.3a,+v8.4a,+v8a,+zcm,+zcz" }
attributes #1 = { "frame-pointer"="non-leaf" "no-trapping-math"="true" "stack-protector-buffer-size"="8" "target-cpu"="apple-m1" "target-features"="+aes,+altnzcv,+ccdp,+ccidx,+complxnum,+crc,+dit,+dotprod,+flagm,+fp-armv8,+fp16fml,+fptoint,+fullfp16,+jsconv,+lse,+neon,+pauth,+perfmon,+predres,+ras,+rcpc,+rdm,+sb,+sha2,+sha3,+specrestrict,+ssbs,+v8.1a,+v8.2a,+v8.3a,+v8.4a,+v8a,+zcm,+zcz" }

!llvm.ident = !{!0}
!llvm.module.flags = !{!1, !2, !3, !4}

!0 = !{!"Homebrew clang version 19.1.1"}
!1 = !{i32 1, !"wchar_size", i32 4}
!2 = !{i32 8, !"PIC Level", i32 2}
!3 = !{i32 7, !"uwtable", i32 1}
!4 = !{i32 7, !"frame-pointer", i32 1}
!5 = distinct !{!5, !6}
!6 = !{!"llvm.loop.mustprogress"}
!7 = distinct !{!7, !6}
!8 = distinct !{!8, !6}
