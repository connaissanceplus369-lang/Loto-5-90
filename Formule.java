package com.loto590.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tous les calculs de l'application. Aucune dépendance Android. */
public final class Formule {

    private Formule() { }

    /** Après 90 on revient à 1, avant 1 on revient à 90. */
    public static int tour(int t) {
        return t > 90 ? t - 90 : (t < 1 ? t + 90 : t);
    }

    public static boolean contient(int[] d, int x) {
        for (int v : d) {
            if (v == x) {
                return true;
            }
        }
        return false;
    }

    /** Cinq numéros différents, entre 1 et 90. */
    public static boolean valide(int[] a) {
        if (a == null || a.length != 5) {
            return false;
        }
        boolean[] vu = new boolean[91];
        for (int x : a) {
            if (x < 1 || x > 90 || vu[x]) {
                return false;
            }
            vu[x] = true;
        }
        return true;
    }

    public static String etiquette(int n) {
        return n == 1 ? "Banca" : (n == 2 ? "2 touches" : n + " numéros");
    }

    public static String pluriel(int n, String mot) {
        return n + " " + mot + (n > 1 ? "s" : "");
    }

    public static String deux(int n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }

    public static String position(int i) {
        return i == 0 ? "1er" : (i + 1) + "e";
    }

    // ------------------------------------------------------------------
    // La formule : A + B donne C (avec +1, -1 ou sans écart), puis on fait
    // l'inverse B - A avec le même signe. Le « moins 90 » joue les deux numéros.
    // ------------------------------------------------------------------
    public static List<Integer> calculer(int[] d) {
        int[] v = d.clone();
        Arrays.sort(v);
        TreeSet<Integer> r = new TreeSet<>();
        int[] ecarts = {0, 1, -1};
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                int a = v[i];
                int b = v[j];
                int s = a + b;
                int q = b - a;
                for (int e : ecarts) {
                    if (s <= 90) {
                        int c = tour(s + e);
                        if (contient(d, c) && c != a && c != b) {
                            r.add(tour(q + e));
                        }
                        if (s < 90) {
                            c = tour(90 - s + e);
                            if (contient(d, c) && c != a && c != b && c > b) {
                                r.add(tour(q + e));
                                r.add(tour(90 - q + e));
                            }
                        }
                    } else {
                        int c = tour(s - 90 + e);
                        if (contient(d, c) && c != a && c != b) {
                            r.add(tour(q + e));
                            r.add(tour(90 - q + e));
                        }
                    }
                }
            }
        }
        return new ArrayList<>(r);
    }

    // ------------------------------------------------------------------
    // Lecture du texte d'une capture d'écran
    // ------------------------------------------------------------------
    public static final class Bloc {
        public String nom = "";
        public final List<Integer> g = new ArrayList<>();
        public final List<Integer> m = new ArrayList<>();
    }

    private static final Pattern JETON = Pattern.compile("[A-Za-z\\u00C0-\\u00FF]+|\\d+");
    private static final Pattern SIMPLE = Pattern.compile("(?<![\\d:/])\\d{1,2}(?![\\d:/])");
    private static final Pattern ENTIERS = Pattern.compile("\\d+");

    /** Cherche les lignes « Gagnants » et « Machine » et ignore tout le reste. */
    public static List<Bloc> lireBlocs(String texte) {
        List<Bloc> tous = new ArrayList<>();
        String nom = "";
        List<Integer> cur = null;
        Bloc bl = null;
        Matcher mt = JETON.matcher(texte == null ? "" : texte);
        while (mt.find()) {
            String x = mt.group();
            String w = x.toLowerCase();
            if (Character.isDigit(x.charAt(0))) {
                if (cur != null && cur.size() < 5 && x.length() <= 2) {
                    int n = Integer.parseInt(x);
                    if (n >= 1 && n <= 90) {
                        cur.add(n);
                    }
                }
                continue;
            }
            if (w.equals("gagnants") || w.equals("gagnant")) {
                bl = new Bloc();
                bl.nom = nom;
                tous.add(bl);
                cur = bl.g;
                nom = "";
                continue;
            }
            if (w.equals("machine")) {
                if (bl == null || !bl.m.isEmpty() || bl.g.isEmpty()) {
                    bl = new Bloc();
                    bl.nom = nom;
                    tous.add(bl);
                    nom = "";
                }
                cur = bl.m;
                continue;
            }
            cur = null;
            nom = x;
        }
        List<Bloc> sortie = new ArrayList<>();
        for (Bloc b : tous) {
            if (!b.g.isEmpty() || !b.m.isEmpty()) {
                if (b.nom.isEmpty()) {
                    b.nom = "Tirage " + (sortie.size() + 1);
                }
                sortie.add(b);
            }
        }
        return sortie;
    }

    /** Numéros isolés d'un texte, sans les dates ni les heures (03/12, 19:33). */
    public static List<Integer> nombres(String texte) {
        List<Integer> r = new ArrayList<>();
        Matcher mt = SIMPLE.matcher(texte == null ? "" : texte);
        while (mt.find()) {
            int n = Integer.parseInt(mt.group());
            if (n >= 1 && n <= 90) {
                r.add(n);
            }
        }
        return r;
    }

    /** Tous les nombres d'une ligne saisie, dans l'ordre. */
    public static int[] entiers(String ligne) {
        List<Integer> r = new ArrayList<>();
        Matcher mt = ENTIERS.matcher(ligne);
        while (mt.find()) {
            String s = mt.group();
            r.add(s.length() > 6 ? 0 : Integer.parseInt(s));
        }
        int[] a = new int[r.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = r.get(i);
        }
        return a;
    }

    // ------------------------------------------------------------------
    // Statistiques sur les tirages enregistrés (numéros triés)
    // ------------------------------------------------------------------
    public static final class Stats {
        public final int total;
        public final int[] f = new int[91];
        public final int[] dernier = new int[91];
        public final Map<String, Integer> paires = new LinkedHashMap<>();
        public int impairs;
        public int petits;
        public int somme;

        Stats(int total) {
            this.total = total;
            Arrays.fill(dernier, -1);
        }

        public int ecart(int n) {
            return dernier[n] < 0 ? total : total - 1 - dernier[n];
        }
    }

    public static Stats stats(List<int[]> tirages) {
        Stats s = new Stats(tirages.size());
        for (int i = 0; i < tirages.size(); i++) {
            int[] t = tirages.get(i);
            for (int n : t) {
                s.f[n]++;
                s.dernier[n] = i;
                if (n % 2 == 1) {
                    s.impairs++;
                }
                if (n <= 45) {
                    s.petits++;
                }
                s.somme += n;
            }
            for (int a = 0; a < 5; a++) {
                for (int b = a + 1; b < 5; b++) {
                    String k = t[a] + "-" + t[b];
                    Integer c = s.paires.get(k);
                    s.paires.put(k, c == null ? 1 : c + 1);
                }
            }
        }
        return s;
    }

    /** Classement des numéros 1 à 90 : par fréquence (ecart = false) ou par retard (ecart = true). */
    public static List<Integer> classer(final Stats s, final boolean parEcart, final boolean croissant, int nb) {
        List<Integer> l = new ArrayList<>();
        for (int n = 1; n <= 90; n++) {
            l.add(n);
        }
        Collections.sort(l, new Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                int va = parEcart ? s.ecart(a) : s.f[a];
                int vb = parEcart ? s.ecart(b) : s.f[b];
                int c = croissant ? va - vb : vb - va;
                return c != 0 ? c : a - b;
            }
        });
        return new ArrayList<>(l.subList(0, nb));
    }

    /** Les cinq paires les plus fréquentes : tableaux {a, b, nombre de fois}. */
    public static List<int[]> pairesFrequentes(Stats s, int nb) {
        List<Map.Entry<String, Integer>> l = new ArrayList<>(s.paires.entrySet());
        Collections.sort(l, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> x, Map.Entry<String, Integer> y) {
                return y.getValue() - x.getValue();
            }
        });
        List<int[]> r = new ArrayList<>();
        for (int i = 0; i < l.size() && i < nb; i++) {
            String[] p = l.get(i).getKey().split("-");
            r.add(new int[]{Integer.parseInt(p[0]), Integer.parseInt(p[1]), l.get(i).getValue()});
        }
        return r;
    }

    /** Vérification sur l'historique : {tirages avec proposition, numéros proposés, numéros sortis ensuite}. */
    public static int[] verification(List<int[]> d) {
        int tir = 0;
        int prop = 0;
        int sortis = 0;
        for (int i = 0; i < d.size() - 1; i++) {
            List<Integer> r = calculer(d.get(i));
            if (r.isEmpty()) {
                continue;
            }
            tir++;
            prop += r.size();
            for (int x : r) {
                if (contient(d.get(i + 1), x)) {
                    sortis++;
                }
            }
        }
        return new int[]{tir, prop, sortis};
    }

    // ------------------------------------------------------------------
    // Combinaisons
    // ------------------------------------------------------------------
    public static int[] tirer(double[] poids, Random rnd) {
        double[] w = poids.clone();
        int[] p = new int[5];
        for (int k = 0; k < 5; k++) {
            double tot = 0;
            for (double x : w) {
                tot += x;
            }
            double q = rnd.nextDouble() * tot;
            int i = 0;
            while (i < 89 && q >= w[i]) {
                q -= w[i];
                i++;
            }
            if (w[i] == 0) {
                for (int z = 0; z < 90; z++) {
                    if (w[z] > 0) {
                        i = z;
                        break;
                    }
                }
            }
            p[k] = i + 1;
            w[i] = 0;
        }
        Arrays.sort(p);
        return p;
    }

    /** mode : "eq" (équilibrée), "hot" (fréquents), "late" (en retard), "rnd" (au hasard). */
    public static int[] proposer(String mode, Stats s, Random rnd) {
        double[] base = new double[90];
        Arrays.fill(base, 1.0);
        double[] w = base;
        if ("hot".equals(mode)) {
            w = new double[90];
            for (int n = 1; n <= 90; n++) {
                w[n - 1] = s.f[n] + 1;
            }
        }
        if ("late".equals(mode)) {
            w = new double[90];
            for (int n = 1; n <= 90; n++) {
                w[n - 1] = s.ecart(n) + 1;
            }
        }
        if ("eq".equals(mode)) {
            int[] p = null;
            for (int k = 0; k < 3000; k++) {
                p = tirer(base, rnd);
                int o = 0;
                int m = 0;
                int t = 0;
                for (int x : p) {
                    if (x % 2 == 1) {
                        o++;
                    }
                    if (x <= 45) {
                        m++;
                    }
                    t += x;
                }
                if (o >= 2 && o <= 3 && m >= 2 && m <= 3 && t >= 180 && t <= 275) {
                    break;
                }
            }
            return p;
        }
        return tirer(w, rnd);
    }

    // ------------------------------------------------------------------
    // Stratégie « moins 90 » : deux boules du dernier tirage dont la somme fait 90
    // ------------------------------------------------------------------
    public static final class Paire {
        public final int a;
        public final int ia;
        public final int b;
        public final int ib;
        public final List<Integer> jouer = new ArrayList<>();

        Paire(int a, int ia, int b, int ib) {
            this.a = a;
            this.ia = ia;
            this.b = b;
            this.ib = ib;
        }
    }

    public static List<Paire> moins90(int[] o) {
        List<Paire> r = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                if (o[i] + o[j] == 90) {
                    Paire p = new Paire(o[i], i, o[j], j);
                    int[] c = {o[j] - 1, o[j] + 1};
                    for (int x : c) {
                        if (x >= 1 && x <= 90) {
                            p.jouer.add(x);
                        }
                    }
                    r.add(p);
                }
            }
        }
        return r;
    }
}
