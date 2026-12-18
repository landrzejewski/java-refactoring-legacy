# Trasy API zamówień

Sprawdzane testem `routesDocumentMatchesRouteTable` - przy zmianie `Routes.ALL` popraw tabelę.

| operacja | obsługa | właściciel | warunek usunięcia |
| --- | --- | --- | --- |
| `placeOrder` | orders-v2 | zespół Zamówienia | 2 tygodnie bez wycofania trasy |
| `orderStatus` | orders-v2 | zespół Zamówienia | 2 tygodnie bez wycofania trasy |
| `cancelOrder` | legacy | zespół Zamówienia | przejęcie przez orders-v2 |
