# Wetterinformationen abrufen

## Idee

Die Konsolenanwendung fragt nach einem Städtenamen und ruft für diese Stadt aktuelle Wetterdaten ab.
Als externe Schnittstelle wird die kostenfreie Open-Meteo-API verwendet. Die Anwendung zeigt Temperatur,
Windgeschwindigkeit und eine verständliche Beschreibung des Wetterzustands an. Zusätzlich gibt sie eine
kurze Empfehlung dazu, wie man sich bei diesem Wetter kleiden sollte.

## Objektkommunikation und Delegation

Die Klasse `Main` enthält nur den Startaufruf und erstellt `WeatherApplication`.
`WeatherApplication` ist der Koordinator und delegiert die Aufgaben:

- `ConsoleInput` liest und validiert Eingaben und stellt Werte als `String` bereit.
- `OpenMeteoWeatherService` kommuniziert mit der fremden API und gibt `City` beziehungsweise `WeatherData`
  zurück.
- `WeatherLogic` verarbeitet Temperatur und Wettercode und erzeugt Darstellungstexte.
- `ConsoleOutput` zeigt das fertige Ergebnis an.