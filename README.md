# Drools project buying game SI
Repozytorium zawierające pliki projektu systemu regułowego w Drools realizowanego na laboratoria z Sztucznej Inteligencji.

Wersja Eclipse IDE: 2021-12 (4.22.0)

JDK: 11

Drools: 7.46.0

## Uruchamianie w Eclipse

Projekt zawiera zależności Drools 7.46.0 w `lib/drools-7.46/` i nie wymaga Maven ani lokalnego Eclipse runtime `DROOLS/Drools`.

1. Zaimportuj katalog repozytorium przez **File > Import > General > Existing Projects into Workspace**.
2. W `Java Build Path` projektu ustaw JDK 11 jako JavaSE-11.
3. Uruchom aplikację przez konfigurację `BuyingGame.launch` (**Run > Run Configurations...** lub **Run As > Java Application**, jeśli Eclipse nie wykryje pliku launch automatycznie).

Drools 7.46 używa starszej wersji XStream wymagającej otwarcia kilku pakietów JDK dla refleksji. Konfiguracja `BuyingGame.launch` zawiera niezbędne opcje `--add-opens`. Jeśli uruchamiasz `BuyingGame` bez tej konfiguracji, dodaj te same opcje ręcznie w **Run Configurations > Java Application > BuyingGame > Arguments > VM arguments**.

Jeżeli Eclipse nadal pokazuje błędy modułów, sprawdź, czy uruchomienie używa JDK 11: **Run Configurations > Execution environment** albo **Installed JREs**.

## Blueprint/Tamplate wszystkich reguł w projekcie 

#### Reguły zadające pytanie
```java
rule "<nazwa>"
	when
		<klasa>( <warunki> )
		not PytanieGUI()
	then
		PytanieGUI pytanie = new PytanieGUI();
		pytanie.setTresc( "<Treść pytania>" ); 
		java.util.List listaOpcji = new java.util.ArrayList();
		listaOpcji.add( "<Opcja 1>" );
		listaOpcji.add( "<Opcja 2>" );
		pytanie.setOpcje( listaOpcji );
		insert( pytanie );
end
```

#### Reguły zbierające odpowiedz
```java
rule "<nazwa>"
	when
		$p : <klasa>( <warunki> )
		$q : PytanieGUI( wybranaOpcja != null )
	then
		modify( $p ) {
			set<Nazwa pola klasy w droolsie zaczynająca się wielka literą>( $q.getWybranaOpcja() )
		};
		retract( $q );
end
```

#### Reguły pokazujące odpowiedz - rekomendacje
```java
rule "<klasa> rekomendacja <nazwa wynikowej gry>"
	when
		<klasa>( <warunki> )
		not KomunikatGUI()
	then
		KomunikatGUI kom = new KomunikatGUI();
		kom.setTytul( "Wynik" );
		kom.setTresc( "<nazwa gry>" );
		insert( kom );
end
```
