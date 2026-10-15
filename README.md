# Student Grading System

A console application written in **plain Java 17** that lets a teacher record student marks, calculates each
student's average and letter grade, and ranks the whole class. It is a practice project I built to strengthen
my core Java skills: object-oriented design, collections, file I/O, input validation and unit testing.

## Features

- Add and remove students (identified by admission number)
- Enter or update marks per subject (each mark must be between 0 and 100)
- Automatic average and letter grade for every student
- Class ranking, highest average first, with tied students sharing a rank
- Class statistics: class average, highest and lowest average, grade distribution, per-subject averages
- Individual student reports showing every mark, the average, the grade and the class rank
- Export the ranking to a CSV file that opens in Excel or Google Sheets
- Data is saved automatically after every change and reloaded the next time you start

## Grading scale

Grades are based on a student's **average** mark.

| Average            | Grade |
|--------------------|-------|
| 70 and above       | A     |
| 60 to below 70     | B     |
| 50 to below 60     | C     |
| 40 to below 50     | D     |
| 0 to below 40      | E     |

## How the calculations work

- **Average**: the mean of all marks recorded for the student, rounded to two decimal places.
- **Grade**: taken from the *rounded* average, so the grade always agrees with the number shown on screen.
- **Ranking**: highest average first. Students with identical averages share a rank and the next rank is
  skipped (1, 2, 2, 4). Tied students are listed alphabetically. Students with no marks are not ranked.
- **Subjects** are matched ignoring case, so "maths" and "Maths" count as the same subject.
- A student's average only covers the subjects they have marks for. If students sit different numbers of
  subjects, enter marks for every subject so rankings compare like with like.

## Requirements

- JDK 17 or newer (`java -version` and `javac -version` should both work)
- Maven 3.9+ is optional. You can compile with `javac` alone, or open the folder in IntelliJ IDEA, VS Code or
  Eclipse.

## Run it

### Option A: Maven

```bash
mvn package
java -jar target/grading-system.jar
```

### Option B: plain javac (no Maven)

macOS / Linux:

```bash
mkdir out
javac -d out $(find src/main -name "*.java")
java -cp out com.joanmunyi.grading.Main
```

Windows (PowerShell):

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName
java -cp out com.joanmunyi.grading.Main
```

Your data is stored in `data/gradebook.csv`. To use a different file, pass its path as an argument:
`java -jar target/grading-system.jar path/to/class.csv`.

### Try it with sample data

```bash
mkdir data
cp sample-data/sample-class.csv data/gradebook.csv      # Windows: copy sample-data\sample-class.csv data\gradebook.csv
```

Then start the app and choose option 6 to see a ranking of six fictional students.

## Example session

```
Class ranking
Rank   Adm No       Name             Average  Grade
1      S001         Amina Wanjiru      82.00      A
2      S002         Brian Otieno       64.00      B
2      S005         Esther Njeri       64.00      B
4      S003         Cynthia Mwangi     46.00      D
5      S004         David Kamau        34.33      E
```

## Run the tests

```bash
mvn test
```

The suite has 40 tests: every grade boundary (39.99 / 40, 49.99 / 50 and so on), average and rounding rules,
ranking and ties, class statistics, saving and loading, malformed data files, and scripted end-to-end menu
sessions.

## Project structure

```
src/main/java/com/joanmunyi/grading
├── Main.java                         entry point
├── model/                            Student, Grade, RankedStudent, Validation
├── service/                          GradeBook (business rules), ClassStatistics
├── storage/                          CsvGradeBookRepository, RankingCsvExporter
├── ui/                               ConsoleUi (menu)
└── util/                             Rounding
src/test/java/...                     JUnit 5 tests mirroring the packages above
sample-data/sample-class.csv          fictional students for trying the app
```

The business logic in `GradeBook` has no input or output code, so it can be reused behind a different
interface (for example a web API or a GUI) without changes.

## Data file format

```
STUDENT,S001,Amina Wanjiru
MARK,S001,Mathematics,82
```

Names and subjects cannot contain commas. The app refuses to load a file with bad data and reports the line
number. The `data/` folder is git-ignored so real student records are never committed.

## Limitations and ideas for extending it

- All subjects carry equal weight. Weighted subjects would be a natural next step.
- Single user, no login: it is a local tool, not a multi-teacher system.
- Possible extensions: multiple classes or terms, a JavaFX or Spring Boot front end, import from Excel.
