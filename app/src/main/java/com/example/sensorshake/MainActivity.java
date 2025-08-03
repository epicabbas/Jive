package com.example.sensorshake;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends Activity implements SensorEventListener {
    private SensorManager mSensorManager;
    private Sensor  mAccelerometer;
    private boolean isSensorPresent;
    private TextView proximityView;

    private float x,y,z, last_x, last_y,last_z;

    private boolean firstTime;

    private float shakeLimt = 6f;

    ArrayList<String> songs = new ArrayList<>();

    int currentSong = 0;

    private MediaPlayer mMediaPlayer;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mSensorManager = (SensorManager) this.getSystemService(Context.SENSOR_SERVICE);

        mAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        songs.add("song1");
        songs.add("song2");
        songs.add("song3");


        if (mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {
            mAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            isSensorPresent = true;
        } else {
            isSensorPresent = false;
        }
        proximityView = findViewById(R.id.label);


    }


    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorPresent) {
            mSensorManager.registerListener(this, mAccelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorPresent) {
            mSensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mSensorManager = null;
        mAccelerometer = null;
    }

    public void onSensorChanged(SensorEvent event) {
        x = event.values[0];
        y = event.values[1];
        z = event.values[2];
        if(firstTime) {
            float deltaX = Math.abs(last_x - x);
            float deltaY = Math.abs(last_y - y);
            float deltaZ = Math.abs(last_z - z);
            // If the values of acceleration have changed on at least two axes, then we assume that we are in
            // a shake motion
            if((deltaX > shakeLimt && deltaY > shakeLimt)
                    || (deltaX > shakeLimt && deltaZ > shakeLimt)
                    || (deltaY > shakeLimt && deltaZ > shakeLimt)) {
                Log.d("TAG", "onSensorChanged: "+ currentSong);
                if (mMediaPlayer==null){
                    int resID=getResources().getIdentifier(songs.get(0), "raw", getPackageName());
                    mMediaPlayer=MediaPlayer.create(this,resID);
                    mMediaPlayer.start();

                    proximityView.setText(songs.get(0) + "is playing");
                }
//                If the sound is already being played, do not play it.
                else {
                    if (false) {
//                        playing the sound when mobile shakes
                        mMediaPlayer.start();

                    }
                    else {
                        currentSong = currentSong +1;
                        if (currentSong <songs.size()){
                            int resID=getResources().getIdentifier(songs.get(currentSong), "raw", getPackageName());
                            mMediaPlayer.release();
                            mMediaPlayer=MediaPlayer.create(this,resID);
                            mMediaPlayer.start();

                            proximityView.setText(songs.get(currentSong) + "is playing");
                        }
                        else {
                            currentSong =0;
                            int resID=getResources().getIdentifier(songs.get(0), "raw", getPackageName());
                            mMediaPlayer.release();
                            mMediaPlayer=MediaPlayer.create(this,resID);
                            mMediaPlayer.start();

                            proximityView.setText(songs.get(0) + "is playing");
                        }
                    }
                }
            }
        }
        last_x = x;
        last_y = y;
        last_z = z;
        firstTime = true;

    }
    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }
}

