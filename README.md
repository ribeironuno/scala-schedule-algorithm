# Vivas Schedule

**Team Members:**

- Nuno Ribeiro - 1230201@isep.ipp.pt
- Rui Neto - 1230211@isep.ipp.pt
- Simão Santos - 1230212@isep.ipp.pt

## Domain

> TODO

## Algorithm

> TODO

## Tests

In Scala, a language that supports functional programming, testing takes on a particularly significant role **due to its rich type system**.

Scala's type system is robust and helped us prevent many common programming errors at compile time. However, the type system alone **didn't guarantee the correctness of business logic** or runtime behaviors such as overlapping availabilities or repeated student IDs. Testing (unit tests and functional tests) ensured that the application behaved as expected, catching domain errors that the type system couldn't.

After testing the XML parsing, the FCFS algorithm's logic for scheduling, and the generation of output XML, we noticed that all functioned as expected. Tests were key to built a reliable system.

### Tool used

To test our work, we used `org.scalatest`. ScalaTest is the most flexible and most popular testing tool in the Scala ecosystem. By offering deep integration with tools such as sbt, ScalaTest made it easy to take our testing to a more productive level.

Example on how we used Scala Test:

```scala
class SimpleTypesTest extends AnyFunSuiteLike:
  test("Valid resource ID for teacher"):
    val resourceId = ResourceId.from("T001")
    assert(resourceId.fold(_ => false, _ => true))
```

### Test cases and strategy

In our project, we opted to heavily focus on unit testing and some functional testing. Unit testing helped us along all the project development to verify if the domain classes and objects were actual reliable to use in our algorithm. Functional tests were helpful to compare an input XML with the expected output.

#### Unit Tests

Unit tests form the backbone of our project's validation strategy, ensuring each class, object, simple type, and service operates as expected across a variety of scenarios. These tests are meticulously designed against predefined criteria **to guarantee that every component functions correctly**.

The unit tests for our project are organized within the directory `src/test/scala/pj/domain`. The table below provides a detailed summary of these tests, showcasing the rigor and successful outcomes of our efforts:

| Entity               | Tests Done | Successful Tests | Status         |
 | -------------------- | ---------- | ---------------- | -------------- |
| IntervalAlgebraTests | 34         | 34               | All Passed     |
| IntervalServiceTests | 7          | 7                | All Passed     |
| ListServiceTest      | 9          | 9                | All Passed     |
| ScheduleServiceTest  | 5          | 5                | All Passed     |
| VivaServiceTest      | 6          | 6                | All Passed     |
| XMLToDomainTest      | 4          | 4                | All Passed     |
| DomainToXMLTest      | 2          | 2                | All Passed     |
| TeacherResourceTest  | 6          | 6                | All Passed     |
| ExternalResourceTest | 6          | 6                | All Passed     |
| VivaTest             | 5          | 5                | All Passed     |
| ScheduleVivaTest     | 1          | 1                | All Passed     |
| SimpleTypesTest      | 25         | 25               | All Passed     |
| TimeIntervalTest     | 5          | 5                | All Passed     |
| VivaJuryTest         | 7          | 7                | All Passed     |
| **Total**            | **122**    | **122**          | **All Passed** |

#### Functional Tests

To further validate our algorithm, functional tests were conducted using XML inputs and outputs. These tests were aimed at replicating "real-world" usage to ensure the algorithm not only works theoretically **but also performs under unknown operational conditions**. The tests and their corresponding XML files are located in `files/test/ms01` and `src/test/scala/pj/domain/schedule/ScheduleMS01Test.scala`, respectively.

| Entity           | Tests Done | Successful Tests | Status         |
 | ---------------- | ---------- | ---------------- | -------------- |
| ScheduleMS01Test | 6          | 6                | All Passed     |
| **Total**        | **6**      | **6**            | **All Passed** |

#### Tests results

During the course of developing the vivas scheduling project, we encountered and resolved several bugs, thanks to our rigorous testing regime. Despite these challenges, **all 128 tests conducted across both unit and functional testing phases were successful**. This flawless execution of tests not only reaffirms the reliability of our domain but also validates the effectiveness of our scheduling algorithm.