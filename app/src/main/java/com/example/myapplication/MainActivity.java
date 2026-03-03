package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.content.Context;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import org.w3c.dom.Text;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.Charset;

public class MainActivity extends AppCompatActivity {

    //IP
    String ip;

    //Conection
    String ipAddress="99";

    private DatagramReceiver myDatagramReceiver = null;
    private static final int UDP_SERVER_PORT = 1812;
    private static final int MAX_UDP_DATAGRAM_LEN = 1500;

    boolean officerSetColor = false;

    String victimName;
    int triageSystem;
    int lifeline;
    String localization;

    private ChangeVictimsParameters changeVictimsParameters = null;
    private UpdateVicimsParametersInParameterView updateVicimsParametersInParameterView = null;
    private ChangeToChecked changeToChecked = null;
    private boolean parametersView = false;
    SendDataThread sendDataThread = null;
    CustomClock clock = null;

    private String who = "";
    private String controllMessage = "";
    private String idMessage = "";

    Button saveButton;
    Button refreshBTN;

    //RadioGroups
    RadioGroup triageStstemRG;
    RadioGroup lifelineRG;

    Victim victim;

    boolean defViewActive = false;
    boolean colorLayoutActive = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        myDatagramReceiver = new DatagramReceiver();
        myDatagramReceiver.start();

        goToPreparationLayout(this);

        // To do testów
     //       if (officerSetColor == true) {
     //           setContentView(R.layout.checked_layout);
     //           switch(color){
     //               case green:Log.println(Log.INFO,"code","zielony"); break;
     //               case yellow:Log.println(Log.INFO,"code","żółty"); break;
     //               case red:Log.println(Log.INFO,"code","czerwony"); break;
     //               case black:Log.println(Log.INFO,"code","czarny"); break;
     //               case def:Log.println(Log.INFO,"code","def"); break;
     //           }
     //       }
    }

    // navigating throught app
    private void goToParameters(Context ctx){
        setContentView(R.layout.idle_layout);

        parametersView = true;
        updateParametersView();
        updateVicimsParametersInParameterView = new UpdateVicimsParametersInParameterView();
        updateVicimsParametersInParameterView.start();

        Button goToDef = (Button)findViewById(R.id.backTodDefLButton);
        goToDef.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                parametersView = false;
                goToDeafultView(view,ctx);
            }
        });
    }

    private  void updateParametersView(){
        TextView victimIdleLayoutTextField = findViewById(R.id.victimIdleLayoutTextField);
        TextView positionTxt = findViewById(R.id.positionTxt);

        TextView exeComText = findViewById(R.id.ExeComText);
        TextView ableTWText = findViewById(R.id.AbleTWText);
        TextView breathText = findViewById(R.id.breathText);
        TextView ableToBreathText = findViewById(R.id.ableToBreathTxT);
        TextView radialPulseText = findViewById(R.id.radialPulseTxT);

        victimIdleLayoutTextField.setText(victimName);
        positionTxt.setText(localization);

        exeComText.setText(victim.getExecuteCommandsToString());
        ableTWText.setText(victim.getAbleToWalkToString());
        breathText.setText(victim.getBreathingToString());
        ableToBreathText.setText(victim.getAbleToBreathToString());
        radialPulseText.setText(victim.getRadialPulseToString());
    }

    private void goToDeafultView(View view,Context ctx){
        //przechodze na def_layout
        defViewActive = true;

        setContentView(R.layout.def_layout);

        changeToChecked = new ChangeToChecked();
        changeToChecked.start();

        TextView victimNamePlaneTxTDef = findViewById(R.id.victimNrDefLayText);
        TextView positionTxt = findViewById(R.id.positionTxTView);

        victimNamePlaneTxTDef.setText(victimName);
        positionTxt.setText(localization);

        Button goBackButton = (Button)findViewById(R.id.getBackIDefBT);
        goBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            //    goToPreparationLayout(ctx);
                defViewActive = false;
                goToPreparationLayout(ctx);
                sendDataThread.setStop(true);
            }
        });

        Button parametersButton = (Button)findViewById(R.id.parametersButton);
        parametersButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                defViewActive = false;
                goToParameters(ctx);
            }
        });
    }

    private void goToPreparationLayout(Context ctx){
        setContentView(R.layout.prepare_layout);

        checkConnection();

        triageStstemRG = findViewById(R.id.triageSystemRG);
        lifelineRG = findViewById(R.id.lifelineRG);

        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        ipAddress = Formatter.formatIpAddress(wifiManager.getConnectionInfo().getIpAddress());
        //
        refreshBTN = (Button)findViewById(R.id.refreshBTN);
        refreshBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkConnection();
            }
        });

        saveButton = (Button)findViewById(R.id.saveButton);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                TextView victimNamePlaneTxT = findViewById(R.id.victimIDPrepareLTxT);
                victimName = victimNamePlaneTxT.getText().toString();
                Log.println(Log.INFO,"code",victimName);

                TextView localizationInputField = findViewById(R.id.localizationInputField);
                localization = localizationInputField.getText().toString();

                boolean isLocalizationGood = false;

                String[] separated = localization.split(",");

                try {
                    Integer.parseInt(separated[0]);
                    Integer.parseInt(separated[1]);
                    isLocalizationGood = true;

                }catch (Exception e){
                    isLocalizationGood = false;
                }

                boolean digitsOnly = TextUtils.isDigitsOnly(victimNamePlaneTxT.getText());
                if(digitsOnly == true && triageStstemRG.getCheckedRadioButtonId() != -1 && lifelineRG.getCheckedRadioButtonId() != -1 && checkIfConnected() && isLocalizationGood) {

                    clock = new CustomClock();
                    clock.start();

                    victim = new Victim(lifeline,triageSystem, ipAddress, ctx); //to do zmiany raczej
                    showVictimsParameters(victim);
                    changeVictimsParameters = new ChangeVictimsParameters(ctx,victim);
                    changeVictimsParameters.start();

                    sendDataThread = new SendDataThread(ipAddress,victim,localization);
                    sendDataThread.start();

                    checkButtonTriageSystem(view);
                    checkButtonLifeline(view);

                    goToDeafultView(view,ctx);
                }
                else{
                    Toast.makeText(getApplicationContext(), "Please, check if you set all options properly.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void goToColorLayout(){
        setContentView(R.layout.checked_layout);
        colorLayoutActive = true;

        ConstraintLayout constraintLayout = findViewById(R.id.constraindLayoutChecked);
        if(controllMessage.equals("red"))
            constraintLayout.setBackgroundColor(Color.RED);
        else if (controllMessage.equals("green")){
            constraintLayout.setBackgroundColor(Color.GREEN);
        }
        else if (controllMessage.equals("yellow")){
            constraintLayout.setBackgroundColor(Color.YELLOW);
        }
        else if (controllMessage.equals("black")){
            constraintLayout.setBackgroundColor(Color.BLACK);
            TextView timeChekedLayout = findViewById(R.id.timeCheckedLayText);
            TextView victimNumberCheckedLayout = findViewById(R.id.victimNrCheckedLayText);

            timeChekedLayout.setTextColor(Color.WHITE);
            victimNumberCheckedLayout.setTextColor(Color.WHITE);
        }
        else{
            constraintLayout.setBackgroundColor(Color.RED);
        }

        TextView victimNumerCheckedLayout = findViewById(R.id.victimNrCheckedLayText);
        victimNumerCheckedLayout.setText(victimName);
    }
    //Conection

    //getIpAddress - getting IP address and converting to victim's number
    private String getIPAdress(){
        WifiManager manager=(WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        String ip = Formatter.formatIpAddress(manager.getConnectionInfo().getIpAddress());
        String[] seperated = ip.split("\\.");

        Log.println(Log.INFO,"victim's number",seperated[3]);

        ip = ip.substring(Math.max(ip.length() - 2, 0));

        return ip;
    }

    private boolean checkIfConnected(){
        if(!isConnected()) {
            Log.println(Log.INFO,"Wi-Fi","not connected");
            Toast.makeText(getApplicationContext(), "Device is NOT connected to network.", Toast.LENGTH_LONG).show();
            return false;
        }else {
            Log.println(Log.INFO, "Wi-Fi", "connected");
            Toast.makeText(getApplicationContext(), "Device is connected to network.", Toast.LENGTH_LONG).show();
            return true;
        }
    }

    private boolean isConnected(){
        ConnectivityManager connectivityManager = (ConnectivityManager)  getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        if(networkInfo!=null){
            if(networkInfo.isConnected())
                return  true;
            else
                return false;
        }else
            return  false;
    }

    private  void checkConnection(){
        if(checkIfConnected() == true){
            TextView victimNamePlaneTxT = findViewById(R.id.victimIDPrepareLTxT);
            victimNamePlaneTxT.setTextSize(96);
            victimNamePlaneTxT.setText(getIPAdress());
        }
        else{
            TextView victimNamePlaneTxT = findViewById(R.id.victimIDPrepareLTxT);
            victimNamePlaneTxT.setTextSize(20);
            victimNamePlaneTxT.setText("Connect to network");
        }
    }

    private void checkButtonTriageSystem(View view){
        RadioButton rb1 = findViewById(R.id.startRB);
        RadioButton rb2 = findViewById(R.id.saltRB);

        if(rb1.isChecked()) triageSystem = 1;
        if(rb2.isChecked()) triageSystem = 2;

    }
    private void checkButtonLifeline(View view){

        RadioButton rb1 = findViewById(R.id.firstRB);
        RadioButton rb2 = findViewById(R.id.secoundRB);
        RadioButton rb3 = findViewById(R.id.thirdRB);

        if(rb1.isChecked()) lifeline = 1;
        if(rb2.isChecked()) lifeline = 2;
        if(rb3.isChecked()) lifeline = 3;

    }

    private void showVictimsParameters(Victim v){
        Log.println(Log.INFO,"Victim EC",v.getExecuteCommandsToString());
        Log.println(Log.INFO,"Victim ATW",v.getAbleToWalkToString());

        Log.println(Log.INFO,"Victim B",v.getBreathingToString());


        Log.println(Log.INFO,"Victim LL",v.getLifeLineToString());
        Log.println(Log.INFO,"Victim TS",v.getTriageSystemToString());
    }

    private class DatagramReceiver extends Thread {
        private boolean bRunning = true;
        private String lastMessage = "";

        public void run() {
            String message;
            byte[] lmessage = new byte[MAX_UDP_DATAGRAM_LEN];
            DatagramPacket packet = new DatagramPacket(lmessage, lmessage.length);

            {
                DatagramSocket socket = null;
                try {
                    socket = new DatagramSocket(UDP_SERVER_PORT);
                    while (bRunning) {
                        socket.receive(packet);
                        message = new String(lmessage, 0, packet.getLength());
                        lastMessage = message;
                        String[] separated = message.split(",");
                        who = separated[1];
                        controllMessage = separated[2];
                        idMessage = separated[0];

                        System.out.print(controllMessage);
                        runOnUiThread(updateTextMessage);
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                }
                if (socket != null) {
                    socket.close();
                }
            }
        }

        public String getLastMessage() {
            return lastMessage;
        }
    }
    private Runnable updateTextMessage = new Runnable() {
        public void run() {
            if (myDatagramReceiver == null) return;
            // TODO wyswietlanie lub przetwarzanie danych odebranych
            //TextView textView = (TextView) findViewById(R.id.UDPReadText);
            //textView.append(myDatagramReceiver.getLastMessage());
            Log.println(Log.INFO,"Recived message:",myDatagramReceiver.getLastMessage());
       //     System.out.println(myDatagramReceiver.getLastMessage());
        }
    };

    private class ChangeVictimsParameters extends  Thread{

        private Context ctx;
        private Victim v;

        public ChangeVictimsParameters(Context context, Victim victim){
            this.ctx = context;
            this.v = victim;
        }

        public void run() {
            while(true) {
                InputStream is = ctx.getResources().openRawResource(R.raw.parametersdata);
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(is, Charset.forName("UTF-8"))
                );

                String line;
                try {
                    int index = 0;
                    while ((line = reader.readLine()) != null) {

                        String[] tokens = line.split(",");
                        int timeInSeconds;

                        for(int i=0; i < Integer.valueOf(tokens[1]); i++) {

                            timeInSeconds = Integer.valueOf(tokens[0].substring(1));

                            v.setAbleToWalk(Integer.valueOf(tokens[2]));
                            v.setAbleToBreath(Integer.valueOf(tokens[3]));
                            v.setBreathing(Integer.valueOf(tokens[4]));
                            v.setRadialPulse(Integer.valueOf(tokens[5]));
                            v.setAbleToWalk(Integer.valueOf(tokens[6]));

                            Thread.sleep(timeInSeconds*1000);
                        }
                    }
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private class UpdateVicimsParametersInParameterView extends  Thread{

        public void run() {
            while(parametersView) {
                synchronized (this){
                    try {
                        wait(500);
                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if(parametersView) {
                                    updateParametersView();
                                }

                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
           }
        }
    }

    private class ChangeToChecked extends Thread{
        public void run(){
            while(true) {
                synchronized (this) {
                    try {
                        wait(500);
                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {
                                if (who.equals("KAM") && (idMessage.equals(victimName))) {
                                    defViewActive = false;
                                    parametersView = false;
                                    System.out.println("tak");
                                    System.out.println(controllMessage);
                                    goToColorLayout();
                                }
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }


    private class CustomClock extends Thread{

        int seconds = 0;
        int minutes = 0;
        String time = "";

        public void run(){
            while(true) {
                synchronized (this) {
                    try {
                        wait(1000);
                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                seconds++;

                                if(seconds >=60){
                                    seconds = 0;
                                    minutes++;
                                }
                                if(seconds < 10){
                                    time = String.valueOf(minutes)+":0"+String.valueOf(seconds);
                                }else{
                                    time = String.valueOf(minutes)+":"+String.valueOf(seconds);
                                }


                                if(defViewActive) {
                                    TextView timeDefLayText = findViewById(R.id.timeDefLayText);
                                    timeDefLayText.setText(time);
                                }
                                if(parametersView){
                                    TextView timeIdleLayText = findViewById(R.id.timeIdleLayText);
                                    timeIdleLayText.setText(time);
                                }
                                if(colorLayoutActive){
                                    TextView timeCheckedLayText = findViewById(R.id.timeCheckedLayText);
                                    timeCheckedLayText.setText(time);
                                }
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}