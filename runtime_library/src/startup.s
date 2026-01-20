.extern main
.text
.global _start
_start:
  movq %rsp, %rbp
  call main
  pushq %rax
  call exit
