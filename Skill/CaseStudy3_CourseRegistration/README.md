# Case Study 3: University Course Registration System – Interfaces, Abstract & Sealed Classes

Full Q1–Q5 answers are in [`../M3_Case_Studies_Complete_Solutions.md`](../M3_Case_Studies_Complete_Solutions.md#case-study-3-university-course-registration-system--interfaces-abstract-classes-and-sealed-classes).

## Files
- Role Interfaces (ISP): [`Registerable.java`](./src/registration/Registerable.java), [`Assessable.java`](./src/registration/Assessable.java), [`PrerequisiteCheckable.java`](./src/registration/PrerequisiteCheckable.java), [`LabResourceAllocatable.java`](./src/registration/LabResourceAllocatable.java), [`ResearchSupervisable.java`](./src/registration/ResearchSupervisable.java)
- Sealed Hierarchy: [`Course.java`](./src/registration/Course.java) (`permits RegularCourse, LabCourse, ElectiveCourse, ResearchCourse`), [`RegularCourse.java`](./src/registration/RegularCourse.java), [`LabCourse.java`](./src/registration/LabCourse.java), [`ElectiveCourse.java`](./src/registration/ElectiveCourse.java), [`ResearchCourse.java`](./src/registration/ResearchCourse.java)
- [`CourseRegistrationService.java`](./src/registration/CourseRegistrationService.java) — ISP generic registration + exhaustive pattern-matching `switch`
- [`CourseRegistrationTest.java`](./src/registration/CourseRegistrationTest.java) — Lightweight stub unit test & sealed policy test

## Run
```powershell
javac -d out src/registration/*.java
java -cp out registration.CourseRegistrationTest
```
