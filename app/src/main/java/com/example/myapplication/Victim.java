package com.example.myapplication;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import com.opencsv.CSVReader;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class Victim {

    private int executesCommands;
    private int ableToWalk;
 //   private float cRT;
    private int breathing ;
 //   private int pulse;
 //   private String bloodPressure;

    private int ableToBreath;
    private int radialPulse;

    private int lifeLine;
    private int triageSystem;

    private String ipAddress;

    public Victim(int lifeL, int triageSys, String ipString, Context ctx){

        setExecutesCommands(0);
        setAbleToWalk(0);
        setAbleToBreath(0);
        setBreathing(0);
        setRadialPulse(0);

        lifeLine = lifeL;
        triageSystem = triageSys;
        ipAddress = ipString;

    }

    public void setExecutesCommands(int executesCommands) {
        this.executesCommands = executesCommands;
    }

    public void setAbleToWalk(int ableToWalk) {
        this.ableToWalk = ableToWalk;
    }

    public void setBreathing(int breathing) {
        this.breathing = breathing;
    }

    public void setAbleToBreath(int pulse) {
        this.ableToBreath = ableToBreath;
    }

    public void setRadialPulse(int bloodPressure) {
        this.radialPulse = radialPulse;
    }

    public int getExecuteCommands(){
        return executesCommands;
    }

    public int getAbleToWalk(){
        return ableToWalk;
    }

    public int getBreathing() {
        return breathing;
    }

    public int getAbleToBreath() {
        return ableToBreath;
    }

    public int getRadialPulse() {
        return radialPulse;
    }

    public String getExecuteCommandsToString(){
        if(executesCommands == 1)
            return "YES";
        else
            return "NO";
    }
    public String getAbleToWalkToString(){
        if(ableToWalk == 1)
            return "YES";
        else
            return "NO";
    }
    public String getRadialPulseToString(){
        if(radialPulse == 1)
            return "YES";
        else
            return "NO";
    }
    public String getBreathingToString(){
        return String.valueOf(breathing);
    }
    public String getAbleToBreathToString(){
        if(ableToBreath == 1)
            return "YES";
        else
            return "NO";
    }
    public String getLifeLineToString(){return String.valueOf(lifeLine);}
    public String getTriageSystemToString(){return String.valueOf(triageSystem);}

}

