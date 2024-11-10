@PRINT_STRING_0 = dso_local constant [2 x i8]  c"x\00"
@PRINT_STRING_1 = dso_local constant [2 x i8]  c"=\00"
@PRINT_STRING_2 = dso_local constant [2 x i8]  c" \00"
@PRINT_STRING_3 = dso_local constant [9 x i8]  c"[break]\0a\00"

declare i32 @getint()
declare i32 @getchar()
declare void @putint(i32)
declare void @putch(i32)
declare void @putstr(i8*)
define dso_local i32 @main() {
b0:
	%i16 = alloca i32
	%i4 = alloca i32
	%i1 = alloca i32
	%i2 = call i32 @getint()
	store i32 %i2, i32* %i1
	store i32 1, i32* %i4
	br label %b5
b5:
	%i10 = load i32, i32* %i4
	%i11 = load i32, i32* %i1
	%i12 = icmp sle i32 %i10, %i11
	br i1 %i12, label %b6, label %b8
b6:
	store i32 1, i32* %i16
	br label %b17
b7:
	%i13 = load i32, i32* %i4
	%i14 = add i32 %i13, 1
	store i32 %i14, i32* %i4
	br label %b5
b8:
	ret i32 0
b17:
	%i22 = load i32, i32* %i16
	%i23 = load i32, i32* %i4
	%i24 = icmp sle i32 %i22, %i23
	br i1 %i24, label %b18, label %b20
b18:
	%i28 = load i32, i32* %i16
	%i29 = load i32, i32* %i4
	%i30 = load i32, i32* %i4
	%i31 = load i32, i32* %i16
	%i32 = mul i32 %i30, %i31
	call void @putint(i32 %i28)
	%i34 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_0, i32 0, i32 0
	call void @putstr(i8* %i34)
	call void @putint(i32 %i29)
	%i37 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_1, i32 0, i32 0
	call void @putstr(i8* %i37)
	call void @putint(i32 %i32)
	%i40 = getelementptr [2 x i8], [2 x i8]* @PRINT_STRING_2, i32 0, i32 0
	call void @putstr(i8* %i40)
	br label %b19
b19:
	%i25 = load i32, i32* %i16
	%i26 = add i32 %i25, 1
	store i32 %i26, i32* %i16
	br label %b17
b20:
	%i42 = getelementptr [9 x i8], [9 x i8]* @PRINT_STRING_3, i32 0, i32 0
	call void @putstr(i8* %i42)
	br label %b7
}
