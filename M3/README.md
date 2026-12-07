# KN-M3: Klassendiagramm – Kaffee-Bestellapplikation (Beschreibung A)

## Ausgangslage (Beschreibung A)
Die Applikation wird zur Bestellung von Kaffee-Sorten verwendet. Der Benutzer wählt gewünschte Kaffeesorten (z.B. *Café Misto*, *Café Latte*, *Decaf*) und die jeweilige Anzahl. Die Positionen werden vor der Bestätigung aufgelistet. Anschliessend wählt der Benutzer eine Zahlungsart (*Kreditkarte*, *PostFinance* oder *Debit Card*), woraufhin der entsprechende Zahlungsservice aufgerufen und gegebenenfalls eine Gebühr zum Totalbetrag addiert wird.

## UML-Klassendiagramm

![Klassendiagramm Kaffee-Bestellapplikation](./Klassendiagramm.png)

*(Generiert mit PlantUML aus [Klassendiagramm.puml](./Klassendiagramm.puml))*

## Designentscheidungen: Hierarchie vs. Interfaces

| Bereich | Gewählte Struktur | Begründung |
| :--- | :--- | :--- |
| **Zahlungsarten** (`PaymentService`) | **Interface** (`<<interface>>`) | Die Zahlungsanbieter (Kreditkarte, PostFinance, Debit Card) unterscheiden sich stark in ihrer internen Logik, den benötigten Daten (`cardNumber`, `accountId`, `iban`) und der Gebührenberechnung. Durch das Interface (*Strategy Pattern*) bleibt `Order` unabhängig von konkreten Anbietern. Neue Zahlungsarten (z.B. *Twint*, *Apple Pay*) können ergänzt werden, ohne `Order` anzupassen (*Open/Closed Principle*). |
| **Bestellbare Produkte** (`Orderable`) | **Interface** (`<<interface>>`) | `OrderItem` hängt nur vom Interface `Orderable` ab, nicht direkt von `Coffee`. Falls der Shop später auch Nicht-Kaffees (z.B. *Gipfeli*, *Tee*) anbietet, können diese `Orderable` implementieren, ohne den Bestellprozess umzubauen. |
| **Kaffeesorten** (`Coffee`) | **Abstrakte Klasse / Vererbung** | Alle Kaffeesorten teilen gemeinsame Attribute (`name`, `basePrice`, `size`) und Basisverhalten (`getName()`, `getPrice()`). Hier ist eine klassische *IST-ein*-Hierarchie sinnvoll, um Code-Duplikation zu vermeiden. |

## Verwendete UML-Beziehungen

- **Komposition (`*--`, starke HAT-Beziehung):** `Order` enthält `OrderItem` (`1` zu `1..*`). Eine Bestellposition existiert nur innerhalb einer Bestellung.
- **Gerichtete Assoziation (`-->`, HAT-Beziehung):**
  - `OrderItem` referenziert ein `Orderable` (`0..*` zu `1`).
  - `Order` nutzt einen `PaymentService` (`0..*` zu `0..1`).
- **Realisierung (`..|>`, IST-ein / Interface):** `Coffee` implementiert `Orderable`; `CreditCardService`, `PostFinanceService` und `DebitCardService` implementieren `PaymentService`.
- **Generalisierung (`--|>`, IST-ein / Vererbung):** `CafeMisto`, `CafeLatte` und `Decaf` erben von der abstrakten Klasse `Coffee`.
