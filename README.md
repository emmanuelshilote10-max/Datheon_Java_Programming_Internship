# Datheon Java Programming Internship

Four independent Java projects demonstrate console applications, object-oriented design, file processing and basic testing. Each task is in its own folder and uses only the Java standard library.

## Requirements

Install a JDK 17 or newer and ensure both `java -version` and `javac -version` report version 17 or newer. Run the commands below from the repository root. Each task uses the default Java package, so compile it separately.

## Task 1: Academic Grade Manager

Register students, record course scores, calculate class averages and medians, and print report cards through an interactive menu. Scores range from 0 to 100; course grade points are averaged to calculate GPA. Records are held in memory and disappear when the program exits. The sample CSV is reference data and is not automatically imported.

```sh
cd "TASK 1"
javac -encoding UTF-8 Student.java GradeManager.java Main.java
java Main
```

## Task 2: Core Banking Engine

An in-memory banking model with customers, savings and checking accounts, PIN-protected ATM operations, overdraft limits, interest and transaction history. Money uses `BigDecimal`. This is an educational engine, not a production banking system. Run its self-contained test program:

```sh
cd "TASK 2"
javac -encoding UTF-8 *.java
java BankingEngineTest
```

## Task 3: Word Analyzer

Analyze a UTF-8 text file to report total and unique words, sentence count, average sentence length and the ten most frequent words. Words contain Unicode letters or numbers; `.`, `!` and `?` mark sentence endings.

```sh
cd "TASK 3"
javac -encoding UTF-8 WordAnalyzer.java
java WordAnalyzer sample_article.txt
```

Replace `sample_article.txt` with the path to another text file to analyze it.

## Task 4: Digital Library Administration

Manage a catalog and members, search for books, check out copies and process returns. The application loads `books_catalog.csv` from the current directory; pass a different CSV path as an argument if desired. Loans are due after 14 days and overdue returns incur a default fine of 1.00 per day. Changes are held in memory and are not saved to the CSV.

```sh
cd "TASK 4"
javac -encoding UTF-8 Book.java Member.java LibrarySystem.java
java LibrarySystem
```

## Project structure

```text
TASK 1/  Student grade manager and sample data
TASK 2/  Banking model and executable tests
TASK 3/  Word analyzer and sample article
TASK 4/  Library system and sample catalog
```
