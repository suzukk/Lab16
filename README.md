# F.CSA313 – Lab 16: Эцсийн нэгтгэсэн даалгавар

**Оюутны нэр:** С.Тэргэл  
**Оюутны код:** B232270011  
**Хичээл:** F.CSA313 – Программ хангамжийн чанарын баталгаа ба тест  
**Сэдэв:** Спецификацид суурилсан тест дизайн, алдаа илрүүлэх ба засах, mutation testing, Git workflow

## 1. Зорилго

Энэхүү лабораторийн ажлын зорилго нь нэг төсөл (`TicketPricing`) дээр курсын бүх гол урсгалыг бүрэн гүйцэтгэх явдал юм: спецификациас тест дизайн (EP + BVA) гаргах, JUnit тест бичиж нуугдсан алдааг илрүүлэх, засах, хамралтын хаалга давах, PIT-ээр mutation score хэмжих, мөн бүгдийг branch protection, Pull Request, ногоон CI-тай Git workflow дотор хийх.

## 2. Ашигласан технологи

| Технологи | Хувилбар / тайлбар |
|---|---|
| Operating System | Arch Linux |
| Git + GitHub Actions | CI: `mvn -B verify` |
| JUnit Jupiter | JUnit 5, `@ParameterizedTest` + `@CsvSource` |
| Maven Surefire | 3.2.5 |
| JaCoCo | 0.8.12 |
| PIT (pitest-maven) | 1.16.1, mutators: STRONGER |
| Checkstyle | CI-ийн нэг хаалга |

Ашигласан Java болон Maven хувилбар (`results/versions.txt`):

```text
openjdk version "17.0.21.0.3" 2026-10-24
OpenJDK Runtime Environment (build 17.0.21.0.3+1)
OpenJDK 64-Bit Server VM (build 17.0.21.0.3+1, mixed mode, sharing)
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /usr/share/java/maven
Java version: 17.0.21.0.3, vendor: Arch Linux, runtime: /usr/lib/jvm/java-17-openjdk
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "linux", version: "7.2.11-arch1-1", arch: "amd64", family: "unix"
```

## 3. Төслийн бүтэц

```text
Lab16/
├── pom.xml
├── checkstyle.xml
├── review-checklist.md
├── test-design.md
├── README.md
├── .gitignore
├── .github/workflows/ci.yml
├── src/
│   ├── main/java/mn/edu/must/sqat/
│   │   └── TicketPricing.java
│   └── test/java/mn/edu/must/sqat/
│       ├── TicketPricingTest.java
│       └── TicketPricingSpecTest.java
└── results/
    ├── versions.txt
    ├── mvn-verify-start.txt
    ├── jacoco-start.csv
    ├── pit-start.txt
    ├── direct-push-rejected.txt
    ├── mvn-test-red.txt
    ├── mvn-verify-fixed.txt
    ├── pit-before.txt
    └── pit-after.txt
```

## 4. Гүйцэтгэсэн ажлууд

### Эхлэлийн байдал

Starter-ийг задалж `mvn clean verify` болон PIT ажиллуулахад 8 тест ногоон, мөрийн хамралт 100% байсан ч PIT нь 31 mutation-аас 23-ыг (74%) алсан. Тэгэхээр код алдаатай хэвээр байсан бөгөөд 100% хамралт нь сайн тестийн баталгаа биш болох нь харагдсан (`results/mvn-verify-start.txt`, `results/jacoco-start.csv`, `results/pit-start.txt`).

### Хэсэг 1 – Тест дизайн (кодоос өмнө)

`TicketPricing.java`-ийн Javadoc спецификациас [test-design.md](test-design.md)-ийг бөглөсөн. Хүлээгдэх үр дүнг зөвхөн спецификациас тооцсон, кодын зан төлөвийг үнэн гэж аваагүй.

- `basePrice`-ийн 6 EP анги (E1-E6) ба `finalPrice`-ийн 7 нэмэлт анги (F1-F7)
- BVA зааг: -1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1 ба 9/10, weekend үнэн/худал
- 31 мөр бүхий тестийн төлөвлөгөө (T1-T31)

`test-design.md` нь тестүүдээс өмнө, PR #1-ийн эхний commit (`4430d82`) болж орсон.

### Хэсэг 2 – Репо ба хамгаалагдсан main

Репог SSH-ээр холбож starter-ийг push хийсэн, Actions ногоон болсон. Ruleset тохируулсан: Pull Request шаардах (approval 0), `build` status check шаардах, force push хориглох, устгал хориглох, bypass жагсаалт хоосон.

Анх ruleset-д target branch тохируулаагүй байсан тул эхний таван туршилтын push (`2c62c17`, `6c5fcaa`, `d65693d`, `d000790`, `dd80625`) main руу шууд орсон. Ruleset-ийг зассны дараа `test: direct push 7` оролдлого `GH013: Repository rule violations` алдаагаар татгалзагдсан. Энэ нь `results/direct-push-rejected.txt`-д хадгалагдсан. Эдгээр туршилтаар README-д нэмэгдсэн мөрүүдийг PR #1-д устгасан.

### Хэсэг 3 – PR #1: тестүүд алдааг илчилнэ

`feature/spec-tests` салаанд `TicketPricingSpecTest` (31 параметртэй тест) нэмсэн, starter-ийн 8 тестийг хэвээр хадгалсан. Тест нэмсний дараа 39 тестээс 10 нь унасан (`results/mvn-test-red.txt`) бөгөөд PR-ын CI улаан болсон. Дараа нь алдаа бүрийг тусдаа commit-оор, зөвхөн `src/main`-ийг өөрчлөн зассан:

| Commit | Засвар | Унасан тест |
|---|---|---|
| `a1b89c1` | fix(bug-1): basePrice 5/6 зааг | 10 → 8 |
| `86bf4ff` | fix(bug-2): basePrice 64/65 зааг | 8 → 6 |
| `a4bfd11` | fix(bug-3): амралтын өдрийн нэмэгдэл 20% | 6 → 0 |

Эцэст нь `mvn -B clean verify` бүх 39 тест ногоон, хамралтын хаалга давсан (`results/mvn-verify-fixed.txt`).

### Хэсэг 4 – PR #2: mutation score

`feature/mutation` салаанд PIT-ийг засварласан код дээр ажиллуулсан (`results/pit-before.txt`). 31 mutation бүгд үхсэн (100%), амьд мутант үлдээгүй тул нэмэлт тест шаардлагагүй болсон. Дахин ажиллуулахад үр дүн ижил байсан (`results/pit-after.txt`).

## 5. Олдсон алдаанууд

| № | Мөр | Спецификаци юу гэдэг | Код юу хийж байсан | Баригч тест (`results/mvn-test-red.txt`) | Төрөл |
|---|---|---|---|---|---|
| 1 | 36 | 0-5 нас үнэгүй, тэгэхээр 6 нас хүүхэд (5000) | `age <= 6` нөхцөлөөс 6 насанд 0 буцаадаг | `basePriceAtClassesAndBoundaries[4]`: `expected: <5000> but was: <0>`; мөн `finalPriceWeekendAndGroupRules[12]`: `expected: <4250> but was: <0>` | зааг (off-by-one) |
| 2 | 42 | 65-120 нас ахмад (4000), тэгэхээр 65 нас ахмад | `age > 65` нөхцөлөөс 65 нас том хүн (10000) хэвээр | `basePriceAtClassesAndBoundaries[10]`: `expected: <4000> but was: <10000>`; мөн `finalPriceWeekendAndGroupRules[13]`: `expected: <3400> but was: <8500>` | зааг (off-by-one) |
| 3 | 55 | амралтын өдөр суурь үнэ дээр 20% нэмнэ | `price / 20` нь 5% нэмдэг | `finalPriceWeekendAndGroupRules[5]`: `expected: <12000> but was: <10500>`; мөн `[6]` 6000 → 5250, `[7]` 4800 → 4200, `[9]` 10200 → 8925, `[10]` 5100 → 4462, `[11]` 4080 → 3570 | тогтмол |

Нийт 10 тест унасан ч алдаа нь 3 байсан: алдаа 1 нь 2 тест, алдаа 2 нь 2 тест, алдаа 3 нь 6 тест унагасан. Унасан тестийн тоо нь алдааны тоотой тэнцүү биш.

## 6. Тестийн үр дүн

| Үе шат | Тестийн тоо | Үр дүн |
|---|---:|---|
| Starter | 8 | PASS (алдаатай код) |
| PR #1: спец тест нэмсэн | 39 | 10 FAIL |
| bug-1 засварын дараа | 39 | 8 FAIL |
| bug-2 засварын дараа | 39 | 6 FAIL |
| bug-3 засварын дараа | 39 | PASS |

`TicketPricingSpecTest`-ийн 31 тест: `basePriceAtClassesAndBoundaries` (12), `basePriceRejectsInvalidAge` (2), `finalPriceRejectsInvalidGroupSize` (2), `finalPriceRejectsInvalidAge` (2), `finalPriceWeekendAndGroupRules` (13).

## 7. PIT (Mutation testing) үр дүн

| Ажиллуулалт | Файл | Mutation | Killed | Score |
|---|---|---:|---:|---:|
| Starter, 8 тест | `results/pit-start.txt` | 31 | 23 | 74% |
| PR #1 дараа (PR #2 эхлэл) | `results/pit-before.txt` | 31 | 31 | 100% |
| PR #2 | `results/pit-after.txt` | 31 | 31 | 100% |

Эцсийн ажиллуулалтад `RemoveConditionalMutator_ORDER_IF` 7/7, `MathMutator` 4/4 үхсэн. Зааг утгын тестүүд (5/6, 17/18, 64/65, 120/121, groupSize 9/10) харьцуулалтын оператор өөрчлөх мутантуудыг, тодорхой хүлээгдэх утгатай тестүүд (жишээ нь 10200, 4250) арифметик мутантуудыг үхүүлсэн. Амьд мутант үлдээгүй тул PR #2-д нэмэлт тест нэмээгүй.

## 8. Дүгнэлт

Энэ лабораторийн ажлаар нэг төсөл дээр тест дизайнаас mutation testing хүртэлх бүх урсгалыг Git workflow-той хослуулан гүйцэтгэсэн. Спецификациас EP ба BVA хүснэгтийг кодоос өмнө гаргаж commit хийснээр хүлээгдэх утгыг кодын зан төлөвөөс үл хамааран тооцсон. Зааг утгын тестүүд 5/6 болон 64/65 дахь хоёр off-by-one алдааг, хосолсон тооцооллын тестүүд амралтын өдрийн 5% гэсэн буруу тогтмолыг барьсан. Starter-ийн 8 тест бүх мөрийг гүйцэтгэж 100% мөрийн хамралт өгсөн ч алдаатай кодод ногоон хэвээр байсан тул ямар ч алдаа олоогүй. Мөрийн хамралт нь код гүйцэтгэгдсэнийг хэмждэг бол mutation score нь тест кодын өөрчлөлтийг илрүүлж чадахыг хэмждэг учир starter дээр 100% хамралттай ч 74% score гарсан. 10 тест унасан боловч шалтгаан нь 3 алдаа байсан тул унасан тестийн тоо нь алдааны тоотой тэнцүү биш. Алдаа бүрийг тусдаа commit-оор зассанаар унасан тестийн тоо 10-аас 8, 6, 0 болж буурсан нь засвар бүр зөв байрлалд хийгдсэнийг батлав. Засвар хийсний дараа PIT 31 мутантыг бүгдийг нь алсан тул зааг утгын тестүүд хангалттай сайн байсныг харуулсан. Анх ruleset-ийг буруу тохируулж шууд push нэвтэрсэн нь хамгаалалтыг зөвхөн тохируулахаас гадна туршиж баталгаажуулах хэрэгтэйг үзүүлсэн. Бодит ажил дээр шинэ функц бүрт эхлээд спецификациас зааг утгын тест бичиж, хамралтын хаалгыг CI-д тогтоон, үе үе mutation testing ажиллуулж тестийн чанарыг хэмжих нь зүйтэй.

## 9. AI ашигласан тухай

Claude-ийг лабораторийн ажлын явцад ажлын дарааллыг задлах, SSH болон ruleset-ийн алдааг оношлох, тест дизайны хүснэгтийн төсөл болон `TicketPricingSpecTest`-ийн эхний хувилбарыг гаргах, алдаатай мөрүүдийг тодруулахад туслах зорилгоор ашигласан. Бүх командыг өөрийн орчинд ажиллуулж, тест болон PIT-ийн үр дүнг өөрөө шалгаж, results/ дахь файлуудыг өөрийн ажиллуулалтаас үүсгэсэн.

## 10. Ажиллуулах

Бүх тест, Checkstyle болон хамралтын хаалгыг ажиллуулах:

```bash
mvn -B clean verify
```

PIT mutation testing:

```bash
mvn -B clean test-compile org.pitest:pitest-maven:mutationCoverage
```

Тайлан: `target/site/jacoco/index.html` (JaCoCo), `target/pit-reports/index.html` (PIT).
