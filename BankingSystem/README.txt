BANKING SYSTEM - CSE202 (Java, JavaFX GUI, JDBC + H2 database)

WHERE TO FIND WHAT (open these files in jGRASP)
  Core model (the "model" classes - entities and interfaces):
      Customer.java, Account.java (abstract), SavingsAccount.java, InvestmentAccount.java,
      ChequeAccount.java, Transaction.java, InterestBearing.java, Withdrawable.java,
      BankException.java, WithdrawalNotAllowedException.java, InsufficientFundsException.java
  Boundary / GUI (JavaFX, written in Java code - there are NO .fxml files):
      BankingApp.java (main window), RegistrationForm.java, OpenAccountForm.java, DepositForm.java,
      WithdrawForm.java, BalanceView.java, InterestForm.java, AccountComboBox.java, FormContext.java, Theme.java
  Controllers (no main method - they are opened, not run):
      BankController.java, InterestController.java
      + data objects they hand to the GUI: CustomerInfo.java, AccountInfo.java, TransactionInfo.java
  Persistence (JDBC):
      DatabaseManager.java, CustomerDAO.java, AccountDAO.java, TransactionDAO.java, BankRepository.java,
      DatabaseException.java, schema.sql

SET-UP IN jGRASP (once)
  1. JavaFX (Java 11+ does not include it):
     Settings > Compiler Settings > Workspace > JavaFX tab
       JavaFX Home    = the unzipped JavaFX SDK folder (it contains "lib" and "bin")
       JavaFX Modules = javafx.controls
  2. Jar files in the lib folder - add all three:
     Settings > PATH/CLASSPATH > Workspace > CLASSPATH > New > Browse, once for each of:
       lib/h2.jar            (the database driver)
       lib/junit-4.13.2.jar  (JUnit, for the DAO tests)
       lib/hamcrest.jar      (needed by JUnit)
  3. Put ALL the .java files in one folder, keep lib/ next to them.

WHAT TO RUN (open the file, Compile, then Run - every class below has its own main method)
  Run the application (GUI) .......... BankingApp.java
  Put 10 sample customers in the DB .. LoadSampleData.java   (run once, before BankingApp)

  DAO tests - each one runs on its own:
      CustomerDAOTest.java      (7 tests)
      AccountDAOTest.java       (5 tests)
      TransactionDAOTest.java   (4 tests)
      BankRepositoryTest.java   (4 tests: save and reload through the controller)
  All DAO tests together ............. AllDaoTests.java      (20 tests)
  Everything that needs no window .... RunAllTests.java      (22 business rules + 7 layering + 20 DAO tests)
  Other test classes ................. BankingTests.java, ArchitectureTests.java
  Whole system through the GUI ....... IntegrationTest.java  (opens the real window, then checks the DB)

  Each DAO test uses its own temporary in-memory database, so running it never touches the data in the
  "data" folder. If a test file will not compile ("package org.junit does not exist"), the three jars in
  lib/ are not on the jGRASP CLASSPATH yet (see SET-UP, step 2).

  The controllers, the model and the DAO classes themselves have no main method on purpose. They are used
  by BankingApp and exercised by the tests above.

TO RESET THE DATABASE
  Close the program and delete the "data" folder.

SHOWING THE DATABASE AT THE PRESENTATION
  Close the application, then run:   java -cp lib/h2.jar org.h2.tools.Console
  JDBC URL: jdbc:h2:./data/bankdb     User: sa     Password: (empty)
  Example:  SELECT * FROM customers;   SELECT * FROM accounts;   SELECT * FROM transactions;

GITHUB CODESPACES
  pom.xml is included (JavaFX, H2 and JUnit are downloaded by Maven). Commands are listed at the top of pom.xml.
  The GUI and IntegrationTest need a desktop/display inside the Codespace.

GIT COMMIT FOR THE DATABASE TASK
  git add schema.sql DatabaseManager.java DatabaseException.java CustomerDAO.java AccountDAO.java \
          TransactionDAO.java BankRepository.java CustomerDAOTest.java AccountDAOTest.java \
          TransactionDAOTest.java BankRepositoryTest.java AllDaoTests.java RunAllTests.java TestRunner.java \
          lib/ .gitignore pom.xml
  git add -u
  git commit -m "Add JDBC persistence: H2 schema, DAOs, repository, JUnit DAO tests"
  git push
