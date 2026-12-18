
package it.trovacorsi.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ScrollView;
import android.graphics.Color;
import android.view.Gravity;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView testo = new TextView(this);
        testo.setTextSize(15);
        testo.setTextColor(Color.rgb(25, 45, 70));
        testo.setPadding(30, 30, 30, 30);

        StringBuilder contenuto = new StringBuilder();
        contenuto.append("TROVACORSI\n\n");

        try {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(getAssets().open("corsi.csv"), "UTF-8")
            );

            String riga;
            boolean intestazione = true;

            while ((riga = reader.readLine()) != null) {
                if (intestazione) {
                    intestazione = false;
                    continue;
                }
                contenuto.append(riga.replace(",", " · "));
                contenuto.append("\n\n");
            }

            reader.close();

        } catch (Exception e) {
            contenuto.append("Errore nella lettura del database.");
        }

        testo.setText(contenuto.toString());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(testo);
        setContentView(scroll);
    }
}

