package com.nvidia.devtech;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.util.Log;
import java.io.IOException;

/* JADX INFO: loaded from: classes2.dex */
public class AudioHelper {
    private static final int MAX_SOUND_STREAMS = 10;
    private static String ResourceLocation = "com.nvidia.devtech.audio:raw/";
    private static final String TAG = "AudioHelper";
    private static AudioHelper instance;
    private Context context = null;
    private SoundPool Sounds = null;
    private MediaPlayer MusicPlayer = null;

    private AudioHelper() {
    }

    void Initialise() {
        this.Sounds = new SoundPool(10, 3, 0);
        Log.i(TAG, "created sound pool");
    }

    public void finalize() {
        SoundPool soundPool = this.Sounds;
        if (soundPool != null) {
            soundPool.release();
            this.Sounds = null;
        }
        MediaPlayer mediaPlayer = this.MusicPlayer;
        if (mediaPlayer != null) {
            mediaPlayer.release();
            this.MusicPlayer = null;
        }
    }

    public void SetResouceLocation(String str) {
        ResourceLocation = str;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public static AudioHelper getInstance() {
        if (instance == null) {
            AudioHelper audioHelper = new AudioHelper();
            instance = audioHelper;
            audioHelper.Initialise();
        }
        return instance;
    }

    public int LoadSound(String str, int i) {
        Log.i(TAG, "Load sound " + str);
        int identifier = this.context.getResources().getIdentifier(ResourceLocation + str, null, null);
        if (identifier == 0) {
            Log.i(TAG, "unidentified resource id for " + str);
            return 0;
        }
        return this.Sounds.load(this.context, identifier, i);
    }

    public int LoadSoundAsset(String str, int i) throws IOException {
        AssetFileDescriptor assetFileDescriptorOpenFd;
        try {
            assetFileDescriptorOpenFd = this.context.getAssets().openFd(str);
        } catch (IOException e) {
            e.printStackTrace();
            assetFileDescriptorOpenFd = null;
        }
        return this.Sounds.load(assetFileDescriptorOpenFd, i);
    }

    public void PauseSound(int i) {
        this.Sounds.pause(i);
    }

    public void ResumeSound(int i) {
        this.Sounds.resume(i);
    }

    public void StopSound(int i) {
        this.Sounds.stop(i);
    }

    public int PlaySound(int i, float f, float f2, int i2, int i3, float f3) {
        return this.Sounds.play(i, f, f2, i2, i3, f3);
    }

    public void SetVolume(int i, float f, float f2) {
        this.Sounds.setVolume(i, f, f2);
    }

    public boolean UnloadSample(int i) {
        return this.Sounds.unload(i);
    }

    public void MusicSetDataSource(String str) {
        try {
            int identifier = this.context.getResources().getIdentifier(ResourceLocation + str, null, null);
            if (identifier == 0) {
                Log.i(TAG, "unidentified resource id for " + str);
                return;
            }
            MediaPlayer mediaPlayerCreate = MediaPlayer.create(this.context, identifier);
            this.MusicPlayer = mediaPlayerCreate;
            if (mediaPlayerCreate == null) {
                Log.i(TAG, "failed to create music player" + str);
            } else {
                mediaPlayerCreate.start();
            }
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (IllegalStateException e2) {
            e2.printStackTrace();
        }
    }

    public void MusicStart() {
        this.MusicPlayer.start();
    }

    public void MusicVolume(float f, float f2) {
        this.MusicPlayer.setVolume(f, f2);
    }

    void SetMaxVolume() {
        AudioManager audioManager = (AudioManager) this.context.getSystemService("audio");
        audioManager.setStreamVolume(3, audioManager.getStreamMaxVolume(3), 0);
    }

    public void MusicStop() {
        MediaPlayer mediaPlayer = this.MusicPlayer;
        if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
            return;
        }
        this.MusicPlayer.stop();
        this.MusicPlayer.reset();
    }
}
