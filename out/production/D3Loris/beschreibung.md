# Wetterinformationen abrufen

## Idee

Die Konsolenanwendung fragt nach einem Städtenamen und ruft für diese Stadt aktuelle Wetterdaten ab.
Als externe Schnittstelle wird die kostenfreie Open-Meteo-API verwendet. Die Anwendung zeigt Temperatur,
Windgeschwindigkeit und eine verständliche Beschreibung des Wetterzustands an. Zusätzlich gibt sie eine
kurze Empfehlung dazu, wie man sich bei diesem Wetter kleiden sollte.

## Beispielablauf

1. Die Anwendung begrüsst die Benutzerin oder den Benutzer.
2. Es wird ein Städtenamen eingegeben, zum Beispiel `Zürich`.
3. Die Eingabe wird geprüft. Eine leere Eingabe oder ein Städtename mit Zahlen führt zu einer eigenen
   `InvalidUserInputException`.
4. Der Stadtnamen wird über die Open-Meteo-Geocoding-Schnittstelle in Koordinaten umgewandelt.
5. Mit diesen Koordinaten wird die Wetter-Schnittstelle aufgerufen.
6. Die Logik übersetzt den Wettercode und erstellt eine Kleidungs-Empfehlung.
7. Das Ergebnis wird auf der Konsole ausgegeben.

## Objektkommunikation und Delegation

Die Klasse `Main` enthält nur den Startaufruf und erstellt `WeatherApplication`.
`WeatherApplication` ist der Koordinator und delegiert die Aufgaben:

- `ConsoleInput` liest und validiert Eingaben und stellt Werte als `String` bereit.
- `OpenMeteoWeatherService` kommuniziert mit der fremden API und gibt `City` beziehungsweise `WeatherData`
  zurück.
- `WeatherLogic` verarbeitet Temperatur und Wettercode und erzeugt Darstellungstexte.
- `ConsoleOutput` zeigt das fertige Ergebnis an.

So werden keine Werte versteckt weitergereicht: Koordinaten, Stadtnamen und Wetterdaten werden als Objekte
zwischen den Klassen mitgegeben. Die Hauptlogik ruft gezielt Methoden anderer Objekte auf (Delegation).

## Trennung

- **User-Input:** `ConsoleInput`
- **Anwendungsablauf und Delegation:** `WeatherApplication`
- **Logik:** `WeatherLogic`
- **Fremde Schnittstelle:** `OpenMeteoWeatherService`
- **Ausgabe:** `ConsoleOutput`

Die `main`-Methode enthält keine Eingabe-, API- oder Wetterlogik.