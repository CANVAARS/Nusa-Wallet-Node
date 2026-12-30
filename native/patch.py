import sys,struct
BAD={99,293,435,436,439}  # set_robust_list, rseq, clone3, close_range, faccessat2
f=sys.argv[1]; d=bytearray(open(f,'rb').read()); n={}
w=lambda o:struct.unpack_from('<I',d,o)[0]
for o in range(0,len(d)-3,4):
    if w(o)!=0xD4000001: continue
    for b in range(o-4,max(o-48,-1),-4):
        i=w(b)
        if i&0x7FE0001F==0x52800008:
            nr=(i>>5)&0xFFFF
            if nr in BAD: struct.pack_into('<I',d,o,0x928004A0); n[nr]=n.get(nr,0)+1
            break
open(f,'wb').write(d); print(f.split('/')[-1],n)
