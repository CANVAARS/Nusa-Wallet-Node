#include <signal.h>
#include <string.h>
#include <stdio.h>
#include <unistd.h>
#include <ucontext.h>
static void h(int s, siginfo_t *i, void *c){ char b[48]; int n=snprintf(b,sizeof b,"syscall diblokir: %d\n",i->si_syscall); if(write(2,b,n)<0){} ((ucontext_t*)c)->uc_mcontext.regs[0]=(unsigned long long)-38; }
__attribute__((constructor(101))) static void init(void){ struct sigaction a; memset(&a,0,sizeof a); a.sa_sigaction=h; a.sa_flags=SA_SIGINFO; sigaction(SIGSYS,&a,0); }
/* Android memblokir syscall accept; pakai accept4 */
#include <sys/socket.h>
#include <sys/syscall.h>
int accept(int fd, struct sockaddr *a, socklen_t *l){ return (int)syscall(SYS_accept4, fd, a, l, 0); }
