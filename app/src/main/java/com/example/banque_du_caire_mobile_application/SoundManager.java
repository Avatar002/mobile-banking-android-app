package com.example.banque_du_caire_mobile_application;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

public class SoundManager {
    private static final String TAG = "SoundManager";
    private static MediaPlayer mediaPlayer;

    public static void playTransactionSound(Context context) {
        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
            }
            mediaPlayer = MediaPlayer.create(context, R.raw.transaction_success);
            mediaPlayer.setOnCompletionListener(MediaPlayer::release);
            mediaPlayer.start();
        } catch (Exception e) {
            Log.e(TAG, "Error playing transaction sound", e);
        }
    }
} 