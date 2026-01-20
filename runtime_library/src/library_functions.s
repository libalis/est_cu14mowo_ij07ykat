.bss
.lcomm buf, 8

.text
.global readChar
readChar:
  movq $0, buf
  movq $0, %rdi
  leaq buf, %rsi
  movq $1, %rdx
  movq $0, %rax
  syscall
  cmpq $-1, %rax
  je .Lnotsuccess
  cmpq $0, %rax
  jne .Lsuccess
  movq $-1, %rax
.Lnotsuccess:
  ret
.Lsuccess:
  movq buf, %rax
  ret

.global writeChar
writeChar:
  pushq %rbp
  movq %rsp, %rbp
  subq $8, %rbp
  # parameters
  # rip
  # rbp
  # variables
  movq 24(%rbp), %rcx
  movq %rcx, buf
  movq $1, %rdi
  leaq buf, %rsi
  movq $1, %rdx
  movq $1, %rax
  syscall
  cmpq $-1, %rax
  je .Lerror
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret
.Lerror:
  movq $0, %rax
  movq %rbp, %rsp
  addq $8, %rsp
  popq %rbp
  ret

.global exit
exit:
  movq %rsp, %rbp
  movq 8(%rbp), %rcx
  movq %rcx, %rdi
  movq $60, %rax
  syscall
