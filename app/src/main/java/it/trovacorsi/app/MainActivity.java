
package it.trovacorsi.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import android.text.TextWatcher;
import android.text.Editable;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout elenco;
    EditText ricerca;
    ArrayList<String> corsi = new ArrayList<>();

    int blu = Color.rgb(25, 45, 70);
    int verde = Color.rgb(120, 146, 124);
    int sfondo = Color.rgb(248, 247, 242);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout principale = new LinearLayout(this);
        principale.setOrientation(LinearLayout.VERTICAL);
        principale.setPadding(22, 24, 22, 12);
        principale.setBackgroundColor(sfondo);

        TextView titolo = new TextView(this);
        titolo.setText("TrovaCorsi");
        titolo.setTextSize(30);
        titolo.setTextColor(blu);
        titolo.setTypeface(null, 1);
        principale.addView(titolo);

        TextView sottotitolo = new TextView(this);
        sottotitolo.setText("Trova l'attività giusta per i tuoi figli");
        sottotitolo.setTextSize(15);
        sottotitolo.setTextColor(blu);
        sottotitolo.setPadding(0, 4, 0, 20);
        principale.addView(sottotitolo);

        ricerca = new EditText(this);
        ricerca.setSingleLine(true);
        ricerca.setHint("Cerca corso, attività o comune");
        ricerca.setTextSize(15);
        ricerca.setPadding(16, 8, 16, 8);
        ricerca.setBackgroundColor(Color.WHITE);
        principale.addView(ricerca);

        TextView intestazione = new TextView(this);
        intestazione.setText("CORSI DISPONIBILI");
        intestazione.setTextColor(verde);
        intestazione.setTextSize(13);
        intestazione.setTypeface(null, 1);
        intestazione.setPadding(0, 22, 0, 12);
        principale.addView(intestazione);

        elenco = new LinearLayout(this);
        elenco.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(elenco);

        principale.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        setContentView(principale);

        caricaCorsi();
        mostraCorsi("");

        ricerca.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                mostraCorsi(s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });
    }

    private void caricaCorsi() {
        try {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(getAssets().open("corsi.csv"), "UTF-8")
            );

            String riga;
            boolean prima = true;

            while ((riga = reader.readLine()) != null) {
                if (prima) {
                    prima = false;
                    continue;
                }
                if (!riga.trim().isEmpty()) corsi.add(riga);
            }
            reader.close();

        } catch (Exception e) {
            corsi.add("Errore nella lettura del file corsi.csv");
        }
    }

    private void mostraCorsi(String filtro) {
        elenco.removeAllViews();
        int trovati = 0;

        for (String corso : corsi) {
            if (!corso.toLowerCase(Locale.ITALIAN)
                    .contains(filtro.toLowerCase(Locale.ITALIAN))) {
                continue;
            }

            trovati++;

            TextView scheda = new TextView(this);
            scheda.setText(corso.replace(",", "\n"));
            scheda.setTextColor(blu);
            scheda.setTextSize(14);
            scheda.setPadding(18, 18, 18, 18);
            scheda.setBackgroundColor(Color.WHITE);

            LinearLayout.LayoutParams parametri =
                new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
            parametri.setMargins(0, 0, 0, 12);
            elenco.addView(scheda, parametri);
        }

        if (trovati == 0) {
            TextView vuoto = new TextView(this);
            vuoto.setText("Nessun corso trovato.");
            vuoto.setTextColor(blu);
            vuoto.setPadding(10, 20, 10, 20);
            elenco.addView(vuoto);
        }
    }
}
