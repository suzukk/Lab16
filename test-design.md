# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Спецификаци — TicketPricing.java-гийн Javadoc. Хүлээгдэх үр дүнг зөвхөн спецификациас тооцсон.

## 1. Equivalence partitioning — ангиуд

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг | 1 <= groupSize <= 9 | бүлгийн хөнгөлөлтгүй |
| F3 | Том бүлэг | groupSize >= 10 | нэмэгдлийн ДАРААХ үнээс 15% хөнгөлөлт (x85/100) |
| F4 | Ажлын өдөр | weekend = false | нэмэгдэлгүй |
| F5 | Амралтын өдөр | weekend = true | суурь үнэ +20% (x120/100) |
| F6 | Хүчингүй нас | age < 0 эсвэл age > 120 | IllegalArgumentException (basePrice-аас дамжина) |
| F7 | Хосолсон | weekend = true ба groupSize >= 10 | эхлээд +20%, дараа нь -15% |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | Хүчингүй/багачуудын зааг |
| 5 / 6 | 5, 6 | Багачууд/хүүхдийн зааг |
| 17 / 18 | 17, 18 | Хүүхэд/том хүний зааг |
| 64 / 65 | 64, 65 | Том хүн/ахмадын зааг |
| 120 / 121 | 120, 121 | Ахмад/хүчингүй дээдийн зааг |
| groupSize 0 / 1 | 0, 1 | Хүчингүй/хүчинтэй бүлгийн зааг |
| groupSize 9 / 10 | 9, 10 | Хөнгөлөлтгүй/хөнгөлөлттэй зааг |
| weekend | false, true | Нэмэгдэл идэвхжих эсэх |

## 3. Тестийн төлөвлөгөө

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг |
| T2 | basePrice(0) | 0 | E2, зааг |
| T3 | basePrice(3) | 0 | E2 |
| T4 | basePrice(5) | 0 | E2, зааг |
| T5 | basePrice(6) | 5000 | E3, зааг |
| T6 | basePrice(12) | 5000 | E3 |
| T7 | basePrice(17) | 5000 | E3, зааг |
| T8 | basePrice(18) | 10000 | E4, зааг |
| T9 | basePrice(40) | 10000 | E4 |
| T10 | basePrice(64) | 10000 | E4, зааг |
| T11 | basePrice(65) | 4000 | E5, зааг |
| T12 | basePrice(90) | 4000 | E5 |
| T13 | basePrice(120) | 4000 | E5, зааг |
| T14 | basePrice(121) | IllegalArgumentException | E6, зааг |
| T15 | finalPrice(30, false, 0) | IllegalArgumentException | F1, зааг |
| T16 | finalPrice(30, false, -1) | IllegalArgumentException | F1 |
| T17 | finalPrice(30, false, 1) | 10000 | F2, зааг |
| T18 | finalPrice(30, false, 9) | 10000 | F2, зааг |
| T19 | finalPrice(30, false, 10) | 8500 | F3, зааг |
| T20 | finalPrice(30, false, 25) | 8500 | F3 |
| T21 | finalPrice(30, true, 1) | 12000 | F5 |
| T22 | finalPrice(10, true, 1) | 6000 | F5 |
| T23 | finalPrice(70, true, 1) | 4800 | F5 |
| T24 | finalPrice(5, true, 1) | 0 | F5 (0-ийн +20% = 0) |
| T25 | finalPrice(30, true, 10) | 10200 | F7 |
| T26 | finalPrice(10, true, 10) | 5100 | F7 |
| T27 | finalPrice(70, true, 10) | 4080 | F7 |
| T28 | finalPrice(6, false, 10) | 4250 | F3 x E3 |
| T29 | finalPrice(65, false, 10) | 3400 | F3 x E5 |
| T30 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 |
| T31 | finalPrice(121, false, 1) | IllegalArgumentException | F6 |

Хүлээгдэх үр дүн бүрийг СПЕЦИФИКАЦИАС тооцсон (бүхэл тоогоор): +20% = x120/100, -15% = x85/100.
