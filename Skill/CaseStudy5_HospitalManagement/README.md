# Case Study 5: Hospital Management System – The Cost of Change and SOLID Principles

Full Q1–Q5 answers are in [`../M3_Case_Studies_Complete_Solutions.md`](../M3_Case_Studies_Complete_Solutions.md#case-study-5-hospital-management-system--the-cost-of-change-and-solid-principles).

## Files
- SRP & DIP Registration: [`Patient.java`](./src/hospital/Patient.java), [`PatientValidator.java`](./src/hospital/PatientValidator.java), [`PatientRepository.java`](./src/hospital/PatientRepository.java), [`InMemoryPatientRepository.java`](./src/hospital/InMemoryPatientRepository.java), [`PatientRegistrationService.java`](./src/hospital/PatientRegistrationService.java)
- OCP & Strategy Billing: [`BillingStrategy.java`](./src/hospital/BillingStrategy.java), [`SelfPayBillingStrategy.java`](./src/hospital/SelfPayBillingStrategy.java), [`InsuranceBillingStrategy.java`](./src/hospital/InsuranceBillingStrategy.java), [`BillingService.java`](./src/hospital/BillingService.java)
- LSP, ISP & Factory Diagnostics: [`DiagnosticReport.java`](./src/hospital/DiagnosticReport.java), [`DiagnosticService.java`](./src/hospital/DiagnosticService.java), [`SampleCollectable.java`](./src/hospital/SampleCollectable.java), [`ImagingCapable.java`](./src/hospital/ImagingCapable.java), [`BloodPanelService.java`](./src/hospital/BloodPanelService.java), [`MriScanService.java`](./src/hospital/MriScanService.java), [`DiagnosticServiceFactory.java`](./src/hospital/DiagnosticServiceFactory.java)
- Observer Pattern: [`HospitalEventListener.java`](./src/hospital/HospitalEventListener.java), [`HospitalEventBus.java`](./src/hospital/HospitalEventBus.java)
- Verification: [`HospitalSystemTest.java`](./src/hospital/HospitalSystemTest.java)

## Run
```powershell
javac -d out src/hospital/*.java
java -cp out hospital.HospitalSystemTest
```
