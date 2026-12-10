import javakara.JavaKaraProgram;
import java.awt.Point;

/** Kleeblaetter suchen oder mit Kara Pixelkunst zeichnen. */
public class KleeblattSuche extends JavaKaraProgram {

    private static final String[] NAMEN = {
        "Smiley", "Herz", "Alien", "Geist", "Spirale", "Schachbrett"
    };
    // # = Kleeblatt, . = freies Feld. Jede Zeile hat sieben Felder.
    private static final String[][] MUSTER = {
        {"..###..", ".#...#.", "#.#.#.#", "#.....#", "#.###.#", ".#...#.", "..###.."},
        {".##.##.", "#######", "#######", ".#####.", "..###..", "...#...", "......."},
        {"..#.#..", "...#...", "..###..", ".#.#.#.", "#######", "#.###.#", ".#...#."},
        {"..###..", ".#####.", "##.#.##", "#######", "#######", "#######", "#.#.#.#"},
        {"#######", "......#", "#####.#", "#...#.#", "#.#.#.#", "#.###.#", "#.....#"},
        {"#.#.#.#", ".#.#.#.", "#.#.#.#", ".#.#.#.", "#.#.#.#", ".#.#.#.", "#.#.#.#"}
    };

    private static final String[] EASTER_EGG = {
        "###.###", "#.....#", "#.....#", "###...#", "#.#..#.", "#.#..#.", "###..#."
    };

    private boolean[][] besucht;
    private int gesammelt, gelegt, entfernt, erreicht;
    private String[] motiv;
    private int links, oben;

    public void myProgram() {
        int auswahl = tools.intInput(
            "Was soll Kara tun?\n" +
            "1 - Kleeblaetter suchen und sammeln\n" +
            "2 - Smiley\n3 - Herz\n4 - Alien\n5 - Geist\n" +
            "6 - Spirale\n7 - Schachbrett\n0 - Beenden\n" +
            "Bitte eine Nummer eingeben (Musterbereich wird angepasst)."
        );
        if (auswahl == 0 || auswahl == Integer.MIN_VALUE) return;
        // Verstecktes Easter Egg
        if (auswahl != 67 && (auswahl < 1 || auswahl > 7)) {
            tools.showMessage("Ungueltige Auswahl. Starte das Programm erneut.");
            return;
        }

        int breite = world.getSizeX();
        int hoehe = world.getSizeY();
        motiv = auswahl == 67 ? EASTER_EGG : (auswahl == 1 ? null : MUSTER[auswahl - 2]);
        if (motiv != null && (breite < 7 || hoehe < 7)) {
            tools.showMessage("Die Welt muss mindestens 7 x 7 Felder gross sein.");
            return;
        }

        links = (breite - 7) / 2;
        oben = (hoehe - 7) / 2;
        besucht = new boolean[breite][hoehe];
        gesammelt = gelegt = entfernt = erreicht = 0;
        durchsuchen(breite, hoehe);

        if (auswahl == 67) {
            tools.showMessage("SIX SEVEEN");
            return;
        }

        if (motiv == null) {
            tools.showMessage("Suche abgeschlossen!\nGesammelte Kleeblaetter: " + gesammelt);
        } else {
            int fehlend = 0;
            int nichtBearbeitet = 0;
            for (int y = 0; y < 7; y++) {
                for (int x = 0; x < 7; x++) {
                    if (!besucht[links + x][oben + y]) {
                        nichtBearbeitet++;
                        if (motiv[y].charAt(x) == '#') fehlend++;
                    }
                }
            }
            tools.showMessage(NAMEN[auswahl - 2] + " - fertig!\n" +
                "Neu gelegte Blaetter: " + gelegt + "\n" +
                "Entfernte Blaetter: " + entfernt + "\n" +
                "Erreichte Motivfelder: " + erreicht + "\n" +
                "Nicht erreichbare Motivblaetter: " + fehlend + "\n" +
                "Nicht bearbeitete Felder im Musterbereich: " + nichtBearbeitet);
        }
    }

    private void feldBearbeiten() {
        Point p = kara.getPosition();
        besucht[p.x][p.y] = true;
        if (motiv == null) {
            if (kara.onLeaf()) {
                kara.removeLeaf();
                gesammelt++;
            }
            return;
        }
        int x = p.x - links;
        int y = p.y - oben;
        if (x < 0 || x >= 7 || y < 0 || y >= 7) return;

        if (motiv[y].charAt(x) == '#') {
            if (!kara.onLeaf()) {
                kara.putLeaf();
                gelegt++;
            }
            erreicht++;
        } else if (kara.onLeaf()) {
            kara.removeLeaf();
            entfernt++;
        }
    }

    // Iterative Tiefensuche: vermeidet einen rekursiven Stackoverflow.
    // Kara kehrt am Ende zur Startposition und Startausrichtung zurueck.
    private void durchsuchen(int breite, int hoehe) {
        int[] richtungen = new int[breite * hoehe];
        int tiefe = 0;
        feldBearbeiten();

        while (true) {
            if (richtungen[tiefe] == 4) {
                if (tiefe == 0) return;
                zurueckgehen();
                tiefe--;
                kara.turnRight();
            } else {
                richtungen[tiefe]++;
                if (!kara.treeFront() && !kara.mushroomFront()) {
                    kara.move();
                    Point p = kara.getPosition();
                    if (!besucht[p.x][p.y]) {
                        tiefe++;
                        richtungen[tiefe] = 0;
                        feldBearbeiten();
                        continue;
                    }
                    zurueckgehen();
                }
                kara.turnRight();
            }
        }
    }

    private void zurueckgehen() {
        kara.turnRight();
        kara.turnRight();
        kara.move();
        kara.turnRight();
        kara.turnRight();
    }
}
