@next = dso_local global [10000 x i32] zeroinitializer
@prev = dso_local global [10000 x i32] zeroinitializer
@PRINT_STRING_0 = dso_local constant [11 x i8]  c"formula:  \00"
@PRINT_STRING_1 = dso_local constant [2 x i8]  c"\0a\00"
@PRINT_STRING_2 = dso_local constant [11 x i8]  c"simulate: \00"

declare i32 @getint()
declare i32 @getchar()
declare void @putint(i32)
declare void @putch(i32)
declare void @putstr(i8*)
define dso_local i32 @simulate(i32 %arg0, i32 %arg1) {
b0:
	%i35 = alloca i32
	%i33 = alloca i32
	%i5 = alloca i32
	%i3 = alloca i32
	%i1 = alloca i32
	store i32 %arg0, i32* %i1
	store i32 %arg1, i32* %i3
	store i32 1, i32* %i5
	br label %b6
b6:
	%i11 = load i32, i32* %i5
	%i12 = load i32, i32* %i1
	%i13 = icmp slt i32 %i11, %i12
	br i1 %i13, label %b7, label %b9
b7:
	%i17 = load i32, i32* %i5
	%i18 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i17
	%i19 = load i32, i32* %i5
	%i20 = add i32 %i19, 1
	store i32 %i20, i32* %i18
	%i22 = load i32, i32* %i5
	%i23 = add i32 %i22, 1
	%i24 = getelementptr [10000 x i32], [10000 x i32]* @prev, i32 0, i32 %i23
	%i25 = load i32, i32* %i5
	store i32 %i25, i32* %i24
	br label %b8
b8:
	%i14 = load i32, i32* %i5
	%i15 = add i32 %i14, 1
	store i32 %i15, i32* %i5
	br label %b6
b9:
	%i27 = load i32, i32* %i1
	%i28 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i27
	store i32 1, i32* %i28
	%i30 = getelementptr [10000 x i32], [10000 x i32]* @prev, i32 0, i32 1
	%i31 = load i32, i32* %i1
	store i32 %i31, i32* %i30
	store i32 1, i32* %i33
	store i32 1, i32* %i5
	br label %b36
b36:
	%i41 = load i32, i32* %i5
	%i42 = load i32, i32* %i1
	%i43 = icmp slt i32 %i41, %i42
	br i1 %i43, label %b37, label %b39
b37:
	store i32 1, i32* %i35
	br label %b47
b38:
	%i44 = load i32, i32* %i5
	%i45 = add i32 %i44, 1
	store i32 %i45, i32* %i5
	br label %b36
b39:
	%i82 = load i32, i32* %i33
	ret i32 %i82
b47:
	%i52 = load i32, i32* %i35
	%i53 = load i32, i32* %i3
	%i54 = icmp slt i32 %i52, %i53
	br i1 %i54, label %b48, label %b50
b48:
	%i58 = load i32, i32* %i33
	%i59 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i58
	%i60 = load i32, i32* %i59
	store i32 %i60, i32* %i33
	br label %b49
b49:
	%i55 = load i32, i32* %i35
	%i56 = add i32 %i55, 1
	store i32 %i56, i32* %i35
	br label %b47
b50:
	%i62 = load i32, i32* %i33
	%i63 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i62
	%i64 = load i32, i32* %i63
	%i65 = getelementptr [10000 x i32], [10000 x i32]* @prev, i32 0, i32 %i64
	%i66 = load i32, i32* %i33
	%i67 = getelementptr [10000 x i32], [10000 x i32]* @prev, i32 0, i32 %i66
	%i68 = load i32, i32* %i67
	store i32 %i68, i32* %i65
	%i70 = load i32, i32* %i33
	%i71 = getelementptr [10000 x i32], [10000 x i32]* @prev, i32 0, i32 %i70
	%i72 = load i32, i32* %i71
	%i73 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i72
	%i74 = load i32, i32* %i33
	%i75 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i74
	%i76 = load i32, i32* %i75
	store i32 %i76, i32* %i73
	%i78 = load i32, i32* %i33
	%i79 = getelementptr [10000 x i32], [10000 x i32]* @next, i32 0, i32 %i78
	%i80 = load i32, i32* %i79
	store i32 %i80, i32* %i33
	br label %b38
}
define dso_local i32 @f(i32 %arg0, i32 %arg1) {
b0:
	%i17 = alloca i32
	%i9 = alloca i32
	%i3 = alloca i32
	%i1 = alloca i32
	store i32 %arg0, i32* %i1
	store i32 %arg1, i32* %i3
	%i7 = load i32, i32* %i1
	%i8 = icmp eq i32 %i7, 1
	br i1 %i8, label %b5, label %b6
b5:
	ret i32 0
	br label %b6
b6:
	%i10 = load i32, i32* %i3
	%i11 = load i32, i32* %i1
	%i12 = sdiv i32 %i10, %i11
	%i13 = mul i32 %i12, %i11
	%i14 = sub i32 %i10, %i13
	%i15 = sub i32 %i14, 1
	store i32 %i15, i32* %i9
	%i18 = load i32, i32* %i1
	%i19 = sub i32 %i18, 1
	%i20 = load i32, i32* %i3
	%i21 = call i32 @f(i32 %i19, i32 %i20)
	store i32 %i21, i32* %i17
	%i27 = load i32, i32* %i17
	%i28 = icmp sle i32 0, %i27
	br i1 %i28, label %b26, label %b25
b23:
	%i35 = load i32, i32* %i17
	%i36 = load i32, i32* %i9
	%i37 = add i32 %i35, %i36
	%i38 = add i32 %i37, 1
	ret i32 %i38
	br label %b24
b24:
	ret i32 0
b25:
	%i39 = load i32, i32* %i17
	%i40 = load i32, i32* %i1
	%i41 = load i32, i32* %i9
	%i42 = sub i32 %i40, %i41
	%i43 = sub i32 %i42, 1
	%i44 = sub i32 %i39, %i43
	ret i32 %i44
	br label %b24
b26:
	%i29 = load i32, i32* %i17
	%i30 = load i32, i32* %i1
	%i31 = sub i32 %i30, 2
	%i32 = load i32, i32* %i9
	%i33 = sub i32 %i31, %i32
	%i34 = icmp sle i32 %i29, %i33
	br i1 %i34, label %b23, label %b25
}
define dso_local i32 @main() {
b0:
	%i6 = alloca i32
	%i5 = alloca i32
	%i4 = alloca i32
	%i1 = alloca i32
	%i2 = call i32 @getint()
	store i32 %i2, i32* %i1
	store i32 0, i32* %i6
	br label %b8
b8:
	%i12 = load i32, i32* %i6
	%i13 = load i32, i32* %i1
	%i14 = icmp slt i32 %i12, %i13
	br i1 %i14, label %b9, label %b11
b9:
	%i15 = call i32 @getint()
	store i32 %i15, i32* %i4
	%i17 = call i32 @getint()
	store i32 %i17, i32* %i5
	%i19 = load i32, i32* %i4
	%i20 = load i32, i32* %i5
	%i21 = call i32 @f(i32 %i19, i32 %i20)
	%i22 = add i32 %i21, 1
	%i23 = getelementptr [11 x i8], [11 x i8]* @PRINT_STRING_0, i32 0, i32 0
	call void @putstr(i8* %i23)
	call void @putint(i32 %i22)
	%i26 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_1, i32 0, i32 0
	call void @putstr(i8* %i26)
	%i28 = load i32, i32* %i4
	%i29 = load i32, i32* %i5
	%i30 = call i32 @simulate(i32 %i28, i32 %i29)
	%i31 = getelementptr [11 x i8], [11 x i8]* @PRINT_STRING_2, i32 0, i32 0
	call void @putstr(i8* %i31)
	call void @putint(i32 %i30)
	%i34 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_1, i32 0, i32 0
	call void @putstr(i8* %i34)
	%i36 = load i32, i32* %i6
	%i37 = add i32 %i36, 2
	%i38 = sub i32 %i37, 1
	store i32 %i38, i32* %i6
	br label %b10
b10:
	br label %b8
b11:
	ret i32 0
}
