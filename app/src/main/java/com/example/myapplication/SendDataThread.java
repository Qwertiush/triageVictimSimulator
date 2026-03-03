package com.example.myapplication;

import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class SendDataThread extends Thread{

    private boolean stop = false;

    // wysyłanie
    private static DatagramSocket socket = null;
    String ipAddress="99";
    String broadcastAddress = "255.255.255.255";
    //
    private Victim victim;
    private String victimsPos;

    public SendDataThread(String ipString, Victim victim, String victimsPos){
        this.ipAddress = ipString;
        this.victim = victim;
        this.victimsPos = victimsPos;
    }

    @Override
    public void run(){
        while(stop == false){

            //sending data
            Log.d("Send","data");

            try {
                broadcastDataPrep();
            } catch (IOException e) {
                e.printStackTrace();
            }

            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void setStop(boolean s){
        stop = s;
    }

    //wysyłanie
    public void broadcastDataPrep() throws IOException {
        //TODO
        // dane z aplikacji zapisac do message
        String id = ipAddress.substring(Math.max(ipAddress.length() - 2, 0));
        String message = id + ",SYM," + victimsPos + "," + victim.getAbleToWalkToString() + "," + victim.getAbleToBreathToString() + "," + victim.getBreathingToString() + "," + victim.getRadialPulseToString() + "," + victim.getExecuteCommandsToString(); // na razie String potem nwm
        broadcastSend backgroundMessage = new broadcastSend();
        backgroundMessage.execute(broadcastAddress,message);
    }

}

class broadcastSend extends AsyncTask<String, Void, Void> {

    private DatagramSocket socket;
    private PrintWriter writer;

    private static final int UDP_SERVER_PORT = 1812;
    private static final int MAX_UDP_DATAGRAM_LEN = 1500;

    @Override
    protected Void doInBackground(String... voids) {
        try {
            String adress = voids[0];
            String message = voids[1];

            byte[] buffer = message.getBytes();

            socket = new DatagramSocket();
            DatagramPacket packet
                    = new DatagramPacket(buffer, buffer.length, InetAddress.getByName(adress), UDP_SERVER_PORT);
            socket.send(packet);
            socket.close();


        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
