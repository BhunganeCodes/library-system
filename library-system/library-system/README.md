# 📚 Library System — Java OOP Assessment

> **Package:** `za.co.bhunganecodes.library`
> **Assessment weight:** Implementation 60% · UML 25% · Long Question 15%
> **Pass mark:** 60%

---

## Project overview

A Java simulation of a book-lending library that manages a catalogue of books,
tracks available copies, and processes member loans. The project demonstrates
**Encapsulation** and **Inheritance** as core OOP principles.

This project is slightly more involved than the clinic system — the `Book` class
manages its own copy count, the `Loan` class interacts with `Book` directly, and
the `Library` subclasses implement different late-fee policies.

---

## Project structure

```
library-system/
├── pom.xml
├── README.md
├── answers.txt
├── uml.pdf                              ← export your draw.io diagram here
└── src/
    ├── main/java/za/co/bhunganecodes/library/
    │   ├── Main.java
    │   ├── model/
    │   │   ├── Author.java              ← Step 1
    │   │   ├── Book.java                ← Step 2
    │   │   └── Loan.java                ← Step 3
    │   └── service/
    │       ├── Library.java             ← Step 4 (abstract)
    │       ├── PublicLibrary.java       ← Step 5
    │       └── AcademicLibrary.java     ← Step 5
    └── test/java/za/co/bhunganecodes/library/
        ├── AuthorTest.java
        ├── BookTest.java
        ├── LoanTest.java
        └── LibraryTest.java
```

---

## Getting started

### Prerequisites

| Tool  | Minimum version |
|-------|-----------------|
| Java  | 25              |
| Maven | 3.8+            |

> **Windows tip:** make sure your `JAVA_HOME` environment variable points to your
> JDK 25 installation directory (e.g. `C:\Program Files\Java\jdk-25`).
> Verify with `java -version` in a command prompt.

### Clone and build

```bash
git clone <your-repo-url>
cd library-system
mvn clean compile
```

### Run all tests

```bash
mvn clean test
```

### Run a single test class

```bash
mvn clean test -Dtest=AuthorTest
mvn clean test -Dtest=BookTest
mvn clean test -Dtest=LoanTest
mvn clean test -Dtest=LibraryTest
```

### Run the demo entry point

```bash
mvn compile exec:java -Dexec.mainClass="za.co.bhunganecodes.library.Main"
```

---

## Implementation guide (TDD workflow)

This project follows **spec-driven development** and **TDD (Test-Driven Development)**.
The tests are written first; your job is to make them pass by implementing the
`TODO` steps in each class.

Work through the steps **in order** — later classes depend on earlier ones.

---

### Step 1 — `Author`

`src/main/java/.../model/Author.java`

- Declare private fields: `fullName` (String) and `birthYear` (int)
- Implement the constructor, accessors, `updateName(String)`, and `toString()`
- `updateName` must throw `IllegalArgumentException` for null or blank values
  (use `newName.isBlank()` to check for blank — remember to guard against null first!)
- `toString` format: `"Chinua Achebe (b. 1930)"`

```bash
mvn clean test -Dtest=AuthorTest
```

---

### Step 2 — `Book`

`src/main/java/.../model/Book.java`

- Declare private fields: `title`, `authors` (List<Author>), `isbn`,
  `totalCopies`, and `availableCopies`
- Constructor must throw `IllegalArgumentException` if `totalCopies < 1`
- Constructor must store a **defensive copy** of the incoming author list
- `availableCopies` starts equal to `totalCopies`
- `checkOut()` decrements `availableCopies`; throws `IllegalStateException` if 0
- `checkIn()` increments `availableCopies`; throws `IllegalStateException` if
  already at `totalCopies`
- `authors()` returns a **defensive copy**
- `toString` format: `"\"Things Fall Apart\" by Chinua Achebe (b. 1930) [ISBN: 978-0-435-90554-6] — 3/3 available"`
  (use `" & "` to join multiple authors)

```bash
mvn clean test -Dtest=BookTest
```

> **Why defensive copies?** Storing or returning the original list reference
> lets callers silently mutate a book's author list. Defensive copies protect
> encapsulation by ensuring the internal state is only changed through the
> class's own methods.

---

### Step 3 — `Loan`

`src/main/java/.../model/Loan.java`

- The `LoanStatus` enum is already declared for you: `ACTIVE`, `RETURNED`
- Declare private fields: `loanId`, `memberName`, `book`, `status`
- Constructor sets `status` to `ACTIVE` and **calls `book.checkOut()`**
- `returnBook()` sets `status` to `RETURNED` and **calls `book.checkIn()`**
- `returnBook()` must throw `IllegalStateException` if the loan is already `RETURNED`
- `toString` format: `"Loan #1 | Member: Thabo | Book: Things Fall Apart | Status: ACTIVE"`

```bash
mvn clean test -Dtest=LoanTest
```

---

### Step 4 — `Library` (abstract class)

`src/main/java/.../service/Library.java`

- Declare private fields: `libraryName`, `catalogue` (HashMap<String, Book>),
  `loanLedger` (ArrayList<Loan>), `loanCounter`
- `issueLoan` uses `++loanCounter` so the first loan gets ID 1
- `issueLoan` throws `IllegalArgumentException` if the ISBN is not in the catalogue
  (the `IllegalStateException` for no available copies is thrown automatically
  by `book.checkOut()` inside the `Loan` constructor — you don't need to handle it)
- `getActiveLoans()` filters `loanLedger` for `ACTIVE` status and returns an
  unmodifiable list
- Return unmodifiable collections from `getCatalogue()` and `getLoanLedger()`
- `calculateLateFee(int)` is abstract — subclasses implement it

---

### Step 5 — `PublicLibrary` & `AcademicLibrary`

`src/main/java/.../service/PublicLibrary.java`
`src/main/java/.../service/AcademicLibrary.java`

Both extend `Library`. Constructor calls `super(libraryName)`.

Each implements `calculateLateFee(int daysLate)` with its own policy:

**PublicLibrary** (two-tier):
- First 7 days → **R 2.00 / day**
- Beyond 7 days → **R 5.00 / day** (in addition to the first-tier amount)
- Hints: `Math.min(daysLate, 7)` · `Math.max(0, daysLate - 7)`

**AcademicLibrary** (flat rate):
- **R 10.00 / day** for every day overdue

```bash
mvn clean test -Dtest=LibraryTest
```

---

## Running all tests (final check)

```bash
mvn clean test
```

Your goal: **all tests green** before submission.

---

## UML class diagram

Produce your diagram using **draw.io only**. Export as `uml.pdf` and place it
in the root of this project.

Your diagram must show:
- All **6 classes** with fields, types, and access modifiers (`+` / `-` / `#`)
- All **methods** with return types and parameters
- **Inheritance arrows** (PublicLibrary → Library, AcademicLibrary → Library)
- **Association arrows**:
  - Book → Author (a book has many authors)
  - Loan → Book (a loan references one book)
  - Library → Book (catalogue)
  - Library → Loan (loan ledger)

---

## Long question

Answer the long question in `answers.txt`. Do not change the format of that file.

---

## Submission checklist

- [ ] All TODO comments replaced with working implementations
- [ ] `mvn clean compile` passes with no errors
- [ ] `mvn clean test` passes with all tests green
- [ ] `uml.pdf` placed in project root (exported from draw.io)
- [ ] `answers.txt` completed
- [ ] Project pushed to your submission repository
