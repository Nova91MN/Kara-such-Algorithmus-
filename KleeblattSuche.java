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
            "6 - Spirale\n7 - Schachbrett\n" +
            "8 - KI trainieren und sammeln\n9 - Mit gespeicherter KI sammeln\n0 - Beenden\n" +
            "Bitte eine Nummer eingeben (Musterbereich wird angepasst)."
        );
        if (auswahl == 0 || auswahl == Integer.MIN_VALUE) return;
        if (auswahl == 8 || auswahl == 9) {
            kiModus(auswahl == 8);
            return;
        }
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

    // ---------------- Deep Q-Learning (Optionen 8 und 9) ----------------
    // Absolute Richtungen entsprechen JavaKara: Nord, West, Sued, Ost.
    private static final int[] DX = {0, -1, 0, 1};
    private static final int[] DY = {-1, 0, 1, 0};

    private static class LernWelt {
        final int w, h;
        final boolean[] baum, pilz, blatt;
        final int[] besuche;
        int pos, rest;
        LernWelt(int w, int h) {
            this.w = w; this.h = h;
            baum = new boolean[w*h]; pilz = new boolean[w*h];
            blatt = new boolean[w*h]; besuche = new int[w*h];
        }
        int nachbar(int p, int a) {
            return ((p/w + DY[a] + h) % h)*w + (p%w + DX[a] + w) % w;
        }
        boolean erlaubt(int a) {
            int n = nachbar(pos, a), z = nachbar(n, a);
            return n != pos && !baum[n] &&
                (!pilz[n] || (z != pos && !baum[z] && !pilz[z]));
        }
        boolean[] maske() {
            boolean[] m = new boolean[4];
            for (int a=0; a<4; a++) m[a]=erlaubt(a);
            return m;
        }
        void start(int p) {
            pos=p; besuche[p]=1;
            rest=0;
            for (boolean b: blatt) if (b) rest++;
            if (blatt[p]) { blatt[p]=false; rest--; }
        }
        LernWelt kopie() {
            LernWelt k=new LernWelt(w,h);
            System.arraycopy(baum,0,k.baum,0,baum.length);
            System.arraycopy(pilz,0,k.pilz,0,pilz.length);
            System.arraycopy(blatt,0,k.blatt,0,blatt.length);
            k.start(pos);
            return k;
        }
        int distanz(int p) {
            int best=w+h;
            for (int i=0; i<blatt.length; i++) if (blatt[i]) {
                int x=Math.abs(p%w-i%w), y=Math.abs(p/w-i/w);
                best=Math.min(best,Math.min(x,w-x)+Math.min(y,h-y));
            }
            return best;
        }
        double[] zustand() {
            double[] s=new double[28];
            for(int a=0;a<4;a++) {
                int n=nachbar(pos,a), j=a*7;
                s[j]=baum[n]?1:0;
                s[j+1]=pilz[n]?1:0;
                s[j+2]=erlaubt(a)?1:0;
                s[j+3]=blatt[n]?1:0;
                s[j+4]=Math.min(10,besuche[n])/10.0;
                s[j+5]=rest==0?0:1.0/(1+distanz(n));
                s[j+6]=rest==0?0:Math.max(-1,Math.min(1,distanz(pos)-distanz(n)));
            }
            return s;
        }
        double schritt(int a) {
            if (!erlaubt(a)) return -2;
            int n=nachbar(pos,a);
            boolean push=pilz[n];
            if (push) { pilz[n]=false; pilz[nachbar(n,a)]=true; }
            pos=n;
            double r=-0.15-0.05*Math.min(6,besuche[n])-(push?0.35:0);
            besuche[n]++;
            if (blatt[n]) { blatt[n]=false; rest--; r+=5; }
            if (rest==0) r+=3;
            return r;
        }
        // Sicherheitsnetz gegen Schleifen: kuerzester Weg ohne Pilzverschiebung.
        int naechstesBlatt() {
            int[] queue=new int[blatt.length], erster=new int[blatt.length];
            java.util.Arrays.fill(erster,-1);
            int head=0, tail=0;
            queue[tail++]=pos; erster[pos]=4;
            while(head<tail) {
                int p=queue[head++];
                for(int a=0;a<4;a++) {
                    int n=nachbar(p,a);
                    if(erster[n]!=-1 || baum[n] || pilz[n]) continue;
                    erster[n]=p==pos?a:erster[p];
                    if(blatt[n]) return erster[n];
                    queue[tail++]=n;
                }
            }
            return -1;
        }
    }

    private static class Netz {
        private static final int[] GROESSE={28,32,24,4};
        final double[][][] gewichte=new double[3][][];
        Netz(java.util.Random r) {
            for(int l=0;l<3;l++) {
                gewichte[l]=new double[GROESSE[l+1]][GROESSE[l]+1];
                for(int j=0;j<GROESSE[l+1];j++)
                    for(int i=0;i<GROESSE[l];i++)
                        gewichte[l][j][i]=r.nextGaussian()*Math.sqrt(2.0/GROESSE[l]);
            }
        }
        double[][] vorwaerts(double[] s) {
            double[][] z=new double[4][];
            z[0]=s;
            for(int l=0;l<3;l++) {
                z[l+1]=new double[GROESSE[l+1]];
                for(int j=0;j<z[l+1].length;j++) {
                    double[] g=gewichte[l][j];
                    double v=g[g.length-1];
                    for(int i=0;i<z[l].length;i++) v+=g[i]*z[l][i];
                    z[l+1][j]=l==2?v:Math.max(0,v);
                }
            }
            return z;
        }
        double[] q(double[] s) { return vorwaerts(s)[3]; }
        void lernen(double[] s,int a,double ziel) {
            double[][] z=vorwaerts(s);
            double[] delta=new double[4];
            delta[a]=Math.max(-1,Math.min(1,z[3][a]-ziel)); // Huber-Gradient
            for(int l=2;l>=0;l--) {
                double[] vorher=new double[GROESSE[l]];
                for(int j=0;j<delta.length;j++) {
                    double[] g=gewichte[l][j];
                    for(int i=0;i<vorher.length;i++) {
                        vorher[i]+=delta[j]*g[i];
                        g[i]-=0.001*delta[j]*z[l][i];
                    }
                    g[g.length-1]-=0.001*delta[j];
                }
                if(l>0) for(int i=0;i<vorher.length;i++)
                    if(z[l][i]<=0) vorher[i]=0;
                delta=vorher;
            }
        }
        void kopiereVon(Netz n) {
            for(int l=0;l<3;l++)
                for(int j=0;j<gewichte[l].length;j++)
                    System.arraycopy(n.gewichte[l][j],0,gewichte[l][j],0,gewichte[l][j].length);
        }
    }
    private static class Erfahrung {
        double[] s, ns; boolean[] maske;
        int a; double r; boolean ende;
        Erfahrung(double[] s,int a,double r,double[] ns,boolean[] maske,boolean ende) {
            this.s=s; this.a=a; this.r=r; this.ns=ns; this.maske=maske; this.ende=ende;
        }
    }
    private static class Agent {
        final java.util.Random zufall=new java.util.Random();
        final Netz online=new Netz(zufall), ziel=new Netz(zufall);
        final Erfahrung[] replay=new Erfahrung[4096];
        int anzahl, index;
        long episoden, updates;
        Agent() { ziel.kopiereVon(online); }
        static int beste(double[] q,boolean[] m) {
            int a=-1;
            for(int i=0;i<4;i++) if(m[i] && (a<0 || q[i]>q[a])) a=i;
            return a;
        }
        int waehle(double[] s,boolean[] m,double epsilon) {
            if(zufall.nextDouble()<epsilon) {
                int[] legal=new int[4]; int n=0;
                for(int a=0;a<4;a++) if(m[a]) legal[n++]=a;
                return n==0?-1:legal[zufall.nextInt(n)];
            }
            return beste(online.q(s),m);
        }
        void speichereErfahrung(Erfahrung e) {
            replay[index]=e; index=(index+1)%replay.length;
            anzahl=Math.min(replay.length,anzahl+1);
            if(anzahl<32 || index%2!=0) return;
            for(int i=0;i<4;i++) {
                Erfahrung t=replay[zufall.nextInt(anzahl)];
                double y=t.r;
                if(!t.ende) {
                    int a=beste(online.q(t.ns),t.maske);
                    if(a>=0) y+=0.95*ziel.q(t.ns)[a]; // Double DQN
                }
                online.lernen(t.s,t.a,y);
                if(++updates%200==0) ziel.kopiereVon(online);
            }
        }
        void laden(java.io.File datei) throws java.io.IOException {
            java.io.DataInputStream in=new java.io.DataInputStream(
                new java.io.BufferedInputStream(new java.io.FileInputStream(datei)));
            try {
                if(in.readInt()!=0x4B445131 || in.readInt()!=1)
                    throw new java.io.IOException("Unbekannte Modellversion.");
                episoden=in.readLong(); updates=in.readLong();
                if(episoden<0 || updates<0) throw new java.io.IOException("Ungueltige Zaehler.");
                for(double[][] l:online.gewichte) for(double[] g:l)
                    for(int i=0;i<g.length;i++) {
                        g[i]=in.readDouble();
                        if(Double.isNaN(g[i]) || Double.isInfinite(g[i]) || Math.abs(g[i])>100000)
                            throw new java.io.IOException("Ungueltige Gewichte.");
                    }
                if(in.read()!=-1) throw new java.io.IOException("Ungueltige Dateigroesse.");
                ziel.kopiereVon(online);
            } finally { in.close(); }
        }
        void speichern(java.io.File datei) throws java.io.IOException {
            java.nio.file.Path ordner=datei.toPath().getParent();
            java.nio.file.Files.createDirectories(ordner);
            java.nio.file.Path tmp=java.nio.file.Files.createTempFile(ordner,"kara-",".tmp");
            try {
                java.io.DataOutputStream out=new java.io.DataOutputStream(
                    new java.io.BufferedOutputStream(java.nio.file.Files.newOutputStream(tmp)));
                try {
                    out.writeInt(0x4B445131); out.writeInt(1);
                    out.writeLong(episoden); out.writeLong(updates);
                    for(double[][] l:online.gewichte) for(double[] g:l)
                        for(double v:g) out.writeDouble(v);
                } finally { out.close(); }
                try {
                    java.nio.file.Files.move(tmp,datei.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                } catch(java.nio.file.AtomicMoveNotSupportedException e) {
                    java.nio.file.Files.move(tmp,datei.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } finally { java.nio.file.Files.deleteIfExists(tmp); }
        }
    }
    private LernWelt leseWelt() {
        LernWelt l=new LernWelt(world.getSizeX(),world.getSizeY());
        for(int y=0;y<l.h;y++) for(int x=0;x<l.w;x++) {
            int p=y*l.w+x;
            l.baum[p]=world.isTree(x,y); l.pilz[p]=world.isMushroom(x,y);
            l.blatt[p]=world.isLeaf(x,y);
        }
        Point p=kara.getPosition();
        l.start(p.y*l.w+p.x);
        return l;
    }
    private static LernWelt zufallsWelt(java.util.Random r) {
        LernWelt l=new LernWelt(5+r.nextInt(6),5+r.nextInt(6));
        for(int i=0;i<l.blatt.length;i++) {
            double u=r.nextDouble();
            l.baum[i]=u<0.15;
            l.pilz[i]=u>=0.15 && u<0.27;
            l.blatt[i]=u>=0.27 && u<0.45;
        }
        int p=r.nextInt(l.blatt.length);
        l.baum[p]=false; l.pilz[p]=false; l.blatt[p]=false;
        // Mindestens ein Blatt auf einem anderen freien Feld, falls vorhanden.
        for(int i=1;i<l.blatt.length;i++) {
            int n=(p+i)%l.blatt.length;
            if(!l.baum[n] && !l.pilz[n]) { l.blatt[n]=true; break; }
        }
        l.start(p); return l;
    }
    private java.io.File modellDatei() {
        java.io.File docs=new java.io.File(System.getProperty("user.home"),"Documents");
        if(System.getProperty("os.name","").toLowerCase(java.util.Locale.ROOT).contains("win")) {
            docs=javax.swing.filechooser.FileSystemView.getFileSystemView().getDefaultDirectory();
        }
        return new java.io.File(new java.io.File(docs,"JavaKara"),"kara-dqn-v1.bin");
    }
    private void kiModus(boolean training) {
        Agent agent=new Agent();
        java.io.File datei;
        try {
            datei=modellDatei();
            if(datei.exists()) agent.laden(datei);
            else if(!training) {
                tools.showMessage("Noch kein Modell vorhanden. Bitte zuerst Option 8 starten.");
                return;
            }
        } catch(java.io.IOException e) {
            tools.showMessage("Modell konnte nicht geladen werden: "+e.getMessage()+
                "\nDie vorhandene Datei wird nicht ueberschrieben."); return;
        } catch(SecurityException e) {
            tools.showMessage("JavaKara erlaubt keinen Dateizugriff: "+e.getMessage()); return;
        }
        LernWelt original=leseWelt();
        if(training) {
            int n=tools.intInput("Wie viele Trainingsepisoden? (1-1000, empfohlen: 100)");
            if(n<1 || n>1000) { tools.showMessage("Training abgebrochen: 1-1000 eingeben."); return; }
            int erfolgreich=0;
            try {
                for(int ep=0;ep<n;ep++) {
                    tools.checkState();
                    LernWelt l=(ep%5==0 && original.rest>0 && original.blatt.length<=400)
                        ?original.kopie():zufallsWelt(agent.zufall);
                    double epsilon=Math.max(0.10,0.9*Math.exp(-agent.episoden/250.0));
                    int limit=Math.min(300,l.blatt.length*4);
                    for(int t=0;t<limit && l.rest>0;t++) {
                        if(t%32==0) tools.checkState();
                        double[] s=l.zustand();
                        int a=agent.waehle(s,l.maske(),epsilon);
                        if(a<0) break;
                        double r=l.schritt(a);
                        boolean[] m=l.maske();
                        boolean ende=l.rest==0 || Agent.beste(new double[4],m)<0 || t==limit-1;
                        agent.speichereErfahrung(new Erfahrung(s,a,r,l.zustand(),m,ende));
                    }
                    if(l.rest==0) erfolgreich++;
                    agent.episoden++;
                    if((ep+1)%10==0) {
                        agent.speichern(datei);
                        tools.println("KI: "+(ep+1)+"/"+n+" Episoden, vollstaendig: "+erfolgreich);
                    }
                }
                agent.speichern(datei);
                tools.println("Modell gespeichert: "+datei.getAbsolutePath());
            } catch(java.io.IOException e) {
                tools.showMessage("Speichern fehlgeschlagen: "+e.getMessage()); return;
            } catch(SecurityException e) {
                tools.showMessage("Speichern nicht erlaubt: "+e.getMessage()); return;
            }
        }
        // In der echten Welt nur legale Bewegungen ausfuehren. Kein Teleportieren.
        LernWelt l=leseWelt();
        int anfang=l.rest+(kara.onLeaf()?1:0);
        if(kara.onLeaf()) kara.removeLeaf();
        int schritte=0, pushes=0, ohneBlatt=0, hilfe=0;
        int limit=(int)Math.min(10000L,Math.max(50L,8L*l.blatt.length));
        while(l.rest>0 && schritte<limit) {
            int a=agent.waehle(l.zustand(),l.maske(),0);
            if(ohneBlatt>=12) {
                int weg=l.naechstesBlatt();
                if(weg>=0) { a=weg; hilfe++; }
            }
            if(a<0) break;
            int n=l.nachbar(l.pos,a), z=l.nachbar(n,a);
            boolean push=l.pilz[n];
            kara.setDirection(a);
            // Erneute Pruefung der echten Welt, falls diese sich geaendert hat.
            if(kara.treeFront() || kara.mushroomFront()!=push ||
                (push && (world.isTree(z%l.w,z/l.w)||world.isMushroom(z%l.w,z/l.w)))) break;
            kara.move();
            Point p=kara.getPosition();
            if(p.x!=n%l.w || p.y!=n/l.w) break;
            int vorher=l.rest;
            l.schritt(a);
            if(kara.onLeaf()) kara.removeLeaf();
            schritte++;
            if(push) pushes++;
            ohneBlatt=l.rest<vorher?0:ohneBlatt+1;
        }
        tools.showMessage("KI-Lauf beendet!\nGesammelte Blaetter: "+(anfang-l.rest)+
            " / "+anfang+"\nBewegungsschritte: "+schritte+"\nPilze verschoben: "+pushes+
            "\nSchleifenhilfe-Schritte: "+hilfe+"\nTrainingsepisoden insgesamt: "+agent.episoden+
            "\nModell: "+datei.getAbsolutePath()+
            (l.rest>0?"\nRestblaetter: "+l.rest+" (Schrittlimit oder kein sicherer Weg).":""));
    }
}
