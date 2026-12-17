package com.bkuzn.launcher.skin;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Parses the "SPM1" model files produced by tools/convert.py from the supplied DFF/TXD skins. */
public final class SkinMesh {
    public static final class Part {
        public int texIndex;          // -1 = no texture
        public float[] color = new float[]{1, 1, 1, 1};
        public ByteBuffer pos, nrm, uv, idx;
        public int vertexCount, indexCount;
    }

    public Part[] parts;
    public Bitmap[] textures;
    public float height = 1.85f;
    public boolean nrmByte;   // SPM2: normals are signed bytes (x/127)

    public static SkinMesh load(Context c, String model) throws Exception {
        byte[] data = readAll(c.getAssets().open("skins/" + model + "/model.spm"));
        ByteBuffer bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        if (bb.get() != 'S' || bb.get() != 'P' || bb.get() != 'M') throw new IllegalStateException("bad skin file");
        byte ver = bb.get();
        if (ver != '1' && ver != '2') throw new IllegalStateException("bad skin file");
        final boolean byteNormals = ver == '2';
        int n = bb.getInt();
        SkinMesh m = new SkinMesh();
        m.nrmByte = byteNormals;
        m.parts = new Part[n];
        int maxTex = -1;
        float maxZ = 0;
        for (int i = 0; i < n; i++) {
            Part p = new Part();
            p.texIndex = bb.getInt();
            for (int k = 0; k < 4; k++) p.color[k] = (bb.get() & 0xFF) / 255f;
            p.vertexCount = bb.getInt();
            p.indexCount = bb.getInt();
            p.pos = slice(bb, p.vertexCount * 12);
            p.nrm = slice(bb, p.vertexCount * (byteNormals ? 3 : 12));
            p.uv = slice(bb, p.vertexCount * 8);
            p.idx = slice(bb, p.indexCount * 2);
            for (int v = 0; v < p.vertexCount; v++) maxZ = Math.max(maxZ, p.pos.getFloat(v * 12 + 8));
            if (p.texIndex > maxTex) maxTex = p.texIndex;
            m.parts[i] = p;
        }
        if (maxZ > 0.5f) m.height = maxZ;
        m.textures = new Bitmap[maxTex + 1];
        for (int i = 0; i <= maxTex; i++) {
            InputStream in;
            try {
                in = c.getAssets().open("skins/" + model + "/tex" + i + ".png");
            } catch (java.io.IOException e) {
                in = c.getAssets().open("skins/" + model + "/tex" + i + ".jpg");
            }
            m.textures[i] = BitmapFactory.decodeStream(in);
            in.close();
        }
        return m;
    }

    private static ByteBuffer slice(ByteBuffer src, int len) {
        ByteBuffer out = ByteBuffer.allocateDirect(len).order(ByteOrder.nativeOrder());
        byte[] tmp = new byte[len];
        src.get(tmp);
        out.put(tmp);
        out.position(0);
        return out;
    }

    private static byte[] readAll(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        int r;
        while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
        in.close();
        return bos.toByteArray();
    }
}
