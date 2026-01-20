.bss
.text
.global readInt
readInt:
  pushq %rbp
  movq %rsp, %rbp
  subq $8, %rbp
  subq $224, %rsp
  # %v0 = call readChar()
  call readChar
  movq %rax, -24(%rbp)
  addq $0, %rsp
  # char$0 = mov %v0
  movq -24(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jlt char$0, $48, L2
  movq 0(%rbp), %rcx
  cmpq $48, %rcx
  jl L2
  # jmp L3
  jmp L3
# L3:
L3:
  # jgt char$0, $57, L2
  movq 0(%rbp), %rcx
  cmpq $57, %rcx
  jg L2
  # jmp L1
  jmp L1
# L2:
L2:
  # jne char$0, $45, L0
  movq 0(%rbp), %rcx
  cmpq $45, %rcx
  jne L0
  # jmp L1
  jmp L1
# L0:
L0:
  # %v6 = call readChar()
  call readChar
  movq %rax, -72(%rbp)
  addq $0, %rsp
  # char$0 = mov %v6
  movq -72(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jlt char$0, $48, L4
  movq 0(%rbp), %rcx
  cmpq $48, %rcx
  jl L4
  # jmp L5
  jmp L5
# L5:
L5:
  # jgt char$0, $57, L4
  movq 0(%rbp), %rcx
  cmpq $57, %rcx
  jg L4
  # jmp L1
  jmp L1
# L4:
L4:
  # jne char$0, $45, L0
  movq 0(%rbp), %rcx
  cmpq $45, %rcx
  jne L0
  # jmp L1
  jmp L1
# L1:
L1:
  # negative$0 = mov $1
  movq $1, %rcx
  movq %rcx, -8(%rbp)
  # result$0 = mov $0
  movq $0, %rcx
  movq %rcx, -16(%rbp)
  # jeq char$0, $45, L6
  movq 0(%rbp), %rcx
  cmpq $45, %rcx
  je L6
  # jmp L7
  jmp L7
# L6:
L6:
  # negative$0 = mov $-1
  movq $-1, %rcx
  movq %rcx, -8(%rbp)
  # %v13 = call readChar()
  call readChar
  movq %rax, -128(%rbp)
  addq $0, %rsp
  # char$0 = mov %v13
  movq -128(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jmp L8
  jmp L8
# L7:
L7:
# L8:
L8:
  # jge char$0, $48, L11
  movq 0(%rbp), %rcx
  cmpq $48, %rcx
  jge L11
  # jmp L10
  jmp L10
# L11:
L11:
  # jle char$0, $57, L9
  movq 0(%rbp), %rcx
  cmpq $57, %rcx
  jle L9
  # jmp L10
  jmp L10
# L9:
L9:
  # %v18 = mul result$0, $10
  movq $10, %rcx
  imulq -16(%rbp), %rcx
  movq %rcx, -168(%rbp)
  # %v19 = sub char$0, $48
  movq 0(%rbp), %rcx
  subq $48, %rcx
  movq %rcx, -176(%rbp)
  # %v17 = add %v18, %v19
  movq -176(%rbp), %rcx
  addq -168(%rbp), %rcx
  movq %rcx, -160(%rbp)
  # result$0 = mov %v17
  movq -160(%rbp), %rcx
  movq %rcx, -16(%rbp)
  # %v20 = call readChar()
  call readChar
  movq %rax, -184(%rbp)
  addq $0, %rsp
  # char$0 = mov %v20
  movq -184(%rbp), %rcx
  movq %rcx, 0(%rbp)
  # jge char$0, $48, L12
  movq 0(%rbp), %rcx
  cmpq $48, %rcx
  jge L12
  # jmp L10
  jmp L10
# L12:
L12:
  # jle char$0, $57, L9
  movq 0(%rbp), %rcx
  cmpq $57, %rcx
  jle L9
  # jmp L10
  jmp L10
# L10:
L10:
  # %v24 = mul negative$0, result$0
  movq -16(%rbp), %rcx
  imulq -8(%rbp), %rcx
  movq %rcx, -216(%rbp)
  # ret %v24
  movq -216(%rbp), %rax
  addq $224, %rsp
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret
