# Лаборатори №12: Загварт суурилсан тест ба мини model checker

- Овог нэр: Мөнх-Оргил
- Оюутны код: B242270130
- Хичээл: F.CSA313

## Орчин

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-38-generic", arch: "amd64", family: "unix"
```

## A. FSM диаграм (Mermaid)

Спецификацийг `GumballMachine.java`-ийн толгой тайлбараас уншиж зурсан. Guard дахь `gumballs` нь `turnCrank` дуудагдахаас ӨМНӨХ утга.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n>0) / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n>0) / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n>0) / gumballs += n (true)
```

Шилжилт: IDLE 4, READY 5, SOLD_OUT 4 = 13 (+ эхлэлийн 2). `refill(n <= 0)` нь дурын төлөвт өөрчлөлтгүй (false) тул хүснэгтэд нэг нэмэлт мөрөөр бичсэн.

## B. Шилжилтийн 100% хамралттай тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|----------|-------|-------|------------|-------------|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positiveGumballs_startsIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zeroGumballs_startsSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `t01_idle_insertCoin_goesReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n>0) | — | IDLE | `t04_idle_refill_addsGumballs` |
| 5 | READY | insertCoin | — | READY | `t05_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `t06_ready_ejectCoin_goesIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `t07_ready_turnCrank_moreGumballs_goesIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t08_ready_turnCrank_lastGumball_goesSoldOut` |
| 9 | READY | refill(n>0) | — | READY | `t09_ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `t10_soldOut_insertCoin_ignored` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n>0) | — | IDLE | `t13_soldOut_refill_goesIdle` |
| + | дурын | refill(n<=0) | n <= 0 | өөрчлөлтгүй | `t14_anyState_refillNonPositive_rejected` |

Шилжилт бүрд тусдаа тест (13 + эхлэлийн 2 + refill(n<=0) 1 = 16 тест). Тест бүр төлөв, буцаах утга, үлдэгдэл ба `dispensed`-ийг шалгана.

`mvn clean test` (results/mvn-test-B.txt): **Tests run: 16, Failures: 0, Errors: 0** — бүгд ногоон.

**Юу баталсан бэ:** 13 шилжилт бүр спецификацийн дагуу зөв төлөвт орж, зөв утга буцааж, бохийн үлдэгдлийг зөв өөрчилж байгааг тус тусад нь, өөрөөр хэлбэл шилжилтийн 100% хамралтыг баталсан.
**Юу батлаж чадаагүй бэ:** Тест бүр богино бэлтгэл + НЭГ event шалгадаг тул event-үүдийн ДАРААЛЛААС үүсэх төлөвийг (жишээ нь бохь дууссаны дараах `hasCoin`, refill-ийн дараах байдал) шалгаагүй; мөн инвариант I1–I3-ыг шууд шалгаагүй. Тиймээс бүгд ногоон байсан ч алдаагүй гэсэн үг биш.

## C. Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — гүнийг 0, 1, 2, … гэж өсгөн (iterative deepening) 4 event (`insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)`) × гүн 0–5 × эхний бохь {0, 1, 3}-ын БҮХ дарааллыг гүйцэтгэж, дараалал бүрийн төгсгөлд I1, I2, I3-ыг шалгана. Зөрчил олдсон ч хайлтыг зогсоохгүй.

`mvn test -Dtest=ExplorerTest` (results/checker-bug.txt):

| Гүн | Шалгасан | Зөрчилтэй |
|-----|----------|-----------|
| 0 | 3 | 0 |
| 1 | 12 | 0 |
| 2 | 48 | 1 |
| 3 | 192 | 7 |
| 4 | 768 | 35 |
| 5 | 3072 | 153 |
| **Нийт** | **4095** (хоосон дарааллыг тоолохгүй бол 4092) | **196** |

**Хамгийн богино сөрөг жишээ (гүн 2):** эхний бохь = 1, дараалал = `[insertCoin, turnCrank]` → төлөв `SOLD_OUT`, `gumballs = 0`, `hasCoin = true`. Зөрчигдсөн инвариант: **I3** (`hasCoin == true <=> state == READY`).

**Хэсэг B яагаад үүнийг алдсан бэ:** `t08_ready_turnCrank_lastGumball_goesSoldOut` яг энэ дарааллыг (1 бохьтой машин дээр зоос хийж, бариул эргүүлэх) гүйцэтгэдэг ч зөвхөн төлөв, буцаах утга, `gumballs`, `dispensed`-ийг шалгасан, `hasCoin`-ийг assert хийгээгүй. Төлөв нь зөв `SOLD_OUT` байсан тул тест ногоон болсон; алдаа нь «мартагдсан» талбарт (`hasCoin`) байсан. Checker харин дараалал бүрийн дараа I3-ыг шууд шалгадаг тул олсон.

## D. Алдааг засах ба дахин баталгаажуулах

**Алдаа:** `turnCrank()` сүүлчийн бохийг гаргаж `SOLD_OUT` болоход `hasCoin`-ийг `false` болгож мартсан (`gumballs > 0` салбарт л цэвэрлэж байсан). Үр дүн нь `SOLD_OUT` төлөвт `hasCoin == true` болж I3 зөрчигддөг.

**Засвар (`src/main`, зөвхөн D2 commit-д):**

```diff
         if (gumballs > 0) {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

**Регресс тест:** `regression_insertCoin_turnCrank_lastGumball_coinIsCleared` — сөрөг жишээний дарааллыг шууд тест болгосон. Засахын өмнө УЛААН (`results/mvn-test-regression-red.txt`: Tests run: 17, Failures: 1), засварын дараа ногоон.

| Гаралт | Үр дүн |
|--------|--------|
| `results/mvn-test-regression-red.txt` (засахын өмнө) | Tests run: 17, Failures: 1 |
| `results/checker-clean.txt` (засварын дараа) | шалгасан 4095 (хоосон дарааллыг тоолохгүй 4092), зөрчил 0 |
| `results/mvn-test-final.txt` | Tests run: 18, Failures: 0, Errors: 0 — BUILD SUCCESS |

**«Гүн 5-д зөрчилгүй» нь «алдаагүй» гэсэн баталгаа мөн үү?** Үгүй. Bounded checker нь зөвхөн сонгосон event-үүд (`refill(2)` ганцхан утгатай), эхний бохь {0, 1, 3} ба гүн ≤ 5 хязгаарт ЦООНОГ БАЙХГҮЙГ батлана; 6+ алхамтай дараалал, өөр `refill(n)` утга, өөр эхний бохь, мөн I1–I3-аас гадуурх шинж чанар (жишээ нь `dispensed` зөв эсэх) шалгагдаагүй. Иймд энэ нь тестээс хүчтэй нотолгоо боловч бүрэн баталгаа биш.

## Дүгнэлт

Загвараас тест гаргах (Хэсэг B) нь шилжилт бүрийг тус тусад нь хамруулж, «машин спецификацийн дагуу нэг алхам хийдэг үү?» гэсэн асуултад хариулсан: 16 тест ногоон болж, шилжилтийн 100% хамралтад хүрсэн. Гэвч эдгээр тест нь дарааллыг болон инвариантыг шалгадаггүй тул нууц алдааг алдсан. Инвариант шалгах checker (Хэсэг C) нь 4095 гүйцэтгэл бүрийн дараа I1–I3-ыг шалгаж, 196 зөрчилтэй дарааллыг олсон бөгөөд хамгийн богино нь `[insertCoin, turnCrank]` (эхний бохь 1) байв. Өөрөөр хэлбэл тест нь «тодорхой жишээнд зөв» гэдгийг, харин model checking нь «хязгаарласан орон зайн БҮХ дараалалд инвариант хадгалагдана» гэдгийг өгдөг. Иймээс хоёр арга бие биенээ нөхөх ёстой: загвараас гарсан тест нь шилжилт бүрийн зөв байдлыг, checker нь дарааллын нөлөөг барина. Мөн алдаа олдсон даруйд түүнийг регресс тест болгон хадгалснаар ижил алдаа дахин орохоос сэргийлнэ. TLA+ зэрэг багаж нь энэ лабын Хэсэг C-г «том» болгодог: бидний гараар бичсэн 30 мөр Java хайлт гүн 5, 3 эхлэл, 1 `refill` утгаар хязгаарлагдсан бол TLA+/TLC нь мужийг (жишээ нь `n`-ийн бүх утга) тодорхойлж, төлөвийн орон зайг үр дүнтэйгээр хайж, нийт хугацааны шинж чанар (liveness) ч шалгаж чадна, мөн сөрөг жишээг автоматаар гаргана.
