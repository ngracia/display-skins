/* Lee del programa de la pantalla lo que el coche le manda: velocidad, marcha y bateria. Solo lee. Para ARM, sin bibliotecas.
   marcha /proc/N/mem BASE: seis lineas "velocidad marcha bateria", una cada 200 ms. Se compila con nativo/marcha.py. */
typedef unsigned u;
#define DATOS 0x1d11f0
static inline __attribute__((always_inline)) int sv(int n,int a,int b,int c,int d,int e,int f){register int r7 asm("r7")=n,r0 asm("r0")=a,r1 asm("r1")=b,r2 asm("r2")=c,r3 asm("r3")=d,r4 asm("r4")=e,r5 asm("r5")=f;asm volatile("svc 0":"+r"(r0):"r"(r7),"r"(r1),"r"(r2),"r"(r3),"r"(r4),"r"(r5):"memory");return r0;}
static inline __attribute__((always_inline)) char*num(char*p,u v){volatile int c=100,q;while(c){q=0;while(v>=(u)c){v-=c;q++;}*p++='0'+q;c=c==100?10:c==10?1:0;}return p;}
__attribute__((section(".text.main"),noreturn)) void m(int*sp){
 char*a=((char**)(sp+1))[1],*q=((char**)(sp+1))[2];u b=0,i;int f,w[2];volatile unsigned char r[112];char t[12],*p;
 if(*sp!=3)sv(1,2,0,0,0,0,0);
 for(;*q;q++)b=b<<4|(u)(*q>'9'?(*q|32)-87:*q-48);
 f=sv(5,(int)a,0,0,0,0,0);
 for(i=0;i<6;i++){
  if(sv(180,f,(int)r,112,0,b+DATOS,0)!=112)sv(1,1,0,0,0,0,0);
  p=num(t,r[4]);*p++=' ';p=num(p,r[0x1c]);*p++=' ';p=num(p,r[0x41]);*p++='\n';sv(4,1,(int)t,12,0,0,0);
  w[0]=0;w[1]=200000000;sv(162,(int)w,0,0,0,0,0);}
 for(;;)sv(1,0,0,0,0,0,0);
}
