# FaceAttend – System Rejestracji Obecności

Projekt „FaceAttend” to aplikacja, której celem jest automatyczne rozpoznawanie twarzy studentów i rejestrowanie ich obecności na zajęciach z wykorzystaniem kamery. System przechwytuje obraz w czasie rzeczywistym, wykrywa twarze, a następnie porównuje je z wcześniej zapisanymi danymi biometrycznymi w bazie, aby zidentyfikować konkretne osoby. Po osiągnięciu odpowiedniego poziomu pewności rozpoznania automatycznie zapisuje obecność wraz z datą i godziną. Aplikacja umożliwia również dodawanie nowych studentów poprzez rejestrację ich twarzy, przechowywanie danych w relacyjnej bazie oraz generowanie statystyk frekwencji, takich jak procent obecności czy liczba nieobecności. Dodatkowo system przewiduje możliwość ręcznej korekty danych przez prowadzącego. Całość została zaprojektowana z myślą o wydajnym działaniu w czasie rzeczywistym oraz wysokiej skuteczności rozpoznawania.


======================================================================
     INSTRUKCJA URUCHOMIENIA PROJEKTU FACEATTEND 
======================================================================

Aplikacja do poprawnego działania wymaga dostępu do fizycznej kamery 
podłączonej do komputera. 


1. WYMAGANIA WSTĘPNE (DLA WSZYSTKICH SYSTEMÓW)
----------------------------------------------------------------------
Upewnij się, że na Twoim systemie operacyjnym zainstalowane są:
  * Java (JDK) w wersji 21
  * Apache Maven (skonfigurowany w zmiennych środowiskowych PATH)


2. SPOSÓB URUCHOMIENIA
----------------------------------------------------------------------

  Krok 1: Otwórz Wiersz polecenia (cmd) lub terminal Linux.
  Krok 2: Używając polecenia 'cd', przejdź do folderu NADRZĘDNEGO 
          względem projektu.
          (Przykład: Jeśli projekt leży w Pulpit\java_projekt\FaceAttendProject, 
          musisz znaleźć się w folderze java_projekt).
          
  Krok 3: Uruchom aplikację za pomocą gotowej komendy:    
          Komenda:
          mvn -f FaceAttendProject/pom.xml clean compile exec:java -Dexec.mainClass="pl.projekt.Main"


3. ROZWIĄZYWANIE NAJCZĘSTSZYCH PROBLEMÓW
----------------------------------------------------------------------
  * Błąd: "The term 'mvn' is not recognized" / "mvn: command not found"
    Oznacza, że system operacyjny nie widzi zainstalowanego Mavena. Upewnij się, 
    że Maven jest zainstalowany i dodany do zmiennych PATH. Alternatywą jest 
    uruchomienie projektu w środowisku IDE (np. IntelliJ IDEA), które posiada 
    wbudowanego Mavena.

  * Błąd: "Nie można wczytać modelu z: (...)"
    Aplikacja szuka modelu w złym miejscu. Oznacza to, że znajdujesz się 
    o jeden folder za głęboko (np. w środku FaceAttendProject). W konsoli 
    wpisz 'cd ..' aby cofnąć się o jeden poziom i wpisz komendę startową ponownie.

  * Błąd: "can't open camera by index" (wraz z zamknięciem aplikacji)
    Twój system fizycznie nie widzi kamery. Upewnij się, że:
    1. Kamera nie jest zablokowana fizycznym suwakiem lub przyciskiem na klawiaturze.
    2. Na Linuxie: sprawdź uprawnienia do pliku wideo (uruchom: 
       sudo usermod -aG video $USER i zresetuj komputer).
======================================================================