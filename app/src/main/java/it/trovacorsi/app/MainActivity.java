
package it.trovacorsi.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.*;
import android.text.TextWatcher;
import android.text.Editable;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout risultati;
    EditText cerca, eta;
    Spinner provincia, attivita;
    ArrayList<String[]> corsi = new ArrayList<>();

    int blu = Color.rgb(25, 45, 70);
    int verde = Color.rgb(120, 146, 124);
    int sfondo = Color.rgb(248, 247, 242);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout pagina = new LinearLayout(this);
        pagina.setOrientation(LinearLayout.VERTICAL);
        pagina.setPadding(20, 24, 20, 12);
        pagina.setBackgroundColor(sfondo);

        TextView titolo = new TextView(this);
        titolo.setText("TrovaCorsi");
        titolo.setTextSize(30);
        titolo.setTextColor(blu);
        titolo.setTypeface(null, 1);
        pagina.addView(titolo);

        TextView descrizione = new TextView(this);
        descrizione.setText("Trova le attività per i tuoi figli");
        descrizione.setTextColor(blu);
        descrizione.setTextSize(15);
        descrizione.setPadding(0, 4, 0, 16);
        pagina.addView(descrizione);

        cerca = new EditText(this);
        cerca.setHint("Cerca corso o comune");
        cerca.setSingleLine(true);
        pagina.addView(cerca);

        TextView lp = etichetta("Provincia");
        pagina.addView(lp);

        provincia = spinner(new String[]{
            "Tutte le province", "Bergamo", "Brescia",
            "Como", "Cremona", "Lecco", "Lodi",
            "Mantova", "Milano", "Monza e Brianza",
            "Pavia", "Sondrio", "Varese"
        });
        pagina.addView(provincia);

        pagina.addView(etichetta("Attività"));

        attivita = spinner(new String[]{
            "Tutte le attività", "Sport", "Musica", "Danza",
            "Campus sportivi", "Campus musicali", "Campus danza"
        });
        pagina.addView(attivita);

        pagina.addView(etichetta("Età del bambino"));

        eta = new EditText(this);
        eta.setHint("Inserisci l'età (da 6 a 18 anni)");
        eta.setInputType(2);
        eta.setSingleLine(true);
        pagina.addView(eta);

        TextView conteggio = new TextView(this);
        conteggio.setText("RISULTATI");
        conteggio.setTextColor(verde);
        conteggio.setTypeface(null, 1);
        conteggio.setPadding(0, 18, 0, 8);
        pagina.addView(conteggio);

        risultati = new LinearLayout(this);
        risultati.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(risultati);

        pagina.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        setContentView(pagina);

        caricaDati();
        aggiorna();

        TextWatcher watcher = new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aggiorna();
            }
            public void afterTextChanged(Editable s) {}
        };

        cerca.addTextChangedListener(watcher);
        eta.addTextChangedListener(watcher);

        provincia.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p,
                android.view.View v, int pos, long id) {
                aggiorna();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });

        attivita.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p,
                android.view.View v, int pos, long id) {
                aggiorna();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
    }

    TextView etichetta(String testo) {
        TextView t = new TextView(this);
        t.setText(testo);
        t.setTextColor(blu);
        t.setTextSize(14);
        t.setTypeface(null, 1);
        t.setPadding(0, 12, 0, 3);
        return t;
    }

    Spinner spinner(String[] valori) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> a = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, valori
        );
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        return s;
    }

    void caricaDati() {
        try {
            BufferedReader r = new BufferedReader(
                new InputStreamReader(getAssets().open("corsi.csv"), "UTF-8")
            );
            String riga;
            boolean prima = true;

            while ((riga = r.readLine()) != null) {
                if (prima) {
                    prima = false;
                    continue;
                }

                String[] campi = riga.split(",", -1);
                if (campi.length >= 11) corsi.add(campi);
            }
            r.close();
        } catch (Exception e) {
            Toast.makeText(this, "Errore nella lettura dei corsi", Toast.LENGTH_LONG).show();
        }
    }

    void aggiorna() {
        if (risultati == null) return;
        risultati.removeAllViews();

        String testo = cerca.getText().toString().toLowerCase(Locale.ITALIAN).trim();
        String prov = provincia.getSelectedItem().toString();
        String tipo = attivita.getSelectedItem().toString();

        int etaScelta = -1;
        try {
            if (!eta.getText().toString().trim().isEmpty())
                etaScelta = Integer.parseInt(eta.getText().toString().trim());
        } catch (Exception e) {}

        int trovati = 0;

        for (String[] c : corsi) {
            String provinciaCorso = c[0].trim();
            String nome = c[2].trim();
            String settore = c[3].trim();
            String fascia = c[4].trim();
            String comune = c[1].trim();

            if (!prov.equals("Tutte le province") &&
                !provinciaCorso.equalsIgnoreCase(prov)) continue;

            if (!tipo.equals("Tutte le attività") &&
                !settore.toLowerCase(Locale.ITALIAN)
                    .contains(tipo.toLowerCase(Locale.ITALIAN))) continue;

            String tutto = (nome + " " + comune + " " + settore)
                .toLowerCase(Locale.ITALIAN);
            if (!tutto.contains(testo)) continue;

            if (etaScelta >= 0 &&
                !fascia.contains(String.valueOf(etaScelta))) continue;

            trovati++;

            LinearLayout scheda = new LinearLayout(this);
            scheda.setOrientation(LinearLayout.VERTICAL);
            scheda.setPadding(16, 14, 16, 14);
            scheda.setBackgroundColor(Color.WHITE);

            TextView n = new TextView(this);
            n.setText(nome);
            n.setTextSize(18);
            n.setTypeface(null, 1);
            n.setTextColor(blu);
            scheda.addView(n);

            TextView info = new TextView(this);
            info.setText(settore + " · " + comune + " · " + fascia);
            info.setTextColor(blu);
            info.setTextSize(14);
            info.setPadding(0, 6, 0, 0);
            scheda.addView(info);

            TextView indirizzo = new TextView(this);
            indirizzo.setText(c[5]);
            indirizzo.setTextColor(Color.DKGRAY);
            scheda.addView(indirizzo);

            TextView contatti = new TextView(this);
            contatti.setText("Tel: " + c[6] + "\nEmail: " + c[7] +
                "\nSito: " + c[8]);
            contatti.setTextColor(Color.DKGRAY);
            contatti.setTextSize(13);
            contatti.setPadding(0, 6, 0, 0);
            scheda.addView(contatti);

            LinearLayout.LayoutParams margine = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            margine.setMargins(0, 0, 0, 12);
            risultati.addView(scheda, margine);
        }

        if (trovati == 0) {
            TextView vuoto = new TextView(this);
            vuoto.setText("Nessun corso trovato. Prova a cambiare i filtri.");
            vuoto.setTextColor(blu);
            vuoto.setPadding(10, 20, 10, 20);
            risultati.addView(vuoto);
        }
    }
}
