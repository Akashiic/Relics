# Lists calls from the built jar's common (non-client) classes to @SideOnly(CLIENT) Minecraft methods and classes.
# A call is resolved up the class hierarchy (the jar's own classes and Minecraft's) to the class that declares the
# method, so a client-only method reached through a subclass (our entity calling Entity#setRotationYawHead) is found.
# Usage, from the repository root after a build: python3 tools/porting/sideonly_scan.py build/libs/relics-<commit>-dev.jar
import os, re, shutil, subprocess, sys, zipfile

src = 'build/rfg/minecraft-src/java'
client_methods = {}  # class internal name -> method names marked client-only
declared = {}  # class internal name -> every method name it declares
super_of = {}  # class internal name -> superclass internal name
client_classes = set()

client_pat = re.compile(r'@SideOnly\(Side\.CLIENT\)\s*((?:@\w+(?:\([^)]*\))?\s*)*)([\w<>\[\], ?.]+?)\s+(\w+)\s*\(')
method_pat = re.compile(r'^\s*(?:(?:public|protected|private|static|final|synchronized|abstract|native)\s+)*[\w<>\[\], ?.]+\s+(\w+)\s*\([^;]*?\)\s*(?:throws [\w., ]+)?\s*\{', re.M)

simple_names = {}
sources = {}
for root, _, files in os.walk(src):
    for f in files:
        if not f.endswith('.java'):
            continue
        p = os.path.join(root, f)
        cls = os.path.relpath(p, src)[:-5]
        sources[cls] = open(p, encoding='utf-8', errors='ignore').read()
        simple_names.setdefault(f[:-5], []).append(cls)

for cls, s in sources.items():
    name = cls.rsplit('/', 1)[-1]
    if re.search(r'@SideOnly\(Side\.CLIENT\)\s*(?:public\s+|final\s+|abstract\s+)*(?:class|interface|enum)\s+' + re.escape(name) + r'\b', s):
        client_classes.add(cls)
        continue
    for m in client_pat.finditer(s):
        if m.group(3) not in ('class', 'interface', 'enum'):
            client_methods.setdefault(cls, set()).add(m.group(3))
    declared[cls] = set(m.group(1) for m in method_pat.finditer(s))
    m = re.search(r'\bclass\s+' + re.escape(name) + r'\b[^{]*?\bextends\s+([\w.]+)', s)
    if m:
        sup = m.group(1)
        imp = re.search(r'^import\s+([\w.]+\.' + re.escape(sup.split('.')[-1]) + r');', s, re.M)
        if imp:
            super_of[cls] = imp.group(1).replace('.', '/')
        else:
            same = cls.rsplit('/', 1)[0] + '/' + sup
            super_of[cls] = same if same in sources else (simple_names.get(sup, [None])[0])

jar = sys.argv[1]
z = zipfile.ZipFile(jar)
tmp = 'build/sideonly-scan'
shutil.rmtree(tmp, ignore_errors=True)
all_classes = [n for n in z.namelist() if n.endswith('.class') and n.startswith('it/hurts')]
z.extractall(tmp, all_classes)
names = [n for n in all_classes if '/client/' not in n and '/mixin/client/' not in n]

jar_super = {}
jar_declared = {}
for n in all_classes:
    out = subprocess.run(['javap', '-p', os.path.join(tmp, n)], capture_output=True, text=True).stdout
    cls = n[:-6]
    m = re.search(r'\bclass\s+[\w.$]+\s+extends\s+([\w.$]+)', out)
    if m:
        jar_super[cls] = m.group(1).replace('.', '/')
    jar_declared[cls] = set(re.findall(r'\s(\w+)\(', out))


def is_client(owner, meth):
    seen = set()
    c = owner
    while c and c not in seen:
        seen.add(c)
        base = c.split('$')[0]
        if base in client_classes:
            return True
        if c in jar_declared:
            if meth in jar_declared[c]:
                return False
            c = jar_super.get(c)
            continue
        if meth in client_methods.get(c, ()):
            return True
        if meth in declared.get(c, ()):
            return False
        c = super_of.get(c)
    return False


def client_only(block):
    return 'cpw.mods.fml.relauncher.SideOnly' in block and '.CLIENT' in block


# Our own client-only code is stripped on a server: methods and classes marked @SideOnly(CLIENT), and the
# ClientEvents-style classes that are only registered on the client.
method_head = re.compile(r'^  [^ ].*\);$')
hits = set()
for n in names:
    if re.search(r'Client', n.rsplit('/', 1)[-1]):
        continue
    out = subprocess.run(['javap', '-c', '-p', '-v', os.path.join(tmp, n)], capture_output=True, text=True).stdout
    if client_only(out.split('SourceFile:')[-1]):
        continue
    blocks = re.split(r'\n(?=  [^ ].*\);\n)', out)
    for block in blocks:
        if client_only(block):
            continue
        for line in block.splitlines():
            m = re.search(r'// (?:Method|InterfaceMethod) ([\w/$]+)\.(\w+):', line)
            if m:
                if is_client(m.group(1), m.group(2)):
                    hits.add((n, m.group(1), m.group(2)))
                continue
            m = re.search(r'// Field ([\w/$]+)\.(\w+):', line)
            if m and m.group(1).split('$')[0] in client_classes:
                hits.add((n, m.group(1), m.group(2)))
for h in sorted(hits):
    print(*h)
