
package it.trovacorsi.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import android.text.TextWatcher;
import android.text.Editable;
import android.content.Intent;
import android.net.Uri;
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
    int verde = Color.rgb(85, 125, 95);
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
        pagina.addView(descrizione);

        cerca = new EditText(this);
        cerca.setHint("Cerca corso o comune");
        cerca.setSingleLine(true);
        pagina.addView(cerca);

        pagina.addView(etichetta("Provincia"));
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

        pagina.addView(etichetta("Età"));
        eta = new EditText(this);
        eta.setHint("Età del bambino (6-18)");
        eta.setInputType(2);
        eta.setSingleLine(true);
        pagina.addView(eta);

        pagina.addView(etichetta("CORSI DISPONIBILI"));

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
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                aggiorna();
            }
            public void afterTextChanged(Editable e) {}
        };
        cerca.addTextChangedListener(watcher);
        eta.addTextChangedListener(watcher);

        AdapterView.OnItemSelectedListener listener =
            new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                    aggiorna();
                }
                public void onNothingSelected(AdapterView<?> p) {}
            };

        provincia.setOnItemSelectedListener(listener);
        attivita.setOnItemSelectedListener(listener);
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
                String[] c = riga.split(",", -1);
                if (c.length >= 11) corsi.add(c);
            }
            r.close();
        } catch (Exception e) {
            Toast.makeText(this, "Errore nella lettura dei corsi",
                Toast.LENGTH_LONG).show();
        }
    }

    void apri(String indirizzo) {
        try {
            if (indirizzo == null || indirizzo.trim().isEmpty() ||
                indirizzo.equalsIgnoreCase("non disponibile") ||
                indirizzo.equals("-")) return;

            if (!indirizzo.startsWith("http://") &&
                !indirizzo.startsWith("https://")) {
                indirizzo = "https://" + indirizzo;
            }
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(indirizzo)));
        } catch (Exception e) {
            Toast.makeText(this, "Impossibile aprire il collegamento",
                Toast.LENGTH_SHORT).show();
        }
    }

    void aggiorna() {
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
            if (!prov.equals("Tutte le province") &&
                !c[0].trim().equalsIgnoreCase(prov)) continue;

            if (!tipo.equals("Tutte le attività") &&
                !c[3].toLowerCase(Locale.ITALIAN).contains(
                    tipo.toLowerCase(Locale.ITALIAN))) continue;

            String tutto = (c[2] + " " + c[1] + " " + c[3])
                .toLowerCase(Locale.ITALIAN);
            if (!tutto.contains(testo)) continue;

            if (etaScelta >= 0 &&
                !c[4].contains(String.valueOf(etaScelta))) continue;

            trovati++;

            LinearLayout scheda = new LinearLayout(this);
            scheda.setOrientation(LinearLayout.VERTICAL);
            scheda.setPadding(16, 14, 16, 14);
            scheda.setBackgroundColor(Color.WHITE);

            TextView nome = new TextView(this);
            nome.setText(c[2].trim());
            nome.setTextSize(18);
            nome.setTypeface(null, 1);
            nome.setTextColor(blu);
            scheda.addView(nome);

            aggiungiTesto(scheda, c[3] + " · " + c[1] + " · " + c[4]);
            aggiungiTesto(scheda, "Indirizzo: " + c[5]);

            aggiungiLink(scheda, "☎ Telefono: " + c[6], () -> {
                String numero = c[6].trim().replace(" ", "");
                if (!numero.isEmpty() && !numero.equals("-")) {
                    startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + numero)));
                }
            });

            aggiungiLink(scheda, "✉ Email: " + c[7], () -> {
                String email = c[7].trim();
                if (email.contains("@")) {
                    Intent i = new Intent(Intent.ACTION_SENDTO,
                        Uri.parse("mailto:" + email));
                    startActivity(i);
                }
            });

            aggiungiLink(scheda, "🌐 VISITA IL SITO WEB", () -> apri(c[8]));

            LinearLayout.LayoutParams margine = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            margine.setMargins(0, 0, 0, 12);
            risultati.addView(scheda, margine);
        }

        if (trovati == 0) {
            aggiungiTesto(risultati, "Nessun corso trovato. Modifica i filtri.");
        }
    }

    void aggiungiTesto(LinearLayout layout, String testo) {
        TextView t = new TextView(this);
        t.setText(testo);
        t.setTextColor(blu);
        t.setTextSize(14);
        t.setPadding(0, 6, 0, 4);
        layout.addView(t);
    }

    void aggiungiLink(LinearLayout layout, String testo, Runnable azione) {
        TextView t = new TextView(this);
        t.setText(testo);
        t.setTextColor(verde);
        t.setTextSize(14);
        t.setPadding(0, 8, 0, 5);
        t.setPaintFlags(t.getPaintFlags() | 8);
        t.setOnClickListener(v -> azione.run());
        layout.addView(t);
    }
}
