# Lists calls from the built jar's common (non-client) classes to @SideOnly(CLIENT) Minecraft methods and classes.
# Usage, from the repository root after a build: python3 tools/porting/sideonly_scan.py build/libs/relics-<commit>-dev.jar
import re, os, subprocess, sys, zipfile
src='build/rfg/minecraft-src/java'
client_methods={}  # class internal name -> set(method names)
client_classes=set()
pat=re.compile(r'@SideOnly\(Side\.CLIENT\)\s*((?:@\w+(?:\([^)]*\))?\s*)*)([\w<>\[\], ?.]+?)\s+(\w+)\s*\(')
for root,_,files in os.walk(src):
    for f in files:
        if not f.endswith('.java'): continue
        p=os.path.join(root,f); cls=os.path.relpath(p,src)[:-5]
        s=open(p,encoding='utf-8',errors='ignore').read()
        # class-level
        m=re.search(r'@SideOnly\(Side\.CLIENT\)\s*(?:public\s+|final\s+|abstract\s+)*(?:class|interface|enum)\s+'+re.escape(f[:-5])+r'\b',s)
        if m: client_classes.add(cls); continue
        for m in pat.finditer(s):
            if m.group(3) in ('class','interface','enum'): continue
            client_methods.setdefault(cls,set()).add(m.group(3))
jar=sys.argv[1]
z=zipfile.ZipFile(jar)
tmp='build/sideonly-scan'
import shutil; shutil.rmtree(tmp,ignore_errors=True)
names=[n for n in z.namelist() if n.endswith('.class') and n.startswith('it/hurts') and '/client/' not in n and '/mixin/client/' not in n]
z.extractall(tmp,names)
hits=set()
for n in names:
    out=subprocess.run(['javap','-c','-p',os.path.join(tmp,n)],capture_output=True,text=True).stdout
    for line in out.splitlines():
        m=re.search(r'// (?:Method|InterfaceMethod|Field) ([\w/$]+)\.(\w+):',line)
        if not m: continue
        c,meth=m.group(1),m.group(2)
        base=c.split('$')[0]
        if base in client_classes or meth in client_methods.get(c,()):
            hits.add((n,c,meth))
for h in sorted(hits): print(*h)
