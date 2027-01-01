"""Compila marcha.c y lo deja en base64 (lo que lleva Marcha.java). Solo necesita clang."""
import struct,subprocess,base64,hashlib,os,tempfile
d=os.path.dirname(os.path.abspath(__file__)); o=tempfile.mktemp('.o')
subprocess.check_call(['clang','-target','armv7-none-eabi','-marm','-march=armv7-a','-mfloat-abi=soft','-Os','-ffreestanding','-fno-builtin','-ffunction-sections','-fomit-frame-pointer','-fno-stack-protector','-fno-unwind-tables','-c',d+'/marcha.c','-o',o])
b=open(o,'rb').read(); so,=struct.unpack_from('<I',b,32); n,ns=struct.unpack_from('<HH',b,48)
S=[struct.unpack_from('<10I',b,so+40*i) for i in range(n)]; nom=lambda s:b[S[ns][4]+s[0]:].split(b'\0')[0].decode()
cod=[s for s in S if nom(s)=='.text.main']; assert len(cod)==1
assert not [nom(s) for s in S if s[1]==9 and s[5] and nom(s)=='.rel.text.main'],'hay que enlazar'
assert not [nom(s) for s in S if s[2]&2 and s[5] and nom(s)!='.text.main' and 'ARM' not in nom(s)],'datos sueltos'
c=struct.pack('<I',0xe1a0000d)+b[cod[0][4]:cod[0][4]+cod[0][5]]   # mov r0,sp
L=84+len(c)
e=b'\x7fELF\1\1\1'+bytes(9)+struct.pack('<HHIIIIIHHHHHH',2,40,1,0x10054,52,0,0x5000200,52,32,1,40,0,0)+struct.pack('<8I',1,0,0x10000,0x10000,L,L,5,0x1000)+c
open(d+'/marcha','wb').write(e); print(len(e),hashlib.sha256(e).hexdigest()[:16]); print(base64.b64encode(e).decode())
