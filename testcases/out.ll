; ModuleID = 'llvm-link'
source_filename = "llvm-link"
target datalayout = "e-m:o-i64:64-i128:128-n32:64-S128-Fn32"
target triple = "arm64-apple-macosx14.0.0"

@next = dso_local global [10000 x i32] zeroinitializer
@prev = dso_local global [10000 x i32] zeroinitializer
@PRINT_STRING_0 = dso_local constant [11 x i8] c"formula:  \00"
@PRINT_STRING_1 = dso_local constant [2 x i8] c"\0A\00"
@PRINT_STRING_2 = dso_local constant [11 x i8] c"simulate: \00"
@.str = private unnamed_addr constant [3 x i8] c"%c\00", align 1
@.str.1 = private unnamed_addr constant [3 x i8] c"%d\00", align 1
@.str.2 = private unnamed_addr constant [4 x i8] c"%d:\00", align 1
@.str.3 = private unnamed_addr constant [4 x i8] c" %d\00", align 1
@.str.4 = private unnamed_addr constant [2 x i8] c"\0A\00", align 1
@.str.5 = private unnamed_addr constant [3 x i8] c"%s\00", align 1

define dso_local i32 @simulate(i32 %arg0, i32 %arg1) {
b0:
  %i35 = alloca i32, align 4
  %i33 = alloca i32, align 4
  %i5 = alloca i32, align 4
  %i3 = alloca i32, align 4
  %i1 = alloca i32, align 4
  store i32 %arg0, ptr %i1, align 4
  store i32 %arg1, ptr %i3, align 4
  store i32 1, ptr %i5, align 4
  br label %b6

b6:                                               ; preds = %b8, %b0
  %i11 = load i32, ptr %i5, align 4
  %i12 = load i32, ptr %i1, align 4
  %i13 = icmp slt i32 %i11, %i12
  br i1 %i13, label %b7, label %b9

b7:                                               ; preds = %b6
  %i17 = load i32, ptr %i5, align 4
  %i18 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i17
  %i19 = load i32, ptr %i5, align 4
  %i20 = add i32 %i19, 1
  store i32 %i20, ptr %i18, align 4
  %i22 = load i32, ptr %i5, align 4
  %i23 = add i32 %i22, 1
  %i24 = getelementptr [10000 x i32], ptr @prev, i32 0, i32 %i23
  %i25 = load i32, ptr %i5, align 4
  store i32 %i25, ptr %i24, align 4
  br label %b8

b8:                                               ; preds = %b7
  %i14 = load i32, ptr %i5, align 4
  %i15 = add i32 %i14, 1
  store i32 %i15, ptr %i5, align 4
  br label %b6

b9:                                               ; preds = %b6
  %i27 = load i32, ptr %i1, align 4
  %i28 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i27
  store i32 1, ptr %i28, align 4
  %i30 = getelementptr [10000 x i32], ptr @prev, i32 0, i32 1
  %i31 = load i32, ptr %i1, align 4
  store i32 %i31, ptr %i30, align 4
  store i32 1, ptr %i33, align 4
  store i32 1, ptr %i5, align 4
  br label %b36

b36:                                              ; preds = %b38, %b9
  %i41 = load i32, ptr %i5, align 4
  %i42 = load i32, ptr %i1, align 4
  %i43 = icmp slt i32 %i41, %i42
  br i1 %i43, label %b37, label %b39

b37:                                              ; preds = %b36
  store i32 1, ptr %i35, align 4
  br label %b47

b38:                                              ; preds = %b50
  %i44 = load i32, ptr %i5, align 4
  %i45 = add i32 %i44, 1
  store i32 %i45, ptr %i5, align 4
  br label %b36

b39:                                              ; preds = %b36
  %i82 = load i32, ptr %i33, align 4
  ret i32 %i82

b47:                                              ; preds = %b49, %b37
  %i52 = load i32, ptr %i35, align 4
  %i53 = load i32, ptr %i3, align 4
  %i54 = icmp slt i32 %i52, %i53
  br i1 %i54, label %b48, label %b50

b48:                                              ; preds = %b47
  %i58 = load i32, ptr %i33, align 4
  %i59 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i58
  %i60 = load i32, ptr %i59, align 4
  store i32 %i60, ptr %i33, align 4
  br label %b49

b49:                                              ; preds = %b48
  %i55 = load i32, ptr %i35, align 4
  %i56 = add i32 %i55, 1
  store i32 %i56, ptr %i35, align 4
  br label %b47

b50:                                              ; preds = %b47
  %i62 = load i32, ptr %i33, align 4
  %i63 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i62
  %i64 = load i32, ptr %i63, align 4
  %i65 = getelementptr [10000 x i32], ptr @prev, i32 0, i32 %i64
  %i66 = load i32, ptr %i33, align 4
  %i67 = getelementptr [10000 x i32], ptr @prev, i32 0, i32 %i66
  %i68 = load i32, ptr %i67, align 4
  store i32 %i68, ptr %i65, align 4
  %i70 = load i32, ptr %i33, align 4
  %i71 = getelementptr [10000 x i32], ptr @prev, i32 0, i32 %i70
  %i72 = load i32, ptr %i71, align 4
  %i73 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i72
  %i74 = load i32, ptr %i33, align 4
  %i75 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i74
  %i76 = load i32, ptr %i75, align 4
  store i32 %i76, ptr %i73, align 4
  %i78 = load i32, ptr %i33, align 4
  %i79 = getelementptr [10000 x i32], ptr @next, i32 0, i32 %i78
  %i80 = load i32, ptr %i79, align 4
  store i32 %i80, ptr %i33, align 4
  br label %b38
}

define dso_local i32 @f(i32 %arg0, i32 %arg1) {
b0:
  %i17 = alloca i32, align 4
  %i9 = alloca i32, align 4
  %i3 = alloca i32, align 4
  %i1 = alloca i32, align 4
  store i32 %arg0, ptr %i1, align 4
  store i32 %arg1, ptr %i3, align 4
  %i7 = load i32, ptr %i1, align 4
  %i8 = icmp eq i32 %i7, 1
  br i1 %i8, label %b5, label %b6

b5:                                               ; preds = %b0
  ret i32 0

0:                                                ; No predecessors!
  br label %b6

b6:                                               ; preds = %0, %b0
  %i10 = load i32, ptr %i3, align 4
  %i11 = load i32, ptr %i1, align 4
  %i12 = sdiv i32 %i10, %i11
  %i13 = mul i32 %i12, %i11
  %i14 = sub i32 %i10, %i13
  %i15 = sub i32 %i14, 1
  store i32 %i15, ptr %i9, align 4
  %i18 = load i32, ptr %i1, align 4
  %i19 = sub i32 %i18, 1
  %i20 = load i32, ptr %i3, align 4
  %i21 = call i32 @f(i32 %i19, i32 %i20)
  store i32 %i21, ptr %i17, align 4
  %i27 = load i32, ptr %i17, align 4
  %i28 = icmp sle i32 0, %i27
  br i1 %i28, label %b26, label %b25

b23:                                              ; preds = %b26
  %i35 = load i32, ptr %i17, align 4
  %i36 = load i32, ptr %i9, align 4
  %i37 = add i32 %i35, %i36
  %i38 = add i32 %i37, 1
  ret i32 %i38

1:                                                ; No predecessors!
  br label %b24

b24:                                              ; preds = %2, %1
  ret i32 0

b25:                                              ; preds = %b26, %b6
  %i39 = load i32, ptr %i17, align 4
  %i40 = load i32, ptr %i1, align 4
  %i41 = load i32, ptr %i9, align 4
  %i42 = sub i32 %i40, %i41
  %i43 = sub i32 %i42, 1
  %i44 = sub i32 %i39, %i43
  ret i32 %i44

2:                                                ; No predecessors!
  br label %b24

b26:                                              ; preds = %b6
  %i29 = load i32, ptr %i17, align 4
  %i30 = load i32, ptr %i1, align 4
  %i31 = sub i32 %i30, 2
  %i32 = load i32, ptr %i9, align 4
  %i33 = sub i32 %i31, %i32
  %i34 = icmp sle i32 %i29, %i33
  br i1 %i34, label %b23, label %b25
}

define dso_local i32 @main() {
b0:
  %i6 = alloca i32, align 4
  %i5 = alloca i32, align 4
  %i4 = alloca i32, align 4
  %i1 = alloca i32, align 4
  %i2 = call i32 @getint()
  store i32 %i2, ptr %i1, align 4
  store i32 0, ptr %i6, align 4
  br label %b8

b8:                                               ; preds = %b10, %b0
  %i12 = load i32, ptr %i6, align 4
  %i13 = load i32, ptr %i1, align 4
  %i14 = icmp slt i32 %i12, %i13
  br i1 %i14, label %b9, label %b11

b9:                                               ; preds = %b8
  %i15 = call i32 @getint()
  store i32 %i15, ptr %i4, align 4
  %i17 = call i32 @getint()
  store i32 %i17, ptr %i5, align 4
  %i19 = load i32, ptr %i4, align 4
  %i20 = load i32, ptr %i5, align 4
  %i21 = call i32 @f(i32 %i19, i32 %i20)
  %i22 = add i32 %i21, 1
  %i23 = getelementptr [11 x i8], ptr @PRINT_STRING_0, i32 0, i32 0
  call void @putstr(ptr %i23)
  call void @putint(i32 %i22)
  %i26 = getelementptr [2 x i8], ptr @PRINT_STRING_1, i32 0, i32 0
  call void @putstr(ptr %i26)
  %i28 = load i32, ptr %i4, align 4
  %i29 = load i32, ptr %i5, align 4
  %i30 = call i32 @simulate(i32 %i28, i32 %i29)
  %i31 = getelementptr [11 x i8], ptr @PRINT_STRING_2, i32 0, i32 0
  call void @putstr(ptr %i31)
  call void @putint(i32 %i30)
  %i34 = getelementptr [2 x i8], ptr @PRINT_STRING_1, i32 0, i32 0
  call void @putstr(ptr %i34)
  %i36 = load i32, ptr %i6, align 4
  %i37 = add i32 %i36, 2
  %i38 = sub i32 %i37, 1
  store i32 %i38, ptr %i6, align 4
  br label %b10

b10:                                              ; preds = %b9
  br label %b8

b11:                                              ; preds = %b8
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
