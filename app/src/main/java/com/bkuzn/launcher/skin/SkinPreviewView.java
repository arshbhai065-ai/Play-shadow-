package com.bkuzn.launcher.skin;

import android.content.Context;
import android.graphics.PixelFormat;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Real-time full-body 3D preview (OpenGL ES 2.0) of a skin converted from the supplied GTA SA DFF/TXD files.
 * Drag to rotate; it also turns slowly by itself. The mesh is the static bind pose (no skeletal animation
 * is available in the supplied files), so the "idle" motion is a subtle breathing scale only.
 */
public class SkinPreviewView extends GLSurfaceView {
    private final R r = new R();
    private float lastX;
    private boolean touching;
    private long lastTouchEnd;
    private volatile String pendingModel;

    public SkinPreviewView(Context c) { super(c); init(); }
    public SkinPreviewView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 8, 16, 0);
        getHolder().setFormat(PixelFormat.TRANSLUCENT);
        setZOrderOnTop(false);
        setRenderer(r);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }

    /** Loads assets/skins/<model>/ on a worker thread and fades it in. */
    public void setModel(final String model) {
        if (model == null || model.equals(pendingModel)) return;
        pendingModel = model;
        final Context c = getContext().getApplicationContext();
        new Thread(() -> {
            try {
                final SkinMesh m = SkinMesh.load(c, model);
                queueEvent(() -> { if (model.equals(pendingModel)) r.setMesh(m); });
            } catch (Throwable t) { /* leave the previous model */ }
        }).start();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: touching = true; lastX = e.getX(); getParent().requestDisallowInterceptTouchEvent(true); return true;
            case MotionEvent.ACTION_MOVE: r.yaw += (e.getX() - lastX) * 0.6f; lastX = e.getX(); return true;
            case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: touching = false; lastTouchEnd = SystemClock.uptimeMillis(); return true;
        }
        return super.onTouchEvent(e);
    }

    private final class R implements Renderer {
        private int prog, aPos, aNrm, aUv, uMvp, uRot, uTex, uHasTex, uColor, uAlpha;
        private SkinMesh mesh;
        private int[] texIds = new int[0];
        private float yaw = 18f, fade = 1f;
        private long last, t0 = SystemClock.uptimeMillis();
        private final float[] proj = new float[16], view = new float[16], model = new float[16], vp = new float[16], mvp = new float[16];
        private int w = 1, h = 1;

        void setMesh(SkinMesh m) {
            freeTextures();
            mesh = m;
            texIds = new int[m.textures.length];
            if (texIds.length > 0) GLES20.glGenTextures(texIds.length, texIds, 0);
            for (int i = 0; i < texIds.length; i++) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[i]);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT);
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT);
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, m.textures[i], 0);
                GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
                m.textures[i].recycle();
            }
            fade = 0f;
        }

        private void freeTextures() {
            if (texIds.length > 0) GLES20.glDeleteTextures(texIds.length, texIds, 0);
            texIds = new int[0];
        }

        @Override public void onSurfaceCreated(GL10 gl, EGLConfig cfg) {
            String vs = "uniform mat4 uMvp;uniform mat4 uRot;attribute vec3 aPos;attribute vec3 aNrm;attribute vec2 aUv;"
                + "varying vec2 vUv;varying float vL;void main(){gl_Position=uMvp*vec4(aPos,1.0);vUv=aUv;"
                + "vec3 n=normalize((uRot*vec4(aNrm,0.0)).xyz);vec3 l=normalize(vec3(0.35,0.75,0.55));"
                + "vL=0.58+0.42*max(dot(n,l),0.0)+0.12*max(dot(n,normalize(vec3(-0.6,0.3,0.3))),0.0);}";
            String fs = "precision mediump float;uniform sampler2D uTex;uniform float uHasTex;uniform vec4 uColor;uniform float uAlpha;"
                + "varying vec2 vUv;varying float vL;void main(){vec4 c=uHasTex>0.5?texture2D(uTex,vUv):uColor;"
                + "if(c.a<0.4)discard;gl_FragColor=vec4(c.rgb*vL,c.a*uAlpha);}";
            prog = link(vs, fs);
            aPos = GLES20.glGetAttribLocation(prog, "aPos"); aNrm = GLES20.glGetAttribLocation(prog, "aNrm"); aUv = GLES20.glGetAttribLocation(prog, "aUv");
            uMvp = GLES20.glGetUniformLocation(prog, "uMvp"); uRot = GLES20.glGetUniformLocation(prog, "uRot");
            uTex = GLES20.glGetUniformLocation(prog, "uTex"); uHasTex = GLES20.glGetUniformLocation(prog, "uHasTex");
            uColor = GLES20.glGetUniformLocation(prog, "uColor"); uAlpha = GLES20.glGetUniformLocation(prog, "uAlpha");
            GLES20.glClearColor(0f, 0f, 0f, 0f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            texIds = new int[0];
            if (mesh != null) { SkinMesh m = mesh; mesh = null; try { m = SkinMesh.load(getContext(), pendingModel); } catch (Throwable ignored) { m = null; } if (m != null) setMesh(m); }
        }

        @Override public void onSurfaceChanged(GL10 gl, int width, int height) {
            w = Math.max(1, width); h = Math.max(1, height);
            GLES20.glViewport(0, 0, w, h);
        }

        @Override public void onDrawFrame(GL10 gl) {
            long now = SystemClock.uptimeMillis();
            float dt = last == 0 ? 0.016f : Math.min(0.05f, (now - last) / 1000f);
            last = now;
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            if (mesh == null) return;
            if (!touching && now - lastTouchEnd > 1500) yaw += 14f * dt;
            if (fade < 1f) fade = Math.min(1f, fade + dt / 0.28f);
            float t = (now - t0) / 1000f;
            float breathe = 1f + 0.006f * (float) Math.sin(t * 1.9f);
            float ease = 1f - (1f - fade) * (1f - fade);
            float sc = (0.92f + 0.08f * ease) * breathe;

            float mh = mesh.height;
            float fov = 24f, dist = (mh * 0.62f) / (float) Math.tan(Math.toRadians(fov / 2));
            Matrix.perspectiveM(proj, 0, fov, (float) w / h, 0.1f, 50f);
            Matrix.setLookAtM(view, 0, 0, dist, mh * 0.5f, 0, 0, mh * 0.5f, 0, 0, 1);
            Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
            Matrix.setIdentityM(model, 0);
            Matrix.rotateM(model, 0, yaw, 0, 0, 1);
            Matrix.translateM(model, 0, 0, 0, 0);
            Matrix.scaleM(model, 0, sc, sc, sc);
            Matrix.multiplyMM(mvp, 0, vp, 0, model, 0);

            GLES20.glUseProgram(prog);
            GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0);
            GLES20.glUniformMatrix4fv(uRot, 1, false, model, 0);
            GLES20.glUniform1f(uAlpha, ease);
            GLES20.glUniform1i(uTex, 0);
            GLES20.glEnableVertexAttribArray(aPos); GLES20.glEnableVertexAttribArray(aNrm); GLES20.glEnableVertexAttribArray(aUv);
            for (SkinMesh.Part p : mesh.parts) {
                boolean tex = p.texIndex >= 0 && p.texIndex < texIds.length;
                GLES20.glUniform1f(uHasTex, tex ? 1f : 0f);
                GLES20.glUniform4fv(uColor, 1, p.color, 0);
                if (tex) { GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[p.texIndex]); }
                p.pos.position(0); p.nrm.position(0); p.uv.position(0); p.idx.position(0);
                GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 12, p.pos);
                GLES20.glVertexAttribPointer(aNrm, 3, mesh.nrmByte ? GLES20.GL_BYTE : GLES20.GL_FLOAT, mesh.nrmByte, mesh.nrmByte ? 3 : 12, p.nrm);
                GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 8, p.uv);
                GLES20.glDrawElements(GLES20.GL_TRIANGLES, p.indexCount, GLES20.GL_UNSIGNED_SHORT, p.idx);
            }
            GLES20.glDisableVertexAttribArray(aPos); GLES20.glDisableVertexAttribArray(aNrm); GLES20.glDisableVertexAttribArray(aUv);
        }

        private int link(String v, String f) {
            int vs = compile(GLES20.GL_VERTEX_SHADER, v), fs = compile(GLES20.GL_FRAGMENT_SHADER, f);
            int p = GLES20.glCreateProgram();
            GLES20.glAttachShader(p, vs); GLES20.glAttachShader(p, fs); GLES20.glLinkProgram(p);
            return p;
        }
        private int compile(int type, String src) {
            int s = GLES20.glCreateShader(type);
            GLES20.glShaderSource(s, src); GLES20.glCompileShader(s);
            return s;
        }
    }
}
