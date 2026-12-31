"""Build a small on-device map from the JMA weather district shapefile. No third party modules."""
import json, math, struct, zipfile
from pathlib import Path
root = Path(__file__).resolve().parents[1]
data = root / 'build/samples'
assets = root / 'assets'
def read(name):
    return json.loads((data / ('common_const_' + name + '.json')).read_text())
a, xy = read('area'), read('xy')['class20s']
regions = a['class20s']
with (assets/'cities.tsv').open('w') as out:
    for code, obj in sorted(regions.items()):
        area = a['class15s'][obj['parent']]['parent']
        office = a['class10s'][area]['parent']
        print(code, obj['name'], area, a['class10s'][area]['name'], office,
              a['offices'][office]['name'], *xy[code], sep='\t', file=out)

def simplify(p, tol):
    # Iterative Douglas-Peucker in 0.0001 degree units.
    keep = {0, len(p)-1}
    todo = [(0,len(p)-1)]
    while todo:
        lo,hi = todo.pop()
        x,y = p[lo]
        dx,dy = p[hi][0]-x,p[hi][1]-y
        length = dx*dx+dy*dy
        best = tol*tol
        j = -1
        for i in range(lo+1,hi):
            u,v = p[i][0]-x,p[i][1]-y
            dot = u*dx+v*dy
            if dot <= 0: dist = u*u+v*v
            elif dot >= length: dist = (u-dx)**2+(v-dy)**2
            else: dist = (u*dy-v*dx)**2/length
            if dist > best: best,j = dist,i
        if j != -1:
            keep.add(j)
            todo.extend([(lo,j),(j,hi)])
    return [p[i] for i in sorted(keep)]

z = zipfile.ZipFile(data/'towns.zip')
def entry(suffix): return next(s for s in z.namelist() if s.endswith(suffix))
db = z.read(entry('.dbf'))
records,offset,stride = struct.unpack_from('<IHH',db,4)
used = set()
count = 0
with z.open(entry('.shp')) as shp, (assets/'districts.bin').open('wb') as out:
    shp.read(100)
    for r in range(records):
        start = offset + r * stride + 1
        code = db[start:start+7].decode()
        idx,size = struct.unpack('>ii',shp.read(8))
        rec = shp.read(size*2)
        if code not in regions: continue
        assert idx == r+1 and struct.unpack_from('<i',rec)[0]==5
        n,points = struct.unpack_from('<ii',rec,36)
        offsets = list(struct.unpack_from('<%di'%n,rec,44))+[points]
        for lo,hi in zip(offsets,offsets[1:]):
            ring = []
            for x,y in struct.iter_unpack('<dd',rec[44+4*n+lo*16:44+4*n+hi*16]):
                x,y = round(x*10000),round(y*10000)
                if not ring or abs(x-ring[-1][0])+abs(y-ring[-1][1]) >= 3:
                    ring.append((x,y))
            if len(ring)<3: continue
            if ring[0]!=ring[-1]: ring.append(ring[0])
            p = simplify(ring, 4)[:-1]
            if len(p)<3: continue
            xx,yy = zip(*p)
            x,y = min(xx),min(yy)
            assert max(xx)-x<65536 and max(yy)-y<65536
            out.write(struct.pack('>6i', int(code), x,y,max(xx),max(yy),len(p)))
            for u,v in p: out.write(struct.pack('>HH',u-x,v-y))
            used.add(code)
            count += len(p)
    out.write(struct.pack('>i',0))
print(len(used),'districts,',count,'points')
assert used == set(regions), set(regions)-used
