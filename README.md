# Vivas Schedule

**Team Members:**

- Nuno Ribeiro - 1230201@isep.ipp.pt
- Rui Neto - 1230211@isep.ipp.pt
- Simão Santos - 1230212@isep.ipp.pt

# Index

- [Executive Summary - Milestone 1](#executive-summary---milestone-1)
  - [Domain](#domain)
    - [Domain Constraints](#domain-constraints)
  - [Algorithm](#algorithm)
      - [Calculate all interval intersections for viva resources](#calculate-all-interval-intersections-for-viva-resources)
  - [Tests](#tests)
    - [Tool used](#tool-used)
    - [Test cases and strategy](#test-cases-and-strategy)
      - [Unit Tests](#unit-tests)
      - [Functional Tests](#functional-tests)
    - [Tests results](#tests-results)
- [Executive Summary - Milestone 2](#executive-summary---milestone-2)
  - [Approach](#approach)
  - [Generators](#generators)
    - [Resource allocation](#resource-allocation)
  - [Properties](#properties)
  - [Observations](#observations)


# Executive Summary - Milestone 1

## Domain

Given the problem, it was necessary to model the domain, in order to support all the operations needed for the viva scheduling, and to guarantee a correct creation of domain inside of all detected constraints. On the image bellow, is possible to see the domain diagram.

![img](imgs/image.png)

In order to guarantee the base properties to all domain, it was created simple types based on the opaque types. We used this kind of strategy to hide the real type to the outside, allowing only the operations defined by the extensions methods that we defined. Also, it constraints the creation to guarantee that all values created are inside the domain boundaries. With this in mind, it was created the following simple types:

- **ResourceId**: Represents a resource ID, ensuring that all adhere to the domain pattern. The validation it was done by regex pattern.
- **ResourceName**: Represents the resource name, ensuring that all created names are valid, i.e, not blank.
- **IntervalDateTime**: Represents the date and time values used in the all domain logic.
- **AvailabilityAgendaPreference**: Represents the preference used for the agenda (input file) of a Viva, where it only supports values from 1 to 5.
- **VivaTitle**: Represents a valid title, i.e., not blank.
- **VivaStudent**: It represents a student from Viva, however, we could treat a student as a class, but given that only the name appears in the domain, it was decided that it's enough to represent only the name. 
- **SchedulePreference**: Represents a schedule preference - a positive integer.
- **VivaDuration**: Represents the duration of the Viva.

The domain diagram illustrates the creation of an abstraction within the resources to facilitate the detection of roles, rather than relying on a flag within the class, for example. This design decision reduces the responsibility for creating a `VivaJury`, as the incoming data is validated. Each resource is associated with a list of agenda availabilities, each with a preference ranking from 1 to 5, depending on the resource's choice. 

These availabilities are represented through the `TimeInterval` abstraction, encapsulated within a Trait, making an Algebraic Data Types. The goal is to centralize all values related to time intervals. This allows service functions such as Allen's Algebra to utilize the logic within the Trait `Interval` and extend its applicability across all data types containing start and end times.

Additionally, this approach allows for centralized interval validation. By ensuring the base class's validation, so, other classes can accept it as a parameter and skip individual validation steps. This simplifies the process. 

Both logics, are demonstrated in the snippet below.

```scala
sealed trait Interval:
  val start: IntervalDateTime
  val end: IntervalDateTime

final case class TimeInterval private(override val start: IntervalDateTime,
                                      override val end: IntervalDateTime) extends Interval

final case class AvailabilityAgenda(timeInterval: TimeInterval,
                                    preference: AvailabilityAgendaPreference) extends Interval:
  override val start: IntervalDateTime = timeInterval.start
  override val end: IntervalDateTime = timeInterval.end

final case class AvailabilitySchedule(timeInterval: TimeInterval,
                                      preference: SchedulePreference) extends Interval:
  override val start: IntervalDateTime = timeInterval.start
  override val end: IntervalDateTime = timeInterval.end

object TimeInterval:
  def from(start: IntervalDateTime, end: IntervalDateTime): Result[TimeInterval] =
    if (start.isBefore(end)) Right(TimeInterval(start, end))
    else Left(InvalidTimeInterval("start datetime not before end datetime"))
```

In the remainder of the domain, it is noticeable that a `Viva` will contain a `VivaJury`, which must consist of at least two resources: a president and an advisor. Additionally, a `Viva` can be allocated to an `Agenda`, which serves as the input, or to be part of an validated schedule, which serves as the output. 

For the output, it's necessary to aggregate all the preferences for each `Viva` individually, as well as across all documents

### Domain Constraints

A crucial step in the construction of domain is to guarantee that all domain created is correct. With this in mind, smart constructors were used whenever there is a possibility of error of creating the class, given the input parameter. 

The logic mentioned earlier is demonstrated in the snippet below. Here, a companion object receives the parameters and creates the value, where it can be either a valid value or a domain error. Meanwhile, the `VivaJury` constructor is private to ensure that all constructions of juries came from the smart constructor

```scala
final case class VivaJury private(president: Teacher,
                                  advisor: Teacher,
                                  coAdvisors: List[Resource],
                                  supervisors: List[External])

object VivaJury:

  def from(president: Teacher, advisor: Teacher, coAdvisors: List[Resource], supervisors: List[External]): Result[VivaJury] =
    if (hasDuplicates(president :: advisor :: coAdvisors ::: supervisors))
      Left(InvalidVivaJuryConstitution("there is duplicates of resources on the different positions of the jury viva"))
    else
      Right(VivaJury(president, advisor, coAdvisors, supervisors))
```

After a brief explanation of how we try to apply security to the domain, some of the constraints used will be presented. It's important to note that before it was described the SimpleTypes validation, which will be ignored for this purpose:

<table>
  <thead>
    <tr>
      <th>Class</th>
      <th>Validations</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td>VivaJury</td>
      <td>Cannot have duplicated resources. Here the comparison is based on the ResourceId, and not based on reference</td>
    </tr>
    <tr>
      <td>TimeInterval</td>
      <td>The start it must be before of the end time</td>
    </tr>
    <tr>
      <td>Resources</td>
      <td>It cannot have overlap availabilities, e.g, a resource that as a availability of (10h00-11h00) cannot have another of (10h30-11h15). Also, it cannot have a empty availabilities list</td>
    </tr>
      <tr>
      <td>Schedule Viva</td>
      <td>Cannot have a empty list of Vivas</td>
    </tr>
    </tr>
      <tr>
      <td>Agenda</td>
      <td>Cannot have a empty list of Vivas. Cannot have more than 1 viva per student. Vivas cannot have duplicated titles.</td>
    </tr>
  </tbody>
</table>

## Algorithm

The algorithm aims to schedule vivas using a First Come, First Served approach, which means scheduling each viva for the 
earliest available time when all its required resources are free. Success means scheduling all vivas, while failure means 
some vivas couldn't be scheduled due to resource unavailability.

An important aspect of this algorithm is to remember that scheduling a viva makes the corresponding time interval become 
unavailable for its resources. To manage this logic, we utilize a hashmap where the ResourceId serves as the key, and 
the list of availabilities serves as the value. Whenever a new viva is scheduled, the hashmap is rebuilt to reflect the 
revised availabilities.

The next image shows a graphical representation of the algorithm.

![](./imgs/algorithm.png)

#### Calculate all interval intersections for viva resources

In this phase of the algorithm, it is assumed that all resource availabilities are sorted. We begin by selecting two 
members from the viva jury and proceed to compute all potential intervals where the viva duration can be accommodated. 
These intervals are determined by identifying intersections between the chosen jury's schedules. Next, we compare these 
resulting intersections with the availabilities of another member of the viva jury, repeating the process until all jury 
members' availabilities have been considered.

To mitigate the excessive number of comparisons between availabilities, the algorithm incorporates the following 
efficiency rules:

- Given that availabilities are ordered, if we compare availability A1 with B1 and find that B1 **ends before**, **at 
the same time as**, **or after a period of time during which the viva duration doesn't fit**, we can infer that B1 
will never intersect with A2 (the availability following A1 on the list).
- Given the ordered nature of availabilities, when comparing availability A1 with B1, if B1 **ends after**, 
**at the same the time as**, **or before a period of time during which the viva duration doesn't fit**, we can infer 
that A1 will never intersect with B2 (the availability following B1 on the list).
- When comparing with the availabilities of the last resource, the algorithm halts its search for further 
intersections upon finding the first one.

Additionally, the calculation of preferences occurs dynamically during this process. Whenever two availabilities are 
intersected, the resulting availability inherits a preference equal to the sum of the preferences from the source 
availabilities.

To help you grasp this important part of the algorithm, the images below show a step-by-step process for calculating 
possible viva schedule intervals. Keep in mind that the **vivas duration is 1h**.

On the following image, the availabilities of two resources are shown. We start by comparing the earliest availability of 
Resource 1 (highlighted in yellow) with the availabilities of Resource 2, also starting with its earliest slot 
(marked in blue). The resulting intersection is depicted in green.

![](./imgs/algorithm-1.png)

Before proceeding to evaluate the next availability of Resource 2, we halt consideration of the initial availability 
from Resource 2, as it couldn't intersect with any subsequent availabilities of Resource 1.
Following this, we advance the blue pointer to the next availability from Resource 2 and conduct the intersection, 
resulting in the intersection show in green. 

![](./imgs/algorithm-2.png)

At this point, given that the current availability from Resource 1 does not
intersect with any subsequent availabilities from Resource 2, we proceed by shifting the yellow pointer to the next
availability. By repeating the same logic of the last images we produce a new intersection.

![](./imgs/algorithm-3.png)


Finally, we acquire all the possible availability intersections between the two resources. Subsequently, we iterate this 
process by comparing these resultant intersections with the availabilities of the subsequent viva jury resource.

![](./imgs/algorithm-4.png)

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

### Tests results

During the course of developing the vivas scheduling project, we encountered and resolved several bugs, thanks to our rigorous testing regime. Despite these challenges, **all 128 tests conducted across both unit and functional testing phases were successful**. This flawless execution of tests not only reaffirms the reliability of our domain but also validates the effectiveness of our scheduling algorithm.

# Executive Summary - Milestone 2

## Approach

For our Property-based tests, we chose a **Bottom-up** approach, emphasizing a "component-centric" strategy. This method prioritizes generating and testing individual components before incorporating them into larger structures. By focusing on each component independently, we could swiftly detect defects in object creation and logic, enabling timely corrections before integration into more complex tests.

We began by testing the `SimpleTypes`, as they constitute the least complex components of our algorithm. Once we verified the soundness of these basic elements, we progressed to develop generators and properties for the components that rely on them. This incremental approach continued until we successfully generated and tested **the creation a complete agenda**. This systematic process ensured not only the functionality of our algorithm but also the clarity and precision of each component, from the most elementary to the most intricate.

## Generators

> [!NOTE]
> All the following generators make use of the `transformResultIntoGen` function. This function is responsible to convert a Result[T] into a Gen[T] when we create an instance using its smart constructor.

***genResourceId***

This generator generates a `ResourceId`. It ensures that each generated ID is unique within the context of the provided list of existing IDs (`rids`). It employs recursion to handle cases where a generated ID coincides with an existing one. The function starts by determining a prefix based on the `isTeacher` parameter. If `isTeacher` is `true`, the prefix is set to "T"; otherwise, it's set to "E".

Within a defined range (`RESOURCE_ID_MIN` to `RESOURCE_ID_MAX`), a random numeric ID is generated using `Gen.chooseNum` and formatted with leading zeros (e.g., "001", "002", etc.) and appended to the prefix to form a complete resource ID. If the generated ID already exists in the list, the function recursively calls itself to generate a new ID until a unique one is obtained.

***genResourceName***

This generator generates a random `ResourceName`. It starts by choosing a random length for the name within a specified range (`RESOURCE_NAME_LENGTH_MIN` to `RESOURCE_NAME_LENGTH_MAX`). Then, it generates a list of lowercase alphabetic characters of that length.

***getAvailabilityAgendaPreference***

This generator generates an `AvailabilityAgendaPreference` by first selecting a random preference value within a specified range (`AVAILABILITY_AGENDA_PREFERENCE_MIN` to `AVAILABILITY_AGENDA_PREFERENCE_MAX`). Then, it uses a conversion function to transform this value into an AvailabilityAgendaPreference object, handling any potential domain errors.

***genVivaTitle***

This generator generates a unique `VivaTitle` by first generating a random string of lowercase alphabetic characters within a specified length range (`VIVA_TITLE_LENGTH_MIN` to `VIVA_TITLE_LENGTH_MAX`). Then, it transforms this string into a `VivaTitle` object. Finally, it checks if the generated title already exists in the provided list of titles (`vtl`).

***genVivaStudent***

This generator generates a unique `VivaStudent` by first generating a random string of lowercase alphabetic characters within a specified length range (`VIVA_STUDENT_LENGTH_MIN` to `VIVA_STUDENT_LENGTH_MAX`). Then, it transforms this string into a `VivaStudent` object. Finally, it checks if the generated student already exists in the provided list of students (`vsl`).

***genDuration***

This generator generates a `VivaDuration`, representing the duration of a viva session. It does so by randomly selecting values for hours, minutes, and seconds within their respective valid ranges (0-23 for hours, 0-59 for minutes and seconds). However, if both hours and minutes are zero, it ensures that the seconds are between 1 and 59 **to avoid a duration of zero**. The selected values are then formatted into a string representing the duration (`hh:mm:ss`), and finally transformed into a VivaDuration object.

***genDurationWithCeiling***

This generator generates a `VivaDuration` with a ceiling limit specified by the received parameter. It starts by determining the maximum possible duration in seconds based on the ceiling. Then, it randomly selects values for hours, minutes, and seconds within their respective valid ranges, **ensuring that the total duration does not exceed the ceiling**. The selected values are then formatted into a string representing the duration (`hh:mm:ss`) and transformed into a `VivaDuration` object.

### Resource allocation

The validity of vivas depends on the availability of at least one interval where all necessary resources can be accessed 
for the duration of the viva. Each viva necessitates such an interval, making it crucial that intervals intersecting with 
those of other vivas can't share resources; after all, one individual cannot be present in two vivas simultaneously. By 
ensuring these conditions are met, we can confidently assert the validity of the set of vivas for a given agenda, 
guaranteeing the presence of at least one suitable interval for each viva for scheduling.

The purpose of resource allocation is to generate a valid distribution of resources for a predefined set of intervals 
during which the vivas will take place, adhering to the conditions stated above. Initially, we determine the number of 
vivas for a given agenda. Subsequently, we create an equal number of time intervals within a global interval. These 
intervals signify the predetermined time slots for which each viva will occur.

For instance, if we were tasked with scheduling 3 vivas, a potential arrangement of intervals might resemble the following 
(see image below). Each interval corresponds to the time slot designated for each viva:

![img.png](imgs/viva-time-intervals.png)

Once we have established the intervals for each viva (v1, v2, and v3), we need to allocate a set of resources ensuring 
that the resources allocated to v1 and v2 do not overlap due to their intersecting time intervals. Conversely, since the 
time interval for v3 does not intersect with those of the other vivas, we have the flexibility to allocate its resources 
without constraints.

The algorithm illustrated in the following image facilitates valid resource allocation within predefined viva intervals. It 
initiates by generating a resource list adhering to certain criteria, such as ensuring a minimum number of teachers and 
externals. Subsequently, it iterates through each interval, computing the list of eligible resources for that interval. 
These eligible resources encompass those not already assigned to intersecting intervals. If this list proves insufficient 
to form a viva jury, for instance, lacking at least two teachers, the algorithm dynamically generates new resources to 
supplement the available pool, maintaining validity. Finally, the resources are allocated to the viva, and the algorithm 
proceeds to the next interval.

![img.png](imgs/pbt-algorithm.png)

Allocating resources essentially involves assigning each resource a single availability slot, which corresponds to the time 
when the viva will take place. Following allocation, we generate additional availabilities, ensuring they do not intersect 
with each other. This process guarantees the validity of the resource allocation, as each resource possesses at least one 
availability slot that aligns with the viva's scheduling requirements.

## Properties

***Generated ResourceId must not exist in the list of existing ResourceIds***

This property verifies that when the `genResourceId` function is called, the generated `ResourceId` does not exist in a list of existing IDs. It starts by generating a list of existing ResourceIds by randomly selecting numbers within a specified range, removing duplicates, and converting them into `ResourceId` objects.

Then, it verifies that for all generated ResourceIds using `genResourceId`, none of them exist in the existing list. This ensures that the generated ResourceIds are unique within a provided list.

***ResourceName must be valid***

This property ensures that the generated `ResourceName` instances are valid, meaning their lengths fall within the specified range. It utilizes the `genResourceName` generator to produce random `ResourceName` instances. Then, it verifies that the length of each generated `ResourceName` falls within the acceptable range defined by `RESOURCE_NAME_LENGTH_MIN` and `RESOURCE_NAME_LENGTH_MAX`.

***AvailabilityAgendaPreference must be valid***

This property ensures the validity of generated `AvailabilityAgendaPreference` instances by verifying that their integer representations fall within the specified range. It utilizes the `getAvailabilityAgendaPreference` generator to produce random `AvailabilityAgendaPreference` instances. Then, it checks whether the integer representation of each generated preference (`aap.toString.toInt`) is within the acceptable range defined by `AVAILABILITY_AGENDA_PREFERENCE_MIN` and `AVAILABILITY_AGENDA_PREFERENCE_MAX`.

***Generated VivaTitle must not exist in the list of existing VivaTitles***

This property ensures that the generated `VivaTitle` instances are unique and do not exist in a list of existing titles. 

It begins by generating a list of existing `VivaTitle` instances. This list is created by randomly selecting strings of lowercase alphabetic characters within the specified length range (`VIVA_TITLE_LENGTH_MIN` to `VIVA_TITLE_LENGTH_MAX`). Duplicate strings are removed, and the list is converted into `VivaTitle` objects. Then, it verifies if the generation of existing VivaTitles is successful. If so, it checks that for all generated `VivaTitle` instances using the `genVivaTitle` function with the provided list, none of them exist in the list.

***Generated VivaStudent must not exist in the list of existing VivaStudents***

This property ensures that the generated `VivaStudent` instances are unique and do not exist in a list of existing students. 

It begins by generating a list of existing `VivaStudent` instances. This list is created by randomly selecting strings of lowercase alphabetic characters within the specified length range (`VIVA_STUDENT_LENGTH_MIN` to `VIVA_STUDENT_LENGTH_MAX`). Duplicate strings are removed, and the list is converted into `VivaStudent` objects. Then, it verifies if the generation of existing VivaStudents is successful. If so, it checks that for all generated `VivaStudent` instances using the `genVivaStudent` function with the provided list, none of them exist in the list.

***VivaDuration with ceiling must be less than or equal to VivaDuration***

This property ensures that a `VivaDuration` instance generated with a ceiling is less than or equal to the passed by parameter `VivaDuration`.

It begins by generating an instance of `VivaDuration` and a `VivaDuration` with ceiling passing the first one by parameter. Then, it checks whether the duration represented by `duration` is greater than or equal to the duration represented by `durationWithCeiling`. This comparison is done based on the total number of seconds in each duration.

## Observations

> [!WARNING]
> First algorithm does not satisfy all properties