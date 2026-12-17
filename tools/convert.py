import rw, numpy as np, os, json, struct, sys
from PIL import Image
ROOT='/home/claude/l/skins/Skins'
SKINS=[  # (folder, skin id from open.mp/MTA skin list, gender, label)
 ('bmydrug',28,'male','Male Skin 1'),('DNB1',121,'male','Male Skin 2'),('DWMYLC2',202,'male','Male Skin 3'),
 ('BFYRI',12,'female','Female Skin 1'),('BFYST',13,'female','Female Skin 2'),('DWFYLC2',201,'female','Female Skin 3')]
def find(d):
    for n in os.listdir(ROOT):
        if n.lower()==d.lower(): return n
OUT=sys.argv[1]
os.makedirs(OUT,exist_ok=True)
man=[]
for folder,sid,gender,label in SKINS:
    d=find(folder); g=rw.parse_dff(open(f'{ROOT}/{d}/{d}.dff','rb').read()); tx=rw.parse_txd(open(f'{ROOT}/{d}/{d}.txd','rb').read())
    slug=d.lower(); od=f'{OUT}/{slug}'; os.makedirs(od,exist_ok=True)
    allv=np.concatenate([x['verts'] for x in g])
    R=lambda a: np.stack([-a[:,2],a[:,1],a[:,0]],1)
    allr=R(allv); mn=allr.min(0); mx=allr.max(0)
    off=np.array([(mn[0]+mx[0])/2,(mn[1]+mx[1])/2,mn[2]])
    texnames=[]; subs=[]
    for x in g:
        v=R(x['verts'])-off
        n=R(x['norms']) if x['norms'] is not None else None
        uv=x['uv'] if x['uv'] is not None else np.zeros((len(v),2),np.float32)
        for mi,tri in rw.mesh_triangles(x).items():
            m=x['mats'][mi] if mi<len(x['mats']) else {'tex':None,'color':(255,255,255,255)}
            used,inv=np.unique(tri.reshape(-1),return_inverse=True)
            idx=inv.reshape(-1,3)
            pv=v[used]; puv=uv[used]
            if n is None:
                nn=np.zeros_like(pv); a,b,c=pv[idx[:,0]],pv[idx[:,1]],pv[idx[:,2]]; fn=np.cross(b-a,c-a)
                for k in range(3): np.add.at(nn,idx[:,k],fn)
            else: nn=n[used]
            nl=np.linalg.norm(nn,axis=1,keepdims=True); nn=nn/np.maximum(nl,1e-8)
            t=(m['tex'] or '').lower(); ti=-1
            if t in tx:
                if t not in texnames: texnames.append(t)
                ti=texnames.index(t)
            subs.append((ti,m['color'],pv.astype('<f4'),nn.astype('<f4'),puv.astype('<f4'),idx.astype('<u2')))
    for i,t in enumerate(texnames):
        im=Image.fromarray(tx[t],'RGBA')
        s=max(im.size)
        if s>512: im=im.resize((max(1,im.size[0]*512//s),max(1,im.size[1]*512//s)),Image.LANCZOS)
        im.save(f'{od}/tex{i}.png',optimize=True)
    with open(f'{od}/model.spm','wb') as f:
        f.write(b'SPM1'); f.write(struct.pack('<I',len(subs)))
        for ti,col,pv,nn,uv,idx in subs:
            f.write(struct.pack('<i4BII',ti,*col,len(pv),idx.size))
            f.write(pv.tobytes()); f.write(nn.tobytes()); f.write(uv.tobytes()); f.write(idx.tobytes())
    h=float((mx-mn)[2])
    man.append({'id':sid,'model':slug,'gender':gender,'label':label,'height':round(h,3),'textures':len(texnames),'source_dff':f'{d}.dff','source_txd':f'{d}.txd'})
    print(slug,sid,gender,len(subs),'submeshes',sum(len(s[2]) for s in subs),'verts',sum(s[5].size//3 for s in subs),'tris',len(texnames),'tex')
json.dump({'version':1,'skins':man},open(f'{OUT}/skins.json','w'),indent=1)
