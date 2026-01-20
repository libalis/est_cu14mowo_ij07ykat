.bss
.text
.global writeInt
writeInt:
  pushq %rbp
  movq %rsp, %rbp
  subq $8, %rbp
  subq $560, %rsp
  movq 24(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jeq a$0, $-9223372036854775808, L0
  movq 0(%rbp), %rcx
  movq $-9223372036854775808, %rsi
  cmpq %rsi, %rcx
  je L0
  # jmp L1
  jmp L1
# L0:
L0:
  # %v1 = call writeChar($45)
  movq $45, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -240(%rbp)
  addq $8, %rsp
  # %v2 = call writeChar($57)
  movq $57, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -248(%rbp)
  addq $8, %rsp
  # %v3 = call writeChar($50)
  movq $50, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -256(%rbp)
  addq $8, %rsp
  # %v4 = call writeChar($50)
  movq $50, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -264(%rbp)
  addq $8, %rsp
  # %v5 = call writeChar($51)
  movq $51, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -272(%rbp)
  addq $8, %rsp
  # %v6 = call writeChar($51)
  movq $51, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -280(%rbp)
  addq $8, %rsp
  # %v7 = call writeChar($55)
  movq $55, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -288(%rbp)
  addq $8, %rsp
  # %v8 = call writeChar($50)
  movq $50, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -296(%rbp)
  addq $8, %rsp
  # %v9 = call writeChar($48)
  movq $48, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -304(%rbp)
  addq $8, %rsp
  # %v10 = call writeChar($51)
  movq $51, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -312(%rbp)
  addq $8, %rsp
  # %v11 = call writeChar($54)
  movq $54, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -320(%rbp)
  addq $8, %rsp
  # %v12 = call writeChar($56)
  movq $56, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -328(%rbp)
  addq $8, %rsp
  # %v13 = call writeChar($53)
  movq $53, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -336(%rbp)
  addq $8, %rsp
  # %v14 = call writeChar($52)
  movq $52, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -344(%rbp)
  addq $8, %rsp
  # %v15 = call writeChar($55)
  movq $55, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -352(%rbp)
  addq $8, %rsp
  # %v16 = call writeChar($55)
  movq $55, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -360(%rbp)
  addq $8, %rsp
  # %v17 = call writeChar($53)
  movq $53, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -368(%rbp)
  addq $8, %rsp
  # %v18 = call writeChar($56)
  movq $56, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -376(%rbp)
  addq $8, %rsp
  # %v19 = call writeChar($48)
  movq $48, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -384(%rbp)
  addq $8, %rsp
  # %v20 = call writeChar($56)
  movq $56, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -392(%rbp)
  addq $8, %rsp
  # ret $20
  movq $20, %rax
  addq $560, %rsp
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret
  # jmp L2
  jmp L2
# L1:
L1:
# L2:
L2:
  # nch$0 = mov $0
  movq $0, %rcx
  movq %rcx, -224(%rbp)
  # jlt a$0, $0, L3
  movq 0(%rbp), %rcx
  cmpq $0, %rcx
  jl L3
  # jmp L4
  jmp L4
# L3:
L3:
  # %v22 = call writeChar($45)
  movq $45, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -408(%rbp)
  addq $8, %rsp
  # d$0 = mov %v22
  movq -408(%rbp), %rcx
  movq %rcx, -216(%rbp)
  # nch$0 = mov $1
  movq $1, %rcx
  movq %rcx, -224(%rbp)
  # %v23 = sub $0, a$0
  movq $0, %rcx
  subq 0(%rbp), %rcx
  movq %rcx, -416(%rbp)
  # a$0 = mov %v23
  movq -416(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jmp L5
  jmp L5
# L4:
L4:
# L5:
L5:
  # i$0 = mov $0
  movq $0, %rcx
  movq %rcx, -208(%rbp)
  # jgt a$0, $0, L6
  movq 0(%rbp), %rcx
  cmpq $0, %rcx
  jg L6
  # jmp L7
  jmp L7
# L6:
L6:
  # %v25 = div a$0, $10
  movq 0(%rbp), %rax
  cqo
  movq $10, %rcx
  idivq %rcx
  movq %rax, -432(%rbp)
  # d$0 = mov %v25
  movq -432(%rbp), %rcx
  movq %rcx, -216(%rbp)
  # %v27 = mul $10, d$0
  movq -216(%rbp), %rcx
  imulq $10, %rcx
  movq %rcx, -448(%rbp)
  # %v26 = sub a$0, %v27
  movq 0(%rbp), %rcx
  subq -448(%rbp), %rcx
  movq %rcx, -440(%rbp)
  # %v28 = mul i$0, $1
  movq $1, %rcx
  imulq -208(%rbp), %rcx
  movq %rcx, -456(%rbp)
  # b$0[%v28] = store %v26
  movq -456(%rbp), %rcx
  imulq $8, %rcx
  leaq -8(%rbp), %rdx
  subq %rcx, %rdx
  movq -440(%rbp), %rcx
  movq %rcx, (%rdx)
  # a$0 = mov d$0
  movq -216(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # %v29 = add i$0, $1
  movq $1, %rcx
  addq -208(%rbp), %rcx
  movq %rcx, -464(%rbp)
  # i$0 = mov %v29
  movq -464(%rbp), %rcx
  movq %rcx, -208(%rbp)
  # jgt a$0, $0, L6
  movq 0(%rbp), %rcx
  cmpq $0, %rcx
  jg L6
  # jmp L7
  jmp L7
# L7:
L7:
  # %v31 = add nch$0, i$0
  movq -208(%rbp), %rcx
  addq -224(%rbp), %rcx
  movq %rcx, -480(%rbp)
  # nch$0 = mov %v31
  movq -480(%rbp), %rcx
  movq %rcx, -224(%rbp)
  # jeq i$0, $0, L8
  movq -208(%rbp), %rcx
  cmpq $0, %rcx
  je L8
  # jmp L9
  jmp L9
# L8:
L8:
  # %v33 = call writeChar($48)
  movq $48, %rcx
  pushq %rcx
  call writeChar
  movq %rax, -496(%rbp)
  addq $8, %rsp
  # d$0 = mov %v33
  movq -496(%rbp), %rcx
  movq %rcx, -216(%rbp)
  # ret nch$0
  movq -224(%rbp), %rax
  addq $560, %rsp
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret
  # jmp L10
  jmp L10
# L9:
L9:
# L10:
L10:
  # jgt i$0, $0, L11
  movq -208(%rbp), %rcx
  cmpq $0, %rcx
  jg L11
  # jmp L12
  jmp L12
# L11:
L11:
  # %v35 = sub i$0, $1
  movq -208(%rbp), %rcx
  subq $1, %rcx
  movq %rcx, -512(%rbp)
  # i$0 = mov %v35
  movq -512(%rbp), %rcx
  movq %rcx, -208(%rbp)
  # %v38 = mul i$0, $1
  movq $1, %rcx
  imulq -208(%rbp), %rcx
  movq %rcx, -536(%rbp)
  # %v39 = load b$0[%v38]
  movq -536(%rbp), %rcx
  imulq $8, %rcx
  leaq -8(%rbp), %rdx
  subq %rcx, %rdx
  movq (%rdx), %rdx
  movq %rdx, -544(%rbp)
  # %v37 = add $48, %v39
  movq -544(%rbp), %rcx
  addq $48, %rcx
  movq %rcx, -528(%rbp)
  # %v36 = call writeChar(%v37)
  movq -528(%rbp), %rcx
  pushq %rcx
  call writeChar
  movq %rax, -520(%rbp)
  addq $8, %rsp
  # d$0 = mov %v36
  movq -520(%rbp), %rcx
  movq %rcx, -216(%rbp)
  # jgt i$0, $0, L11
  movq -208(%rbp), %rcx
  cmpq $0, %rcx
  jg L11
  # jmp L12
  jmp L12
# L12:
L12:
  # ret nch$0
  movq -224(%rbp), %rax
  addq $560, %rsp
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret
