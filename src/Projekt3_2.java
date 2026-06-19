//M. Stencel 4AZI
class DzieleniePrzezZero extends Exception {
    public DzieleniePrzezZero() {
        super("Nie wolno dzielić przez zero!");
    }
}

class NiepoprawneWyrazenie extends Exception {
    public NiepoprawneWyrazenie() {
        super("Wyrażenie jest niepoprawnie skonstruowane!");
    }
}

abstract class Wierzcholek {
    Wierzcholek lewy, prawy;
    public abstract int wartosc() throws DzieleniePrzezZero;
}

class Stala extends Wierzcholek {
    private int wart;

    public Stala(int x) {
        wart = x;
    }

    public int wartosc() {
        return wart;
    }
}

class Dzialanie extends Wierzcholek {
    private char op; // operator +, -, / lub *

    public Dzialanie(char znak) {
        op = znak;
    }

    public void dodajLewyArg(Wierzcholek arg) {
        lewy = arg;
    }

    public void dodajPrawyArg(Wierzcholek arg) {
        prawy = arg;
    }

    public int wartosc() throws DzieleniePrzezZero {
        int wartoscLewa = lewy.wartosc();
        int wartoscPrawa = prawy.wartosc();

        switch (op) {
            case '+': return wartoscLewa + wartoscPrawa;
            case '-': return wartoscLewa - wartoscPrawa;
            case '*': return wartoscLewa * wartoscPrawa;
            case '/':
                if (wartoscPrawa == 0) {
                    throw new DzieleniePrzezZero();
                }
                return wartoscLewa / wartoscPrawa;
        }
        return 0;
    }
}

class Wyrazenie {
    private Wierzcholek korzen;

    private Wierzcholek utworzDrzewo(String w, int p, int q) throws NiepoprawneWyrazenie {

        if (p > q || p < 0 || q >= w.length()) {
            throw new NiepoprawneWyrazenie();
        }

        if (p == q) {
            // Sprawdzenie, czy znak to cyfra
            if (!Character.isDigit(w.charAt(p))) {
                throw new NiepoprawneWyrazenie();
            }
            return new Stala(Character.digit(w.charAt(p), 10));
        } else {
            // Sprawdzenie, czy sa nawiasy
            if (w.charAt(p) != '(' || w.charAt(q) != ')') {
                throw new NiepoprawneWyrazenie();
            }

            int i = p + 1, nawiasy = 0;
            while (i < q && ((nawiasy != 0) || (w.charAt(i) == '(') ||
                    (w.charAt(i) == ')') || (Character.isDigit(w.charAt(i)))))
            {
                if (w.charAt(i) == '(') ++nawiasy;
                if (w.charAt(i) == ')') --nawiasy;
                ++i;
            }

            if (i >= q) {
                throw new NiepoprawneWyrazenie();
            }

            char operator = w.charAt(i);
            if (operator != '+' && operator != '-' && operator != '*' && operator != '/') {
                throw new NiepoprawneWyrazenie();
            }

            Dzialanie nowy = new Dzialanie(operator);
            nowy.dodajLewyArg(utworzDrzewo(w, p + 1, i - 1));
            nowy.dodajPrawyArg(utworzDrzewo(w, i + 1, q - 1));

            return nowy;
        }
    }

    public Wyrazenie(String w) throws NiepoprawneWyrazenie {
        if (w == null || w.isEmpty()) {
            throw new NiepoprawneWyrazenie();
        }
        korzen = utworzDrzewo(w, 0, w.length() - 1);
    }

    public int oblicz() throws DzieleniePrzezZero {
        return korzen.wartosc();
    }
}

public class Projekt3_2 {
    public static void main(String[] args) {
        try { //można sobie przelaczac miedzy bledami :)
            // Poprawne wyrażenie
            Wyrazenie wyr1 = new Wyrazenie("(3*((1+2)-1))");
            System.out.println("Wynik 1: " + wyr1.oblicz());

            // Próba dzielenia przez zero
            // Wyrazenie wyr2 = new Wyrazenie("(3/(1-1))");
            // System.out.println("Wynik 2: " + wyr2.oblicz());

            // Niepoprawne wyrażenie
            // Wyrazenie wyr3 = new Wyrazenie("(3*(1+2)");
            // System.out.println("Wynik 3: " + wyr3.oblicz());

        } catch (NiepoprawneWyrazenie e) {
            System.err.println("Błąd parsowania: " + e.getMessage());
        } catch (DzieleniePrzezZero e) {
            System.err.println("Błąd obliczeń: " + e.getMessage());
        }
    }
}