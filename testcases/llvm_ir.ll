@a = dso_local global [10 x i32] [i32 0, i32 1, i32 2, i32 3, i32 4, i32 5, i32 6, i32 7, i32 8, i32 9]
@PRINT_STRING_0 = dso_local constant [3 x i8]  c", \00"
@PRINT_STRING_1 = dso_local constant [2 x i8]  c"\0a\00"

declare i32 @getint()
declare i32 @getchar()
declare void @putint(i32)
declare void @putch(i32)
declare void @putstr(i8*)
define dso_local i32 @fib(i32 %arg0) {
b0:
	%i6 = icmp eq i32 %arg0, 1
	br i1 %i6, label %b3, label %b4
b3:
	ret i32 1
b4:
	%i10 = icmp eq i32 %arg0, 2
	br i1 %i10, label %b7, label %b8
b7:
	ret i32 2
b8:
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
	%i16 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 1
	%i17 = load i32, i32* %i16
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
	%i54 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 0
	%i55 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 0
	%i56 = load i32, i32* %i55
	%i59 = mul i32 %i22, %i22
	%i60 = add i32 %i56, %i59
	store i32 %i60, i32* %i54
	%i62 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 1
	%i63 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 1
	%i64 = load i32, i32* %i63
	%i67 = mul i32 %i22, %i22
	%i68 = add i32 %i64, %i67
	store i32 %i68, i32* %i62
	%i70 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 2
	%i71 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 2
	%i72 = load i32, i32* %i71
	%i75 = mul i32 %i22, %i22
	%i76 = add i32 %i72, %i75
	store i32 %i76, i32* %i70
	%i78 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 3
	%i79 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 3
	%i80 = load i32, i32* %i79
	%i83 = mul i32 %i22, %i22
	%i84 = add i32 %i80, %i83
	store i32 %i84, i32* %i78
	%i86 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 4
	%i87 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 4
	%i88 = load i32, i32* %i87
	%i91 = mul i32 %i22, %i22
	%i92 = add i32 %i88, %i91
	store i32 %i92, i32* %i86
	%i94 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 5
	%i95 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 5
	%i96 = load i32, i32* %i95
	%i99 = mul i32 %i22, %i22
	%i100 = add i32 %i96, %i99
	store i32 %i100, i32* %i94
	%i102 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 6
	%i103 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 6
	%i104 = load i32, i32* %i103
	%i107 = mul i32 %i22, %i22
	%i108 = add i32 %i104, %i107
	store i32 %i108, i32* %i102
	%i110 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 7
	%i111 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 7
	%i112 = load i32, i32* %i111
	%i115 = mul i32 %i22, %i22
	%i116 = add i32 %i112, %i115
	store i32 %i116, i32* %i110
	%i118 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 8
	%i119 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 8
	%i120 = load i32, i32* %i119
	%i123 = mul i32 %i22, %i22
	%i124 = add i32 %i120, %i123
	store i32 %i124, i32* %i118
	%i126 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 9
	%i127 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 9
	%i128 = load i32, i32* %i127
	%i131 = mul i32 %i22, %i22
	%i132 = add i32 %i128, %i131
	store i32 %i132, i32* %i126
	br label %b135
b135:
	%p169 = phi i32 [ 0, %b0 ],  [ %i148, %b137 ]
	%i140 = icmp slt i32 %p169, 10
	br i1 %i140, label %b136, label %b138
b136:
	%i142 = getelementptr [10 x i32], [10 x i32]* @a, i32 0, i32 %p169
	%i143 = load i32, i32* %i142
	call void @putint(i32 %i143)
	%i145 = getelementptr [3 x i8], [3 x i8]* @PRINT_STRING_0, i32 0, i32 0
	call void @putstr(i8* %i145)
	%i148 = add i32 %p169, 1
	br label %b137
b137:
	br label %b135
b138:
	%i153 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_1, i32 0, i32 0
	call void @putstr(i8* %i153)
	call void @putint(i32 %p169)
	%i156 = getelementptr [3 x i8], [3 x i8]* @PRINT_STRING_0, i32 0, i32 0
	call void @putstr(i8* %i156)
	call void @putint(i32 %i49)
	%i159 = getelementptr [3 x i8], [3 x i8]* @PRINT_STRING_0, i32 0, i32 0
	call void @putstr(i8* %i159)
	call void @putint(i32 %i52)
	%i162 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_1, i32 0, i32 0
	call void @putstr(i8* %i162)
	ret i32 0
}
