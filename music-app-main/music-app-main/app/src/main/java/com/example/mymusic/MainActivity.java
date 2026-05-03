package com.example.mymusic;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Button playPauseButton, nextButton, prevButton;
    private TextView songTitle, songArtist;
    private SeekBar seekBar;
    private MediaPlayer mediaPlayer;
    private ArrayList<Integer> songList = new ArrayList<>();
    private int currentSongIndex = 0;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBarRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playPauseButton = findViewById(R.id.play_pause_button);
        nextButton = findViewById(R.id.next_button);
        prevButton = findViewById(R.id.prev_button);
        songTitle = findViewById(R.id.song_title);
        songArtist = findViewById(R.id.song_artist);
        seekBar = findViewById(R.id.seek_bar);

        // Add your songs to the raw folder and then to the list
        songList.add(R.raw.sample_song); // Replace with your actual song files

        initializeMediaPlayer();

        playPauseButton.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    playPauseButton.setText(R.string.play);
                    stopSeekBarUpdate();
                } else {
                    mediaPlayer.start();
                    playPauseButton.setText(R.string.pause);
                    startSeekBarUpdate();
                }
            }
        });

        nextButton.setOnClickListener(v -> playNextSong());

        prevButton.setOnClickListener(v -> playPreviousSong());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void initializeMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(this, songList.get(currentSongIndex));
        if (mediaPlayer != null) {
            seekBar.setMax(mediaPlayer.getDuration());
            seekBar.setProgress(0);
            songTitle.setText(R.string.song_title_placeholder);
            songArtist.setText(R.string.song_artist_placeholder);
            
            mediaPlayer.setOnCompletionListener(mp -> playNextSong());
        }
    }

    private void playNextSong() {
        if (songList.isEmpty()) return;
        currentSongIndex = (currentSongIndex + 1) % songList.size();
        playSong();
    }

    private void playPreviousSong() {
        if (songList.isEmpty()) return;
        currentSongIndex = (currentSongIndex - 1 + songList.size()) % songList.size();
        playSong();
    }

    private void playSong() {
        stopSeekBarUpdate();
        initializeMediaPlayer();
        if (mediaPlayer != null) {
            mediaPlayer.start();
            playPauseButton.setText(R.string.pause);
            startSeekBarUpdate();
        }
    }

    private void startSeekBarUpdate() {
        if (updateSeekBarRunnable == null) {
            updateSeekBarRunnable = new Runnable() {
                @Override
                public void run() {
                    if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                        seekBar.setProgress(mediaPlayer.getCurrentPosition());
                        handler.postDelayed(this, 1000);
                    }
                }
            };
        }
        handler.post(updateSeekBarRunnable);
    }

    private void stopSeekBarUpdate() {
        if (updateSeekBarRunnable != null) {
            handler.removeCallbacks(updateSeekBarRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopSeekBarUpdate();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
