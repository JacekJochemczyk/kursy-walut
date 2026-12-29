Feature: Pobieranie kursów walut

  Scenario: Pobranie nowego kursu waluty
    Given w bazie nie ma kursu EUR
    And NBP udostępnia kurs EUR
    When użytkownik pobiera kursy walut
    Then liczba nowych kursów wynosi 1

  Scenario: Ponowne pobranie kursu waluty
    Given w bazie znajduje się kurs EUR
    And NBP udostępnia kurs EUR
    When użytkownik pobiera kursy walut
    Then liczba nowych kursów wynosi 0