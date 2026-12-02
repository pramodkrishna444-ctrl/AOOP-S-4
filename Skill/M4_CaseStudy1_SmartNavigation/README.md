# M4 Case Study 1: Smart Navigation System – Blast Radius & Dependency Inversion

Full Q1–Q5 answers are in [`../M4_Case_Studies_Complete_Solutions.md`](../M4_Case_Studies_Complete_Solutions.md#case-study-1-smart-navigation-system--measuring-blast-radius-and-dependency-inversion).

## Run
```powershell
javac -d out-domain src/m4navigation/domain/*.java
java -cp out-domain m4navigation.domain.DeleteInfrastructureTest

javac -d out (Get-ChildItem -Recurse src/*.java).FullName
java -cp out m4navigation.app.NavigationCompositionRoot
```
