package com.loto590.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private static final int CODE_IMAGE = 4021;
    private static final String AVERTISSEMENT =
            "Le loto est un jeu de hasard : chaque tirage est indépendant des précédents. "
                    + "Ces statistiques sont données à titre d'information et ne garantissent aucun gain. "
                    + "Jouez avec modération.";
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private Stockage st;
    private final List<Stockage.Tirage> tirages = new ArrayList<>();
    private final List<Stockage.Analyse> analyses = new ArrayList<>();
    private final Random hasard = new Random();

    private final ScrollView[] pages = new ScrollView[4];
    private final View[] barres = new View[4];
    private final TextView[] noms = new TextView[4];

    // Onglet Tirages
    private final EditText[] saisie = new EditText[5];
    private TextView champDate;
    private String dateChoisie = "";
    private LinearLayout blocImport;
    private EditText zoneImport;
    private LinearLayout listeTirages;

    // Onglet Grille
    private LinearLayout grilleVue;
    private LinearLayout detailVue;

    // Onglet Analyse
    private final EditText[][] calc = new EditText[2][5];
    private LinearLayout rangeeCalc0;
    private LinearLayout capRes;
    private LinearLayout calcRes;
    private TextView boutonEnreg;
    private LinearLayout histoVue;
    private LinearLayout verifVue;
    private LinearLayout statsVue;
    private final List<Stockage.Partie> derniere = new ArrayList<>();
    private List<Formule.Bloc> blocsCapture = new ArrayList<>();
    private String nomCourant = "";
    private boolean muet = false;

    // Onglet Combinaisons
    private String mode = "eq";
    private final String[] cles = {"eq", "hot", "late", "rnd", "m90"};
    private final String[] libelles = {"Équilibrée", "Numéros fréquents", "Numéros en retard", "Au hasard",
            "Stratégie « moins 90 »"};
    private final TextView[] styles = new TextView[5];
    private TextView boutonCombi;
    private LinearLayout resultatCombi;

    // ------------------------------------------------------------------
    // Démarrage
    // ------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Ui.VERT_F);
        st = new Stockage(this);
        tirages.addAll(st.tirages());
        analyses.addAll(st.analyses());

        LinearLayout racine = Ui.colonne(this);
        racine.setBackgroundColor(Ui.FOND);

        LinearLayout entete = Ui.colonne(this);
        entete.setBackgroundColor(Ui.VERT_F);
        entete.setPadding(dp(18), dp(16), dp(18), dp(12));
        entete.addView(Ui.serif(this, "Chargeur", 25, Ui.BLANC));
        TextView sous = Ui.txt(this, "Loto 5/90 · Analyse des tirages", 13, Ui.BLANC, false);
        sous.setAlpha(0.8f);
        entete.addView(sous);
        racine.addView(entete, new LinearLayout.LayoutParams(MATCH, WRAP));
        View or = new View(this);
        or.setBackgroundColor(Ui.OR);
        racine.addView(or, new LinearLayout.LayoutParams(MATCH, dp(4)));

        FrameLayout zone = new FrameLayout(this);
        racine.addView(zone, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        pages[0] = page(construireTirages());
        pages[1] = page(construireGrille());
        pages[2] = page(construireAnalyse());
        pages[3] = page(construireCombinaisons());
        for (ScrollView p : pages) {
            zone.addView(p, new FrameLayout.LayoutParams(MATCH, MATCH));
        }

        View trait = new View(this);
        trait.setBackgroundColor(Ui.TRAIT);
        racine.addView(trait, new LinearLayout.LayoutParams(MATCH, Math.max(1, dp(1))));
        racine.addView(barreBas(), new LinearLayout.LayoutParams(MATCH, WRAP));

        setContentView(racine);
        rafraichirTirages();
        montrer(0);
    }

    private int dp(float v) {
        return Ui.dp(this, v);
    }

    private void dire(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private ScrollView page(LinearLayout contenu) {
        contenu.setPadding(dp(16), dp(8), dp(16), dp(24));
        LinearLayout pied = Ui.carte(this);
        ((LinearLayout.LayoutParams) pied.getLayoutParams()).topMargin = dp(26);
        pied.addView(Ui.txt(this, AVERTISSEMENT, 12.5f, Ui.GRIS, false));
        contenu.addView(pied);
        ScrollView sv = new ScrollView(this);
        sv.addView(contenu);
        return sv;
    }

    private LinearLayout barreBas() {
        LinearLayout bas = Ui.ligne(this);
        bas.setBackgroundColor(Ui.BLANC);
        String[] t = {"Tirages", "Grille", "Analyse", "Combinaisons"};
        for (int i = 0; i < 4; i++) {
            final int k = i;
            LinearLayout c = Ui.colonne(this);
            View barre = new View(this);
            barre.setBackgroundColor(Color.TRANSPARENT);
            c.addView(barre, new LinearLayout.LayoutParams(MATCH, dp(3)));
            TextView n = Ui.txt(this, t[i], 13.5f, Ui.GRIS, false);
            n.setGravity(Gravity.CENTER);
            n.setPadding(0, dp(12), 0, dp(12));
            c.addView(n, new LinearLayout.LayoutParams(MATCH, WRAP));
            c.setClickable(true);
            c.setOnClickListener(v -> montrer(k));
            bas.addView(c, new LinearLayout.LayoutParams(0, WRAP, 1f));
            barres[i] = barre;
            noms[i] = n;
        }
        return bas;
    }

    private void montrer(int k) {
        for (int i = 0; i < 4; i++) {
            pages[i].setVisibility(i == k ? View.VISIBLE : View.GONE);
            barres[i].setBackgroundColor(i == k ? Ui.OR : Color.TRANSPARENT);
            noms[i].setTextColor(i == k ? Ui.VERT_F : Ui.GRIS);
            noms[i].setTypeface(Typeface.DEFAULT, i == k ? Typeface.BOLD : Typeface.NORMAL);
        }
        if (k == 1) {
            rafraichirGrille();
        }
        if (k == 2) {
            rafraichirStats();
            rafraichirVerif();
        }
        pages[k].scrollTo(0, 0);
    }

    // ------------------------------------------------------------------
    // Cases de saisie (cinq cases rondes)
    // ------------------------------------------------------------------
    private int tailleCase() {
        return (Ui.largeur(this) - dp(32) - dp(32)) / 5;
    }

    private LinearLayout rangeeSaisie(EditText[] ch) {
        LinearLayout r = Ui.ligne(this);
        int taille = tailleCase();
        for (int i = 0; i < 5; i++) {
            EditText e = new EditText(this);
            e.setInputType(InputType.TYPE_CLASS_NUMBER);
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});
            e.setGravity(Gravity.CENTER);
            e.setTypeface(Typeface.SERIF, Typeface.BOLD);
            e.setTextSize(19);
            e.setTextColor(Ui.INK);
            e.setPadding(0, 0, 0, 0);
            e.setBackground(Ui.rond(this, Ui.BLANC, Ui.VERT, 2));
            ch[i] = e;
            r.addView(e, Ui.lp(taille, taille, 0, 0, i < 4 ? dp(8) : 0, 0));
        }
        return r;
    }

    private void brancher(final EditText[] ch, final EditText apres, final boolean pourCalcul) {
        for (int i = 0; i < 5; i++) {
            final int k = i;
            ch[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void onTextChanged(CharSequence s, int a, int b, int c) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (muet) {
                        return;
                    }
                    if (pourCalcul) {
                        nomCourant = "";
                        calcul();
                    }
                    if (s.length() == 2) {
                        EditText n = k < 4 ? ch[k + 1] : apres;
                        if (n != null) {
                            n.requestFocus();
                        }
                    }
                }
            });
        }
    }

    private static int lireEntier(EditText e) {
        String s = e.getText().toString().trim();
        if (s.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException x) {
            return 0;
        }
    }

    private static int[] lireCases(EditText[] ch) {
        int[] a = new int[5];
        for (int i = 0; i < 5; i++) {
            a[i] = lireEntier(ch[i]);
        }
        return a;
    }

    private void deuxTouches(final TextView t, final String libelle, final Runnable action) {
        t.setOnClickListener(new View.OnClickListener() {
            private boolean arme = false;

            @Override
            public void onClick(View v) {
                if (arme) {
                    action.run();
                    return;
                }
                arme = true;
                t.setText("Confirmer");
                t.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        arme = false;
                        t.setText(libelle);
                    }
                }, 3000);
            }
        });
    }

    private static String jolieDate(String d) {
        if (d == null || d.length() != 10) {
            return "";
        }
        return d.substring(8, 10) + "/" + d.substring(5, 7) + "/" + d.substring(0, 4);
    }

    private static String texteNumeros(int[] n) {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n.length; i++) {
            if (i > 0) {
                s.append(" - ");
            }
            s.append(Formule.deux(n[i]));
        }
        return s.toString();
    }

    private List<int[]> triesN() {
        List<int[]> l = new ArrayList<>();
        for (Stockage.Tirage t : tirages) {
            l.add(t.n);
        }
        return l;
    }

    // ------------------------------------------------------------------
    // Onglet Tirages
    // ------------------------------------------------------------------
    private LinearLayout construireTirages() {
        LinearLayout c = Ui.colonne(this);
        c.addView(Ui.titre(this, "Nouveau tirage"));
        c.addView(Ui.note(this, "Saisissez les boules dans l'ordre de sortie, du 1er au 5e poteau."));
        c.addView(rangeeSaisie(saisie));
        brancher(saisie, null, false);

        LinearLayout pos = Ui.ligne(this);
        String[] ps = {"1er", "2e", "3e", "4e", "5e"};
        for (int i = 0; i < 5; i++) {
            TextView t = Ui.txt(this, ps[i], 12, Ui.GRIS, false);
            t.setGravity(Gravity.CENTER);
            pos.addView(t, Ui.lp(tailleCase(), WRAP, 0, dp(4), i < 4 ? dp(8) : 0, 0));
        }
        c.addView(pos);

        c.addView(Ui.note(this, "Date du tirage (facultatif)"));
        LinearLayout ld = Ui.ligne(this);
        champDate = Ui.txt(this, "Aucune date", 15, Ui.INK, false);
        champDate.setPadding(dp(12), dp(12), dp(12), dp(12));
        champDate.setBackground(Ui.forme(this, Ui.BLANC, 8, Ui.TRAIT, 1));
        champDate.setClickable(true);
        champDate.setOnClickListener(v -> choisirDate());
        ld.addView(champDate, new LinearLayout.LayoutParams(0, WRAP, 1f));
        ld.addView(Ui.lien(this, "Effacer", Ui.ROUGE, v -> {
            dateChoisie = "";
            champDate.setText("Aucune date");
        }));
        c.addView(ld);
        c.addView(Ui.bouton(this, "Enregistrer le tirage", Ui.VERT, Ui.BLANC, v -> enregistrerTirage()));

        TextView bascule = Ui.txt(this, "Ajouter plusieurs tirages à la fois", 15, Ui.VERT, true);
        bascule.setPadding(0, dp(18), 0, dp(8));
        bascule.setClickable(true);
        bascule.setOnClickListener(v -> blocImport.setVisibility(
                blocImport.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        c.addView(bascule);
        blocImport = Ui.colonne(this);
        blocImport.setVisibility(View.GONE);
        blocImport.addView(Ui.note(this, "Un tirage par ligne, du plus ancien au plus récent. "
                + "Écrivez les numéros dans l'ordre de sortie, séparés par un espace."));
        zoneImport = new EditText(this);
        zoneImport.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        zoneImport.setMinLines(5);
        zoneImport.setGravity(Gravity.TOP);
        zoneImport.setHint("12 45 7 88 23\n3 19 54 61 90");
        zoneImport.setTextColor(Ui.INK);
        zoneImport.setPadding(dp(10), dp(10), dp(10), dp(10));
        zoneImport.setBackground(Ui.forme(this, Ui.BLANC, 8, Ui.TRAIT, 1));
        blocImport.addView(zoneImport, new LinearLayout.LayoutParams(MATCH, WRAP));
        blocImport.addView(Ui.bouton(this, "Importer les tirages", Ui.INK, Ui.BLANC, v -> importer()));
        c.addView(blocImport);

        c.addView(Ui.titre(this, "Derniers tirages"));
        listeTirages = Ui.colonne(this);
        c.addView(listeTirages);
        TextView effacer = Ui.lien(this, "Effacer tout l'historique", Ui.ROUGE, null);
        effacer.setGravity(Gravity.CENTER);
        deuxTouches(effacer, "Effacer tout l'historique", () -> {
            tirages.clear();
            st.sauverTirages(tirages);
            rafraichirTirages();
        });
        c.addView(effacer, Ui.pleine(this, 10, 0));
        return c;
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (vue, a, m, j) -> {
            dateChoisie = String.format(Locale.US, "%04d-%02d-%02d", a, m + 1, j);
            champDate.setText(jolieDate(dateChoisie));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void enregistrerTirage() {
        int[] o = lireCases(saisie);
        if (!Formule.valide(o)) {
            dire("Saisissez 5 numéros différents, entre 1 et 90.");
            return;
        }
        ajouterTirage(o, dateChoisie);
        st.sauverTirages(tirages);
        muet = true;
        for (EditText e : saisie) {
            e.setText("");
        }
        muet = false;
        saisie[0].requestFocus();
        dire("Tirage enregistré.");
        rafraichirTirages();
    }

    private void ajouterTirage(int[] o, String date) {
        Stockage.Tirage t = new Stockage.Tirage();
        t.date = date;
        t.o = o.clone();
        t.n = o.clone();
        Arrays.sort(t.n);
        tirages.add(t);
    }

    private void importer() {
        int ok = 0;
        int mauvais = 0;
        for (String l : zoneImport.getText().toString().split("\n")) {
            if (l.trim().isEmpty()) {
                continue;
            }
            int[] a = Formule.entiers(l);
            if (Formule.valide(a)) {
                ajouterTirage(a, "");
                ok++;
            } else {
                mauvais++;
            }
        }
        st.sauverTirages(tirages);
        zoneImport.setText("");
        rafraichirTirages();
        String m = ok > 0 ? Formule.pluriel(ok, "tirage") + (ok > 1 ? " ajoutés" : " ajouté") : "Aucun tirage ajouté";
        if (mauvais > 0) {
            m += " (" + Formule.pluriel(mauvais, "ligne") + (mauvais > 1 ? " ignorées" : " ignorée") + ").";
        } else {
            m += ".";
        }
        dire(m);
    }

    private void rafraichirTirages() {
        listeTirages.removeAllViews();
        if (tirages.isEmpty()) {
            listeTirages.addView(Ui.note(this, "Aucun tirage pour le moment. Saisissez le premier ci-dessus."));
            return;
        }
        for (int i = tirages.size() - 1; i >= Math.max(0, tirages.size() - 50); i--) {
            final int idx = i;
            Stockage.Tirage t = tirages.get(i);
            LinearLayout r = Ui.ligne(this);
            r.setPadding(0, dp(9), 0, dp(9));
            String quand = t.date.isEmpty() ? "Tirage " + (i + 1) : jolieDate(t.date);
            r.addView(Ui.txt(this, quand, 12.5f, Ui.GRIS, false), new LinearLayout.LayoutParams(dp(74), WRAP));
            r.addView(Ui.rangeeBoules(this, t.o != null ? t.o : t.n, 30, 13), new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView x = Ui.lien(this, "Retirer", Ui.ROUGE, null);
            deuxTouches(x, "Retirer", () -> {
                tirages.remove(idx);
                st.sauverTirages(tirages);
                rafraichirTirages();
            });
            r.addView(x);
            listeTirages.addView(r);
            View trait = new View(this);
            trait.setBackgroundColor(Ui.TRAIT);
            listeTirages.addView(trait, new LinearLayout.LayoutParams(MATCH, Math.max(1, dp(1))));
        }
        if (tirages.size() > 50) {
            listeTirages.addView(Ui.note(this, "Les 50 derniers tirages sont affichés."));
        }
    }

    // ------------------------------------------------------------------
    // Onglet Grille
    // ------------------------------------------------------------------
    private LinearLayout construireGrille() {
        LinearLayout c = Ui.colonne(this);
        c.addView(Ui.titre(this, "Grille des numéros"));
        c.addView(Ui.note(this, "Plus la case est foncée, plus le numéro est sorti. "
                + "Un contour doré signale un numéro absent depuis longtemps."));
        grilleVue = Ui.colonne(this);
        c.addView(grilleVue);
        detailVue = Ui.ligne(this);
        detailVue.setBackground(Ui.forme(this, Ui.MENTHE, 10, 0, 0));
        detailVue.setPadding(dp(12), dp(12), dp(12), dp(12));
        c.addView(detailVue, Ui.pleine(this, 14, 0));
        montrerDetail(0);
        return c;
    }

    private static int melange(float k) {
        int r = Math.round(230 + (10 - 230) * k);
        int g = Math.round(240 + (76 - 240) * k);
        int b = Math.round(235 + (62 - 235) * k);
        return Color.rgb(r, g, b);
    }

    private void rafraichirGrille() {
        grilleVue.removeAllViews();
        Formule.Stats s = Formule.stats(triesN());
        int max = 1;
        for (int n = 1; n <= 90; n++) {
            max = Math.max(max, s.f[n]);
        }
        List<Integer> tard = Formule.classer(s, true, false, 10);
        int cote = (Ui.largeur(this) - dp(32) - 9 * dp(3)) / 10;
        for (int r = 0; r < 9; r++) {
            LinearLayout l = Ui.ligne(this);
            for (int q = 0; q < 10; q++) {
                final int n = r * 10 + q + 1;
                float k = (float) s.f[n] / max;
                TextView t = Ui.txt(this, String.valueOf(n), 12, k > 0.5f ? Ui.BLANC : Ui.INK, true);
                t.setGravity(Gravity.CENTER);
                boolean anneau = tirages.size() >= 10 && tard.contains(n);
                t.setBackground(Ui.forme(this, melange(k), 6, anneau ? Ui.OR : 0, 2.5f));
                t.setClickable(true);
                t.setOnClickListener(v -> montrerDetail(n));
                l.addView(t, Ui.lp(cote, cote, 0, 0, q < 9 ? dp(3) : 0, dp(3)));
            }
            grilleVue.addView(l);
        }
        montrerDetail(0);
    }

    private void montrerDetail(int n) {
        detailVue.removeAllViews();
        if (n == 0) {
            detailVue.addView(Ui.txt(this, "Touchez un numéro pour voir son détail.", 14, Ui.INK, false));
            return;
        }
        Formule.Stats s = Formule.stats(triesN());
        detailVue.addView(Ui.boule(this, n, 36, 15), Ui.lp(dp(36), dp(36), 0, 0, dp(12), 0));
        LinearLayout col = Ui.colonne(this);
        col.addView(Ui.txt(this, "Numéro " + n, 14, Ui.INK, true));
        if (tirages.isEmpty()) {
            col.addView(Ui.txt(this, "Aucun tirage enregistré.", 14, Ui.INK, false));
        } else {
            col.addView(Ui.txt(this, "Sorti " + s.f[n] + " fois sur " + Formule.pluriel(s.total, "tirage"), 14, Ui.INK, false));
            int g = s.ecart(n);
            col.addView(Ui.txt(this, g > 0 ? "Absent depuis " + Formule.pluriel(g, "tirage") : "Sorti au dernier tirage",
                    14, Ui.INK, false));
        }
        detailVue.addView(col);
    }

    // ------------------------------------------------------------------
    // Onglet Analyse
    // ------------------------------------------------------------------
    private TextView etiquetteLigne(String s) {
        TextView t = Ui.txt(this, s, 13.5f, Ui.GRIS, true);
        t.setLayoutParams(Ui.pleine(this, 14, 6));
        return t;
    }

    private LinearLayout construireAnalyse() {
        LinearLayout c = Ui.colonne(this);
        c.addView(Ui.titre(this, "Calculateur"));
        c.addView(Ui.note(this, "Saisissez un ou deux tirages, dans l'ordre de sortie. "
                + "Pour les numéros de 1 à 9, tapez 05, 07, etc. Les résultats s'affichent aussitôt."));
        c.addView(Ui.bouton(this, "Lire une capture d'écran", Ui.INK, Ui.BLANC, v -> choisirCapture()));
        c.addView(Ui.note(this, "Choisissez une capture : les numéros sont recopiés dans les cases "
                + "(Gagnants dans le tirage 1, Machine dans le tirage 2). Vérifiez-les avant de continuer."));
        capRes = Ui.colonne(this);
        c.addView(capRes);

        c.addView(etiquetteLigne("Tirage 1"));
        rangeeCalc0 = rangeeSaisie(calc[0]);
        c.addView(rangeeCalc0);
        c.addView(etiquetteLigne("Tirage 2"));
        c.addView(rangeeSaisie(calc[1]));
        brancher(calc[0], calc[1][0], true);
        brancher(calc[1], null, true);

        calcRes = Ui.colonne(this);
        c.addView(calcRes);
        boutonEnreg = Ui.bouton(this, "Enregistrer l'analyse", Ui.VERT, Ui.BLANC, v -> enregistrerAnalyse());
        boutonEnreg.setVisibility(View.GONE);
        c.addView(boutonEnreg);
        TextView eff = Ui.lien(this, "Effacer les numéros", Ui.ROUGE, v -> effacerCalcul());
        eff.setGravity(Gravity.CENTER);
        c.addView(eff, Ui.pleine(this, 8, 0));

        histoVue = Ui.colonne(this);
        c.addView(histoVue);
        verifVue = Ui.colonne(this);
        c.addView(verifVue);
        statsVue = Ui.colonne(this);
        c.addView(statsVue);
        calcul();
        rafraichirHistoAnalyses();
        return c;
    }

    private void mettre(int k, List<Integer> nums) {
        muet = true;
        for (int i = 0; i < 5; i++) {
            calc[k][i].setText(i < nums.size() ? Formule.deux(nums.get(i)) : "");
        }
        muet = false;
    }

    private void effacerCalcul() {
        muet = true;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 5; i++) {
                calc[k][i].setText("");
            }
        }
        muet = false;
        nomCourant = "";
        calcul();
    }

    private void calcul() {
        calcRes.removeAllViews();
        derniere.clear();
        for (int k = 0; k < 2; k++) {
            int[] a = lireCases(calc[k]);
            int remplis = 0;
            for (int x : a) {
                if (x != 0) {
                    remplis++;
                }
            }
            if (remplis < 5) {
                continue;
            }
            LinearLayout bloc = Ui.carte(this);
            bloc.addView(Ui.serif(this, "Tirage " + (k + 1), 16, Ui.INK));
            if (!Formule.valide(a)) {
                bloc.addView(Ui.note(this, "Saisissez 5 numéros différents, entre 1 et 90."));
            } else {
                List<Integer> r = Formule.calculer(a);
                Stockage.Partie p = new Stockage.Partie();
                p.k = k;
                p.n = a;
                p.r = r;
                derniere.add(p);
                if (r.isEmpty()) {
                    bloc.addView(Ui.note(this, "Aucun numéro à jouer pour ce tirage."));
                } else {
                    bloc.addView(Ui.serif(this, Formule.etiquette(r.size()), 15, Ui.VERT));
                    bloc.addView(r.size() > 5 ? Ui.boules(this, r, 36, 15) : Ui.boules(this, r, 52, 21));
                }
            }
            calcRes.addView(bloc);
        }
        if (calcRes.getChildCount() == 0) {
            calcRes.addView(Ui.note(this, "Les résultats s'affichent ici."));
        }
        boutonEnreg.setVisibility(derniere.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void enregistrerAnalyse() {
        if (derniere.isEmpty()) {
            return;
        }
        Stockage.Analyse a = new Stockage.Analyse();
        a.t = System.currentTimeMillis();
        a.nom = nomCourant;
        a.a.addAll(derniere);
        analyses.add(0, a);
        while (analyses.size() > 200) {
            analyses.remove(analyses.size() - 1);
        }
        st.sauverAnalyses(analyses);
        rafraichirHistoAnalyses();
        dire("Analyse enregistrée.");
    }

    private LinearLayout corpsAnalyse(Stockage.Analyse e) {
        LinearLayout col = Ui.colonne(this);
        for (Stockage.Partie p : e.a) {
            String nom = !e.nom.isEmpty() ? (p.k == 1 ? "Machine" : "Gagnants") : "Tirage " + (p.k + 1);
            TextView l = Ui.txt(this, nom + " : " + texteNumeros(p.n), 13.5f, Ui.GRIS, false);
            l.setLayoutParams(Ui.pleine(this, 6, 0));
            col.addView(l);
            if (p.r == null) {
                col.addView(Ui.note(this, "Numéros incomplets : recopiez-les dans les cases pour les corriger."));
            } else if (p.r.isEmpty()) {
                col.addView(Ui.note(this, "Aucun numéro à jouer."));
            } else {
                col.addView(Ui.serif(this, Formule.etiquette(p.r.size()), 15, Ui.VERT));
                col.addView(Ui.boules(this, p.r, 30, 13));
            }
        }
        return col;
    }

    private void rafraichirHistoAnalyses() {
        histoVue.removeAllViews();
        histoVue.addView(Ui.titre(this, "Historique des analyses"));
        if (analyses.isEmpty()) {
            histoVue.addView(Ui.note(this, "Aucune analyse enregistrée pour le moment. "
                    + "Après un calcul, touchez « Enregistrer l'analyse »."));
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE);
        for (int i = 0; i < Math.min(50, analyses.size()); i++) {
            final int idx = i;
            Stockage.Analyse e = analyses.get(i);
            LinearLayout carte = Ui.carte(this);
            LinearLayout tete = Ui.ligne(this);
            tete.addView(Ui.serif(this, e.nom.isEmpty() ? "Analyse" : e.nom, 16, Ui.INK));
            TextView quand = Ui.txt(this, fmt.format(new Date(e.t)), 12.5f, Ui.GRIS, false);
            quand.setPadding(dp(8), 0, 0, 0);
            tete.addView(quand, new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView sup = Ui.lien(this, "Supprimer", Ui.ROUGE, null);
            deuxTouches(sup, "Supprimer", () -> {
                analyses.remove(idx);
                st.sauverAnalyses(analyses);
                rafraichirHistoAnalyses();
            });
            tete.addView(sup);
            carte.addView(tete);
            carte.addView(corpsAnalyse(e));
            histoVue.addView(carte);
        }
        if (analyses.size() > 50) {
            histoVue.addView(Ui.note(this, "Les 50 dernières analyses sont affichées."));
        }
    }

    // ---- Lecture d'une capture d'écran ----
    private void choisirCapture() {
        Intent choix = new Intent(Intent.ACTION_GET_CONTENT);
        choix.setType("image/*");
        startActivityForResult(Intent.createChooser(choix, "Choisir une capture"), CODE_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CODE_IMAGE || resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        try {
            InputImage image = InputImage.fromFilePath(this, data.getData());
            TextRecognizer lecteur = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            lecteur.process(image)
                    .addOnSuccessListener(resultat -> traiterTexte(resultat.getText()))
                    .addOnFailureListener(e -> echecLecture());
        } catch (Exception e) {
            echecLecture();
        }
    }

    private void echecLecture() {
        dire("La lecture de la capture a échoué. Saisissez les numéros à la main.");
    }

    private void traiterTexte(String texte) {
        capRes.removeAllViews();
        List<Formule.Bloc> bl = Formule.lireBlocs(texte);
        if (bl.size() == 1) {
            remplir(bl.get(0));
            return;
        }
        if (bl.size() > 1) {
            blocsCapture = bl;
            afficherResultatsCapture();
            return;
        }
        List<Integer> v = Formule.nombres(texte);
        if (v.size() < 5) {
            dire("Les 5 numéros n'ont pas pu être lus. Saisissez-les à la main.");
            return;
        }
        int k0 = 0;
        for (int k = 0; k < 2; k++) {
            boolean vide = true;
            for (EditText e : calc[k]) {
                if (e.getText().length() > 0) {
                    vide = false;
                }
            }
            if (vide) {
                k0 = k;
                break;
            }
        }
        mettre(k0, v.subList(0, 5));
        if (v.size() >= 10 && k0 == 0) {
            mettre(1, v.subList(5, 10));
        }
        calcul();
        dire(v.size() == 5 || v.size() == 10 ? "Numéros recopiés. Vérifiez-les avant de continuer."
                : "Plusieurs numéros ont été lus : vérifiez les cases.");
    }

    private void remplir(Formule.Bloc b) {
        mettre(0, b.g);
        if (!b.m.isEmpty()) {
            mettre(1, b.m);
        }
        nomCourant = b.nom.matches("Tirage \\d+") ? "" : b.nom;
        calcul();
        boolean complet = b.g.size() == 5 && (b.m.isEmpty() || b.m.size() == 5);
        dire(complet ? "Numéros recopiés. Vérifiez-les avant de continuer."
                : "Certains numéros n'ont pas été lus : complétez les cases.");
    }

    private Stockage.Analyse blocEntree(Formule.Bloc b) {
        Stockage.Analyse e = new Stockage.Analyse();
        e.nom = b.nom;
        ajouterPartie(e, 0, b.g);
        ajouterPartie(e, 1, b.m);
        return e;
    }

    private void ajouterPartie(Stockage.Analyse e, int k, List<Integer> l) {
        if (l.isEmpty()) {
            return;
        }
        Stockage.Partie p = new Stockage.Partie();
        p.k = k;
        p.n = new int[l.size()];
        for (int i = 0; i < p.n.length; i++) {
            p.n[i] = l.get(i);
        }
        p.r = (p.n.length == 5 && Formule.valide(p.n)) ? Formule.calculer(p.n) : null;
        e.a.add(p);
    }

    private void afficherResultatsCapture() {
        capRes.removeAllViews();
        capRes.addView(Ui.titre(this, "Résultats de la capture"));
        final List<Stockage.Analyse> liste = new ArrayList<>();
        for (int i = 0; i < blocsCapture.size(); i++) {
            final Formule.Bloc b = blocsCapture.get(i);
            Stockage.Analyse e = blocEntree(b);
            liste.add(e);
            LinearLayout carte = Ui.carte(this);
            LinearLayout tete = Ui.ligne(this);
            tete.addView(Ui.serif(this, b.nom, 16, Ui.INK), new LinearLayout.LayoutParams(0, WRAP, 1f));
            tete.addView(Ui.lien(this, "Recopier dans les cases", Ui.VERT, v -> {
                remplir(b);
                pages[2].smoothScrollTo(0, Math.max(0, rangeeCalc0.getTop() - dp(40)));
            }));
            carte.addView(tete);
            carte.addView(corpsAnalyse(e));
            capRes.addView(carte);
        }
        final TextView tout = Ui.bouton(this, "Enregistrer toutes les analyses", Ui.VERT, Ui.BLANC, null);
        tout.setOnClickListener(v -> {
            List<Stockage.Analyse> aEnr = new ArrayList<>();
            for (Stockage.Analyse e : liste) {
                Stockage.Analyse x = new Stockage.Analyse();
                x.t = System.currentTimeMillis();
                x.nom = e.nom;
                for (Stockage.Partie p : e.a) {
                    if (p.r != null) {
                        x.a.add(p);
                    }
                }
                if (!x.a.isEmpty()) {
                    aEnr.add(x);
                }
            }
            if (aEnr.isEmpty()) {
                return;
            }
            for (int i = aEnr.size() - 1; i >= 0; i--) {
                analyses.add(0, aEnr.get(i));
            }
            while (analyses.size() > 200) {
                analyses.remove(analyses.size() - 1);
            }
            st.sauverAnalyses(analyses);
            rafraichirHistoAnalyses();
            tout.setText("Analyses enregistrées");
            tout.setClickable(false);
            tout.setOnClickListener(null);
            dire(Formule.pluriel(aEnr.size(), "analyse") + (aEnr.size() > 1 ? " enregistrées." : " enregistrée."));
        });
        capRes.addView(tout);
    }

    // ---- Vérification et statistiques ----
    private void rafraichirVerif() {
        verifVue.removeAllViews();
        verifVue.addView(Ui.titre(this, "Vérification sur vos tirages"));
        if (tirages.size() < 2) {
            verifVue.addView(Ui.note(this, "Enregistrez au moins deux tirages pour mesurer cette stratégie."));
            return;
        }
        int[] v = Formule.verification(triesN());
        String pc = v[1] > 0 ? String.valueOf(Math.round(v[2] * 1000.0 / v[1]) / 10.0).replace('.', ',') : "0";
        String t = "Sur " + Formule.pluriel(tirages.size(), "tirage") + " enregistré" + (tirages.size() > 1 ? "s" : "")
                + ", la stratégie a proposé des numéros pour " + Formule.pluriel(v[0], "tirage")
                + ", soit " + Formule.pluriel(v[1], "numéro") + " au total. "
                + Formule.pluriel(v[2], "numéro") + (v[2] > 1 ? " sont sortis" : " est sorti")
                + " au tirage suivant : " + pc + " %.";
        TextView tv = Ui.txt(this, t, 15, Ui.INK, false);
        tv.setLayoutParams(Ui.pleine(this, 4, 6));
        verifVue.addView(tv);
        verifVue.addView(Ui.note(this, "Pour comparaison, le hasard seul donne environ 5,6 %. "
                + "Le résultat n'est fiable qu'à partir d'une centaine de tirages."));
    }

    private void ligneNumeros(LinearLayout parent, List<Integer> nums, String texte) {
        LinearLayout r = Ui.ligne(this);
        r.setPadding(0, dp(4), 0, dp(4));
        for (int n : nums) {
            r.addView(Ui.boule(this, n, 30, 13));
        }
        TextView t = Ui.txt(this, texte, 13.5f, Ui.GRIS, false);
        t.setPadding(dp(4), 0, 0, 0);
        r.addView(t);
        parent.addView(r);
    }

    private static String ecartTexte(int g) {
        return g > 0 ? "absent depuis " + Formule.pluriel(g, "tirage") : "sorti au dernier tirage";
    }

    private void barre(LinearLayout parent, String gauche, int pct, String droite) {
        LinearLayout t = Ui.ligne(this);
        TextView a = Ui.txt(this, gauche + " " + pct + " %", 13.5f, Ui.INK, false);
        TextView b = Ui.txt(this, droite + " " + (100 - pct) + " %", 13.5f, Ui.INK, false);
        b.setGravity(Gravity.END);
        t.addView(a, new LinearLayout.LayoutParams(0, WRAP, 1f));
        t.addView(b, new LinearLayout.LayoutParams(0, WRAP, 1f));
        parent.addView(t, Ui.pleine(this, 10, 4));
        LinearLayout fond = Ui.ligne(this);
        fond.setBackgroundColor(Ui.OR);
        View vert = new View(this);
        vert.setBackgroundColor(Ui.VERT);
        fond.addView(vert, new LinearLayout.LayoutParams(0, MATCH, Math.max(0.001f, pct)));
        fond.addView(new View(this), new LinearLayout.LayoutParams(0, MATCH, Math.max(0.001f, 100 - pct)));
        parent.addView(fond, new LinearLayout.LayoutParams(MATCH, dp(10)));
    }

    private void rafraichirStats() {
        statsVue.removeAllViews();
        if (tirages.isEmpty()) {
            statsVue.addView(Ui.titre(this, "Analyse"));
            statsVue.addView(Ui.note(this, "Enregistrez des tirages pour voir les statistiques."));
            return;
        }
        Formule.Stats s = Formule.stats(triesN());
        statsVue.addView(Ui.titre(this, "Numéros les plus sortis"));
        statsVue.addView(Ui.note(this, "Sur " + Formule.pluriel(s.total, "tirage") + " enregistré"
                + (s.total > 1 ? "s" : "") + "."));
        for (int n : Formule.classer(s, false, false, 5)) {
            ligneNumeros(statsVue, Arrays.asList(n), s.f[n] + (s.f[n] > 1 ? " sorties" : " sortie"));
        }
        statsVue.addView(Ui.titre(this, "Numéros les moins sortis"));
        for (int n : Formule.classer(s, false, true, 5)) {
            ligneNumeros(statsVue, Arrays.asList(n), s.f[n] + (s.f[n] > 1 ? " sorties" : " sortie"));
        }
        statsVue.addView(Ui.titre(this, "Numéros en retard"));
        for (int n : Formule.classer(s, true, false, 5)) {
            ligneNumeros(statsVue, Arrays.asList(n), ecartTexte(s.ecart(n)));
        }
        statsVue.addView(Ui.titre(this, "Paires fréquentes"));
        for (int[] p : Formule.pairesFrequentes(s, 5)) {
            ligneNumeros(statsVue, Arrays.asList(p[0], p[1]), p[2] + " fois ensemble");
        }
        statsVue.addView(Ui.titre(this, "Répartition"));
        int tot = s.total * 5;
        barre(statsVue, "Impairs", (int) Math.round(s.impairs * 100.0 / tot), "Pairs");
        barre(statsVue, "Petits (1 à 45)", (int) Math.round(s.petits * 100.0 / tot), "Grands (46 à 90)");
        statsVue.addView(Ui.note(this, "Somme moyenne d'un tirage : " + Math.round((double) s.somme / s.total)));
    }

    // ------------------------------------------------------------------
    // Onglet Combinaisons
    // ------------------------------------------------------------------
    private LinearLayout construireCombinaisons() {
        LinearLayout c = Ui.colonne(this);
        c.addView(Ui.titre(this, "Combinaisons"));
        c.addView(Ui.note(this, "Choisissez un style, puis demandez une proposition."));
        for (int i = 0; i < 5; i++) {
            final int k = i;
            TextView t = Ui.txt(this, libelles[i], 14, Ui.INK, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(6), dp(12), dp(6), dp(12));
            t.setClickable(true);
            t.setOnClickListener(v -> {
                mode = cles[k];
                majStyles();
            });
            styles[i] = t;
        }
        LinearLayout l1 = Ui.ligne(this);
        l1.addView(styles[0], Ui.lp(0, WRAP, 0, 0, dp(4), dp(8)));
        ((LinearLayout.LayoutParams) styles[0].getLayoutParams()).weight = 1f;
        l1.addView(styles[1], Ui.lp(0, WRAP, dp(4), 0, 0, dp(8)));
        ((LinearLayout.LayoutParams) styles[1].getLayoutParams()).weight = 1f;
        c.addView(l1, Ui.pleine(this, 6, 0));
        LinearLayout l2 = Ui.ligne(this);
        l2.addView(styles[2], Ui.lp(0, WRAP, 0, 0, dp(4), dp(8)));
        ((LinearLayout.LayoutParams) styles[2].getLayoutParams()).weight = 1f;
        l2.addView(styles[3], Ui.lp(0, WRAP, dp(4), 0, 0, dp(8)));
        ((LinearLayout.LayoutParams) styles[3].getLayoutParams()).weight = 1f;
        c.addView(l2, Ui.pleine(this, 0, 0));
        c.addView(styles[4], Ui.pleine(this, 0, 14));

        boutonCombi = Ui.bouton(this, "Proposer une combinaison", Ui.VERT, Ui.BLANC, v -> proposer());
        c.addView(boutonCombi);
        resultatCombi = Ui.colonne(this);
        resultatCombi.setGravity(Gravity.CENTER_HORIZONTAL);
        c.addView(resultatCombi, Ui.pleine(this, 16, 0));
        resultatCombi.addView(Ui.note(this, "Votre proposition apparaîtra ici."));
        majStyles();
        return c;
    }

    private void majStyles() {
        for (int i = 0; i < 5; i++) {
            boolean actif = cles[i].equals(mode);
            styles[i].setBackground(Ui.forme(this, actif ? Ui.MENTHE : Ui.BLANC, 10, actif ? Ui.VERT : Ui.TRAIT, 2));
            styles[i].setTypeface(Typeface.DEFAULT, actif ? Typeface.BOLD : Typeface.NORMAL);
        }
        boutonCombi.setText("m90".equals(mode) ? "Voir les numéros à jouer" : "Proposer une combinaison");
    }

    private void proposer() {
        resultatCombi.removeAllViews();
        if ("m90".equals(mode)) {
            afficherMoins90();
            return;
        }
        int[] p = Formule.proposer(mode, Formule.stats(triesN()), hasard);
        List<Integer> l = new ArrayList<>();
        for (int x : p) {
            l.add(x);
        }
        LinearLayout b = Ui.centrer(Ui.boules(this, l, 52, 21));
        b.setGravity(Gravity.CENTER_HORIZONTAL);
        resultatCombi.addView(b);
    }

    private void afficherMoins90() {
        Stockage.Tirage t = tirages.isEmpty() ? null : tirages.get(tirages.size() - 1);
        if (t == null || t.o == null) {
            resultatCombi.addView(Ui.note(this, "Enregistrez d'abord le dernier tirage dans l'ordre de sortie "
                    + "pour utiliser cette stratégie."));
            return;
        }
        List<Formule.Paire> ps = Formule.moins90(t.o);
        if (ps.isEmpty()) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < t.o.length; i++) {
                s.append(i > 0 ? " - " : "").append(t.o[i]);
            }
            resultatCombi.addView(Ui.note(this, "Aucune paire « moins 90 » dans le dernier tirage (" + s + ")."));
            return;
        }
        for (Formule.Paire p : ps) {
            LinearLayout l = Ui.ligne(this);
            l.setGravity(Gravity.CENTER);
            l.addView(Ui.boule(this, p.a, 30, 13));
            l.addView(Ui.txt(this, "au " + Formule.position(p.ia) + " poteau, ", 13.5f, Ui.GRIS, false));
            l.addView(Ui.boule(this, p.b, 30, 13));
            l.addView(Ui.txt(this, "au " + Formule.position(p.ib) + " poteau", 13.5f, Ui.GRIS, false));
            resultatCombi.addView(l);
            TextView q = Ui.txt(this, "Numéros à jouer au prochain tirage :", 13.5f, Ui.GRIS, false);
            q.setGravity(Gravity.CENTER);
            resultatCombi.addView(q, Ui.pleine(this, 6, 0));
            LinearLayout b = Ui.centrer(Ui.boules(this, p.jouer, 52, 21));
            b.setGravity(Gravity.CENTER_HORIZONTAL);
            resultatCombi.addView(b);
        }
    }
}
