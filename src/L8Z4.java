import java.util.*;

public class L8Z4 {
	// -------------------------------------------------------------------------------------------
	//
	// Autor: Oliwier Kądziołka
	// Logika dla informatyków: Lista 8, Zadanie 4
	// Wyznaczanie różnych statystyk dotyczących formuły logicznej
	//
	// -------------------------------------------------------------------------------------------
	// Program korzysta z założeń i działa na tej samej zasadzie jak L6Z4.java z dodatkowymi funkcjami
	// Program zlicza:
	// - liczbę wystąpień danej zmiennej w formule
	// - liczbę wystąpień danego spójnika logicznego w formule
	// - liczbę różnych zmiennych występujących w formule
	// - zbiór zmiennych występujących w formule
	// - zbiór spójników logicznych występujących w formule
	// -------------------------------------------------------------------------------------------
	private enum Symbol {                                               // Symbole gramatyki w logice
		ZMIENNA, PRAWDA, FALSZ,                                         // Zdania atomowe
		NEGACJA, KONIUNKCJA, ALTERNATYWA, IMPLIKACJA, ROWNOWAZNOSC,     // Operatory
		L_NAWIAS, P_NAWIAS, KONIEC                                      // Inne
	};
	// -------------------------------------------------------------------------------------------
	private static List<String> alfabet = Arrays.asList(                // Elementy alfabetu logiki
			"a", "b", "c", "d", "e", "f", "g", "h", "i", "j",           // Zmienne (a - z)
			"k", "l", "m", "n", "o", "p", "q", "r", "s", "t",           // Zmienne (a - z)
			"u", "v", "w", "x", "y", "z",                               // Zmienne (a - z)
			"N",                                                        // Negacja
			"K",                                                        // Koniunkcja
			"A",                                                        // Alternatywa
			"C",                                                        // Implikacja
			"E",                                                        // Równoważność
			"V",                                                        // Prawda
			"F",                                                        // Fałsz
			"(",                                                        // Lewy nawias
			")"                                                         // Prawy nawias
	);
	// -------------------------------------------------------------------------------------------
	private static char ostatniZnak;                                // Ostatni przeczytany znak
	private static int licznikZnakow;                               // Licznik znakow
	private static String wyrazenie;                                // Łancuch znakow zawierajacy interpretowane wyrazenie
	private static Symbol ostatniSymbol;                            // Ostatni przeczytany symbol
	// -------------------------------------------------------------------------------------------
	private enum Bledy {                                // Kody błędów
		NIEOCZEKIWANY_KONIEC_FORMULY,                   // ^ nieoczekiwany koniec formuly
		OCZEKIWANA_FORMULA_ATOMOWA_LUB_L_NAWIAS,        // ^ oczekiwana formuła atomowa lub "("
		OCZEKIWANY_P_NAWIAS,                            // ^ oczekiwany ")"
		OCZEKIWANY_SPOJNIK_DWUARGUMENTOWY,              // ^ oczekiwany spójnik dwuargumentowy
		NIEOCZEKIWANE_ZNAKI_NA_KONCU,                   // ^ nieoczekiwane znaki na końcu
		ELEMENT_SPOZA_ALFABATU                          // ^ element spoza alfabetu
	}
	// -------------------------------------------------------------------------------------------
	// Poniżej znajdują się zmienne odpowiedzialne za zliczanie statystyk formuły
	private static Map<Character, Integer> zmienneWystapienia = new HashMap<>(); // Mapa zliczająca wystąpienia zmiennych
	private static Map<Symbol, Integer> spojnikiWystapienia = new HashMap<>();   // Mapa zliczająca wystąpienia spójników
	// -------------------------------------------------------------------------------------------
	// Główna funckja programu
	public static void main(String[] args) {
		if (args.length >= 1) {
			// Pobieramy wyrażenie do analizy
			wyrazenie = args[0];

			// Brak argumentów - wypisać działanie programu
			if (wyrazenie.isEmpty()) {
				System.out.println("Wywolanie: L8Z4 \"<formula>\"");
				return;
			}

			// Inicjalizacja zmiennych
			licznikZnakow = 0;
			ostatniZnak = ' ';

			// Sprawdzamy czy wszystkie znaki należą do alfabetu
			for (int i = 0; i < wyrazenie.split("").length - 1; i++) {
				licznikZnakow = i;
				if (!czyZnakNalezyDoAlfabetu(wyrazenie.charAt(i))) {
					wypiszBlad(Bledy.ELEMENT_SPOZA_ALFABATU);
					return;
				}
			}

			// Resetujemy informacje o ilości znaków i ostatnim znaku po sprawdzeniu
			licznikZnakow = 0;
			ostatniZnak = ' ';

			// Rozpoczynamy analizę
			pobierzSymbol();

			// Jeżeli symbolem będzie koniec - wypisz błąd
			if (ostatniSymbol == Symbol.KONIEC)
				wypiszBlad(Bledy.NIEOCZEKIWANY_KONIEC_FORMULY);
			else {
				formula(); // Rozpocznij analize od glownego symbolu F

				if (ostatniSymbol != Symbol.KONIEC)
					// Jeżeli po zakończeniu analizy zdania zosatły jakieś znaki wypisz błąd
					wypiszBlad(Bledy.NIEOCZEKIWANE_ZNAKI_NA_KONCU);
				else
				{
					// Poprawna formuła
					System.out.println("Poprawna formula");

					// Wypisywanie statystyk w zależności od źródła
					if (args.length == 2) {
						wypiszStatystyki(args[1]);
					} else {
						wypiszStatystyki("all");
					}
				}
			}
		} else {
			// Brak argumentów - wypisać działanie programu
			System.out.println("Wywolanie: L6Z4 \"<formula>\"");
		}
	}
	// -------------------------------------------------------------------------------------------
	private static void wypiszBlad(Bledy blad) {
		// Przesuwamy napis błedu w prawo w zależności od położenia błedu
		System.out.print(wyrazenie + "\n");
		System.out.print(" ".repeat(licznikZnakow));

		// Napisy odpowiadające błędom
		switch (blad) {
			case NIEOCZEKIWANY_KONIEC_FORMULY -> System.out.print("^ nieoczekiwany koniec formuly");
			case OCZEKIWANA_FORMULA_ATOMOWA_LUB_L_NAWIAS -> System.out.print("^ oczekiwana formuła atomowa lub \"(\"");
			case OCZEKIWANY_P_NAWIAS -> System.out.print("^ oczekiwany \")\"");
			case OCZEKIWANY_SPOJNIK_DWUARGUMENTOWY -> System.out.print("^ oczekiwany spójnik dwuargumentowy");
			case NIEOCZEKIWANE_ZNAKI_NA_KONCU -> System.out.print("^ nieoczekiwane znaki na końcu");
			case ELEMENT_SPOZA_ALFABATU -> System.out.print("^ element spoza alfabatu");
		}

		System.exit(0); // Koniec programu zakończonego błędem
	}
	// -------------------------------------------------------------------------------------------
	// Sprawdza czy znak znależy do alfabetu
	// Można było to zaimplementować przy pobieraniu znaku, ale jezeli w formule znajdują się znaki spoza alfabetu
	// jego dalsza analiza mija się z celem
	private static boolean czyZnakNalezyDoAlfabetu(char znak) {
		// Pomijamy dla spacji gdyż nic nie zmienia
		if (znak == ' ') return true;
		// Pomijamy także cudzysłowia
		if (znak == '\"') return true;

		// Znak znależy do alfabetu
		if (alfabet.contains(String.valueOf(znak))) return true;
		return false; // Nie należy
	}
	// -------------------------------------------------------------------------------------------
	// Pobiera kolejny znak z wyrażenia, zwiększa aktualną pozycję znaku
	private static void pobierzZnak() {
		if (licznikZnakow < wyrazenie.length()) {
			ostatniZnak = wyrazenie.charAt(licznikZnakow);
			licznikZnakow++;
		} else {
			ostatniZnak = 0;
		}
	}
	// -------------------------------------------------------------------------------------------
	// Zamieniamy znak na symbol logiki
	private static void pobierzSymbol() {
		// Pomijamy wszystkie białe znaki
		while (ostatniZnak != 0 && Character.isWhitespace(ostatniZnak)) pobierzZnak();

		// Rozponajemy zmienne (a - z)
		if (ostatniZnak >= 'a' && ostatniZnak <= 'z') {
			ostatniSymbol = Symbol.ZMIENNA;

			// Jeżeli zmienna to zliczamy jej wystąpienie
			zmienneWystapienia.put(ostatniZnak, zmienneWystapienia.getOrDefault(ostatniZnak, 0) + 1);

			pobierzZnak();
		} else { // Rozpoznajemy resztę symboli które nie są zmiennymi
			switch (ostatniZnak) {
				case 'N' -> ostatniSymbol = Symbol.NEGACJA;
				case 'A' -> ostatniSymbol = Symbol.ALTERNATYWA;
				case 'K' -> ostatniSymbol = Symbol.KONIUNKCJA;
				case 'C' -> ostatniSymbol = Symbol.IMPLIKACJA;
				case 'E' -> ostatniSymbol = Symbol.ROWNOWAZNOSC;
				case 'V' -> ostatniSymbol = Symbol.PRAWDA;
				case 'F' -> ostatniSymbol = Symbol.FALSZ;
				case '(' -> ostatniSymbol = Symbol.L_NAWIAS;
				case ')' -> ostatniSymbol = Symbol.P_NAWIAS;
				case 0   -> ostatniSymbol = Symbol.KONIEC;
			}

			// Jeżeli spójnik to zliczamy jego wystąpienie
			if (ostatniSymbol == Symbol.NEGACJA ||
					ostatniSymbol == Symbol.KONIUNKCJA ||
					ostatniSymbol == Symbol.ALTERNATYWA ||
					ostatniSymbol == Symbol.IMPLIKACJA ||
					ostatniSymbol == Symbol.ROWNOWAZNOSC) {
				spojnikiWystapienia.put(ostatniSymbol, spojnikiWystapienia.getOrDefault(ostatniSymbol, 0) + 1);
			}

			pobierzZnak();
		}
	}
	// -------------------------------------------------------------------------------------------
	// Rekurencyjna analiza formuły
	private static void formula() {
		switch (ostatniSymbol) {
			// Przypadki atomowe (a - z / V / F)
			case ZMIENNA:
			case PRAWDA:
			case FALSZ:
				pobierzSymbol();
				break;

			// Przypadek formuły złożonej rozpoczynającej się od '('
			case L_NAWIAS:
				pobierzSymbol(); // Usuwamy '('

				// Sprawdzamy czy to negacja: (N formuła)
				if (ostatniSymbol == Symbol.NEGACJA) {
					pobierzSymbol(); // Usuwamy 'N'
					formula();       // Analizujemy formułę
					if (ostatniSymbol == Symbol.P_NAWIAS) pobierzSymbol();
					else wypiszBlad(Bledy.OCZEKIWANY_P_NAWIAS); // Brak ')'
				}

				// W przeciwnym razie to operacja binarna: (formuła opreator formuła)
				else {
					formula(); // Lewy operand formuły

					// Oczekujemy jakiegoś operatora
					if (
							ostatniSymbol == Symbol.KONIUNKCJA ||
									ostatniSymbol == Symbol.ALTERNATYWA ||
									ostatniSymbol == Symbol.IMPLIKACJA ||
									ostatniSymbol == Symbol.ROWNOWAZNOSC) {
						pobierzSymbol(); // Usuwamy operator
					}
					else {
						// Błąd - brak operatora
						wypiszBlad(Bledy.OCZEKIWANY_SPOJNIK_DWUARGUMENTOWY);
					}

					formula(); // Prawy operand formuły

					if (ostatniSymbol == Symbol.P_NAWIAS) pobierzSymbol();
					else wypiszBlad(Bledy.OCZEKIWANY_P_NAWIAS); // Brak ')'
				}
				break;
			default:
				// Jeżeli nie atamowa i nie '(', to błąd
				wypiszBlad(Bledy.OCZEKIWANA_FORMULA_ATOMOWA_LUB_L_NAWIAS);
		}
	}
	// -------------------------------------------------------------------------------------------
	// Wypisywanie danych do konsoli
	private static void wypiszStatystyki(String kod) {
		switch (kod) {
			case "a":
				// Liczbę wystąpień danej zmiennej w formule
				for (Map.Entry<Character, Integer> entry : zmienneWystapienia.entrySet()) {
					System.out.printf("Zmienna '%c' występuje %d raz/y%n", entry.getKey(), entry.getValue());
				}
				break;

			case "b":
				// Liczbę wystąpień danego spójnika logicznego w formule
				for (Map.Entry<Symbol, Integer> entry : spojnikiWystapienia.entrySet()) {
					String spojnik = switch (entry.getKey()) {
						case NEGACJA -> "N (Negacja)";
						case KONIUNKCJA -> "K (Koniunkcja)";
						case ALTERNATYWA -> "A (Alternatywa)";
						case IMPLIKACJA -> "C (Implikacja)";
						case ROWNOWAZNOSC -> "E (Równoważność)";
						default -> "Nieznany spójnik";
					};
					System.out.printf("Spójnik '%s' występuje %d raz/y%n", spojnik, entry.getValue());
				}
				break;

			case "c":
				// Liczbę różnych zmiennych występujących w formule
				System.out.printf("W formule występuje %s różnych zmiennych\n", zmienneWystapienia.keySet().size());
				break;

			case "d":
				// Zbiór zmiennych występujących w formule
				System.out.printf("Zbiór zmiennych występujących w formule: %s\n", zmienneWystapienia.keySet());
				break;

			case "e":
				// Zbiór spójników logicznych występujących w formule
				System.out.printf("Zbiór spójników występujących w formule: ");
				Set<String> spojnikiSet = new HashSet<>();
				for (Symbol symbol : spojnikiWystapienia.keySet()) {
					String spojnik = switch (symbol) {
						case NEGACJA -> "N";
						case KONIUNKCJA -> "K";
						case ALTERNATYWA -> "A";
						case IMPLIKACJA -> "C";
						case ROWNOWAZNOSC -> "E";
						default -> "Nieznany spójnik";
					};
					spojnikiSet.add(spojnik);
				}
				System.out.print(spojnikiSet);
				break;

			case "all":
			default:
				// Wypisz wszystkie statystyki
				wypiszStatystyki("a");
				wypiszStatystyki("b");
				wypiszStatystyki("c");
				wypiszStatystyki("d");
				wypiszStatystyki("e");
				break;
		}
	}
}