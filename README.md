# Kursy walut NBP

Aplikacja internetowa umożliwiająca pobieranie,
zapisywanie i wyświetlanie kursów walut z API NBP.

## Funkcjonalności

- Pobieranie kursów walut z API NBP.
- Zapisywanie danych w bazie PostgreSQL.
- Wyświetlanie kursów w tabeli.
- Filtrowanie według roku, kwartału, miesiąca i dnia.
- Zapobieganie zapisywaniu duplikatów.

## Wykorzystane technologie

- Frontend: Angular, TypeScript, Nginx
- Backend: Java 25, Spring Boot
- Baza danych: PostgreSQL
- Konteneryzacja: Docker, Docker Compose
- Testy backendu: JUnit, Mockito, Testcontainers, Cucumber
- Testy frontendu: Jasmine, Karma

## Uruchomienie aplikacji

Wymagania: Git oraz Docker Desktop.

1. Pobranie repozytorium:

```powershell
git clone https://github.com/JacekJochemczyk/kursy-walut.git
cd kursy-walut
```

2. Utworzenie pliku konfiguracyjnego:

```powershell
Copy-Item .env.example .env
```

W razie potrzeby uzupełnij dane bazy w pliku .env.

3. Uruchomienie aplikacji:

```powershell
docker compose up -d --build
```

4. Dostęp do aplikacji:

- Frontend: http://localhost:4201
- Backend: http://localhost:8081
- PostgreSQL: localhost:5434

5. Zatrzymanie aplikacji:

```powershell
docker compose down
```

## REST API

| Metoda | Endpoint | Działanie |
|---|---|---|
| GET | /currencies | Lista dostępnych walut |
| GET | /currencies/{date} | Kursy z wybranego dnia |
| GET | /currencies/range?from=&to= | Kursy z zakresu dat |
| POST | /currencies/fetch?from=&to= | Pobranie kursów z NBP |

Daty przekazywane są w formacie YYYY-MM-DD.

## Uruchomienie testów

### Backend

Wymagana Java 25 oraz działający Docker Desktop.

```powershell
cd backend
.\mvnw.cmd test
```

### Frontend

W głównym katalogu projektu:

```powershell
docker build --target test -t kursy-walut-frontend-test ./frontend
docker run --rm kursy-walut-frontend-test npm test -- --watch=false --browsers=ChromeHeadless
```

## Wyniki testów

| Rodzaj testów | Wynik |
|---|---:|
| Kontroler REST API | 5/5 |
| Serwis backendu | 4/4 |
| Baza danych | 4/4 |
| Scenariusze Cucumber | 2/2 |
| Kontekst Spring Boot | 1/1 |
| Serwis Angular | 4/4 |
| Komponent Angular | 3/3 |
| Łącznie | 23/23 |

Testy przygotowano zgodnie z podejściem BDD
(Given, When, Then).

## Autor

Jacek Jochemczyk