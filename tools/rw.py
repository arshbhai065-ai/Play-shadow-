import struct, numpy as np
from PIL import Image

def chunks(b, off, end):
    while off + 12 <= end:
        t, s, v = struct.unpack_from('<III', b, off)
        yield t, off + 12, s, v
        off += 12 + s

def parse_dff(b):
    geoms = []
    for t, o, s, v in chunks(b, 0, len(b)):
        if t != 0x10: continue
        for t2, o2, s2, v2 in chunks(b, o, o + s):
            if t2 != 0x1A: continue
            for t3, o3, s3, v3 in chunks(b, o2, o2 + s2):
                if t3 == 0x0F:
                    g = parse_geom(b, o3, s3, v3)
                    if g: geoms.append(g)
    return geoms

def read_string(b, o, s):
    return b[o:o + s].split(b'\0')[0].decode('latin1')

def parse_geom(b, o, size, ver):
    end = o + size
    g = {'mats': [], 'tris': None, 'strips': []}
    parts = list(chunks(b, o, end))
    st = parts[0]
    assert st[0] == 1
    p = st[1]
    flags, ntri, nvert, nmorph = struct.unpack_from('<IIII', b, p); p += 16
    if ver < 0x34000: p += 12
    if flags & 8:  # prelit
        p += 4 * nvert
    uv = None
    nuv = (flags >> 16) & 0xFF
    if flags & 4: nuv = max(nuv, 1)
    if flags & 0x80: nuv = max(nuv, 1)
    if nuv:
        uv = np.frombuffer(b, '<f4', nvert * 2, p).reshape(nvert, 2).copy(); p += 8 * nvert * nuv
    tris = np.frombuffer(b, '<u2', ntri * 4, p).reshape(ntri, 4).copy(); p += 8 * ntri
    p += 16
    hasv, hasn = struct.unpack_from('<II', b, p); p += 8
    verts = np.frombuffer(b, '<f4', nvert * 3, p).reshape(nvert, 3).copy() if hasv else None
    p += 12 * nvert * (1 if hasv else 0)
    norms = np.frombuffer(b, '<f4', nvert * 3, p).reshape(nvert, 3).copy() if hasn else None
    g.update(verts=verts, norms=norms, uv=uv)
    g['tris'] = tris  # (v2, v1, matid, v3)
    for t, po, ps, pv in parts[1:]:
        if t == 0x08:  # material list
            for t2, o2, s2, v2 in chunks(b, po, po + ps):
                if t2 == 0x07: g['mats'].append(parse_mat(b, o2, s2))
        elif t == 0x03:
            for t2, o2, s2, v2 in chunks(b, po, po + ps):
                if t2 == 0x50E:
                    g['strips'] = parse_binmesh(b, o2)
    return g

def parse_mat(b, o, size):
    m = {'tex': None, 'color': (255, 255, 255, 255)}
    for t, po, ps, pv in chunks(b, o, o + size):
        if t == 1:
            fl, col, un, textured = struct.unpack_from('<IIII', b, po)
            m['color'] = tuple(struct.pack('<I', col)); m['textured'] = textured
        elif t == 6:
            for t2, o2, s2, v2 in chunks(b, po, po + ps):
                if t2 == 2 and m['tex'] is None:
                    m['tex'] = read_string(b, o2, s2)
    return m

def parse_binmesh(b, o):
    flags, nsplit, total = struct.unpack_from('<III', b, o); p = o + 12
    out = []
    for _ in range(nsplit):
        n, mat = struct.unpack_from('<II', b, p); p += 8
        idx = np.frombuffer(b, '<u4', n, p).copy(); p += 4 * n
        out.append((flags, mat, idx))
    return out

def mesh_triangles(g):
    """Returns (verts, norms, uv, list of (matIdx, tri array Nx3))"""
    res = {}
    if g['strips']:
        for flags, mat, idx in g['strips']:
            tri = []
            if flags == 1:
                for i in range(len(idx) - 2):
                    a, bb, c = idx[i], idx[i + 1], idx[i + 2]
                    if a == bb or bb == c or a == c: continue
                    tri.append((a, c, bb) if i % 2 else (a, bb, c))
            else:
                tri = idx[:len(idx) // 3 * 3].reshape(-1, 3).tolist()
            res.setdefault(mat, []).extend(tri)
    else:
        for v2, v1, m, v3 in g['tris']:
            res.setdefault(int(m), []).append((v1, v2, v3))
    return {k: np.array(v, dtype=np.int64) for k, v in res.items()}

# ---------------- TXD ----------------
def dxt_decode(data, w, h, kind):
    bw, bh = (w + 3) // 4, (h + 3) // 4
    out = np.zeros((bh * 4, bw * 4, 4), np.uint8)
    bs = 8 if kind == 1 else 16
    arr = np.frombuffer(data, np.uint8, bw * bh * bs).reshape(bh, bw, bs)
    cb = arr[:, :, bs - 8:] if kind != 1 else arr
    c0 = cb[:, :, 0].astype(np.uint16) | (cb[:, :, 1].astype(np.uint16) << 8)
    c1 = cb[:, :, 2].astype(np.uint16) | (cb[:, :, 3].astype(np.uint16) << 8)
    def rgb(c):
        r = ((c >> 11) & 31) * 255 // 31; g = ((c >> 5) & 63) * 255 // 63; b_ = (c & 31) * 255 // 31
        return np.stack([r, g, b_], -1).astype(np.int32)
    p0, p1 = rgb(c0), rgb(c1)
    pal = np.zeros((bh, bw, 4, 4), np.int32)
    pal[..., 3] = 255
    pal[:, :, 0, :3] = p0; pal[:, :, 1, :3] = p1
    four = (c0 > c1) | (kind != 1)
    pal[:, :, 2, :3] = np.where(four[..., None], (2 * p0 + p1) // 3, (p0 + p1) // 2)
    pal[:, :, 3, :3] = np.where(four[..., None], (p0 + 2 * p1) // 3, 0)
    if kind == 1: pal[:, :, 3, 3] = np.where(four, 255, 0)
    bits = cb[:, :, 4:8].astype(np.uint32)
    bits = bits[..., 0] | (bits[..., 1] << 8) | (bits[..., 2] << 16) | (bits[..., 3] << 24)
    for py in range(4):
        for px in range(4):
            sel = (bits >> (2 * (py * 4 + px))) & 3
            px_rgba = np.take_along_axis(pal, sel[..., None, None].astype(np.int64).repeat(4, -1), 2)[:, :, 0, :]
            out[py::4, px::4] = px_rgba.astype(np.uint8)[:bh, :bw]
    if kind == 3:
        a = arr[:, :, :8].astype(np.uint16)
        a = a[..., 0::2] | (a[..., 1::2] << 8)  # 4 words of 16 bits
        for py in range(4):
            for px in range(4):
                v = (a[..., py] >> (4 * px)) & 15
                out[py::4, px::4, 3] = (v * 17).astype(np.uint8)
    if kind == 5:
        a0 = arr[:, :, 0].astype(np.int32); a1 = arr[:, :, 1].astype(np.int32)
        ab = np.zeros((bh, bw), np.uint64)
        for i in range(6): ab |= arr[:, :, 2 + i].astype(np.uint64) << np.uint64(8 * i)
        apal = np.zeros((bh, bw, 8), np.int32); apal[..., 0] = a0; apal[..., 1] = a1
        for i in range(2, 8):
            apal[..., i] = np.where(a0 > a1, ((8 - i) * a0 + (i - 1) * a1) // 7, np.where(i < 6, ((6 - i) * a0 + (i - 1) * a1) // 5, 0 if i == 6 else 255))
        for py in range(4):
            for px in range(4):
                sel = ((ab >> np.uint64(3 * (py * 4 + px))) & np.uint64(7)).astype(np.int64)
                out[py::4, px::4, 3] = np.take_along_axis(apal, sel[..., None], 2)[..., 0].astype(np.uint8)
    return out[:h, :w]

def parse_txd(b):
    tex = {}
    for t, o, s, v in chunks(b, 0, len(b)):
        if t != 0x16: continue
        for t2, o2, s2, v2 in chunks(b, o, o + s):
            if t2 != 0x15: continue
            try:
                name, img = parse_native(b, o2, s2)
                if img is not None: tex[name.lower()] = img
            except Exception as e:
                pass
    return tex

def parse_native(b, o, size):
    st = list(chunks(b, o, o + size))[0]
    p = st[1]
    plat, filt = struct.unpack_from('<II', b, p); p += 8
    name = read_string(b, p, 32); p += 64
    rfmt, = struct.unpack_from('<I', b, p); p += 4
    if plat == 8:
        has_alpha, w, h, depth, nlev, rtype, comp = struct.unpack_from('<IHHBBBB', b, p); p += 12
        dxt = comp
    else:
        d3d, w, h, depth, nlev, rtype, flags = struct.unpack_from('<IHHBBBB', b, p); p += 12
        dxt = {0x31545844: 1, 0x33545844: 3, 0x35545844: 5}.get(d3d, 0)
    pal = None
    if rfmt & 0x2000:
        pal = np.frombuffer(b, np.uint8, 1024, p).reshape(256, 4).copy(); p += 1024
    elif rfmt & 0x4000:
        pal = np.frombuffer(b, np.uint8, 64, p).reshape(16, 4).copy(); p += 64
    sz, = struct.unpack_from('<I', b, p); p += 4
    data = b[p:p + sz]
    if dxt in (1, 3, 5):
        a = dxt_decode(data, w, h, dxt)
    elif pal is not None and depth == 8:
        idx = np.frombuffer(data, np.uint8, w * h).reshape(h, w)
        a = pal[idx].copy(); 
    elif pal is not None and depth == 4:
        raw = np.frombuffer(data, np.uint8, (w * h + 1) // 2)
        idx = np.stack([raw & 15, raw >> 4], -1).reshape(-1)[:w * h].reshape(h, w)
        a = pal[idx].copy()
    elif depth == 32:
        bgra = np.frombuffer(data, np.uint8, w * h * 4).reshape(h, w, 4)
        a = bgra[..., [2, 1, 0, 3]].copy()
    elif depth == 24:
        bgr = np.frombuffer(data, np.uint8, w * h * 3).reshape(h, w, 3)
        a = np.concatenate([bgr[..., ::-1], np.full((h, w, 1), 255, np.uint8)], -1)
    elif depth == 16:
        px = np.frombuffer(data, '<u2', w * h).reshape(h, w).astype(np.int32)
        fmt = rfmt & 0xF00
        if fmt == 0x200:  # 565
            a = np.stack([((px >> 11) & 31) * 255 // 31, ((px >> 5) & 63) * 255 // 63, (px & 31) * 255 // 31, np.full_like(px, 255)], -1)
        elif fmt == 0x100:  # 1555
            a = np.stack([((px >> 10) & 31) * 255 // 31, ((px >> 5) & 31) * 255 // 31, (px & 31) * 255 // 31, (px >> 15) * 255], -1)
        else:  # 4444
            a = np.stack([((px >> 8) & 15) * 17, ((px >> 4) & 15) * 17, (px & 15) * 17, ((px >> 12) & 15) * 17], -1)
        a = a.astype(np.uint8)
    else:
        return name, None
    return name, a
