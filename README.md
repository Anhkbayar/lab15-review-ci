# Лаб 15 — Git workflow, PR review, CI

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест

- **Оюутан:** Z.Ankhbayar — **код:** B232270029 — GitHub: [@Anhkbayar](https://github.com/Anhkbayar)
- **Хамтрагч / review хийсэн:**
  - Г.Хэнмэдэх [@khebe](https://github.com/khebe) — GitHub PR #1, #2-ийн review
  - Т. Амармэнд — [@Nonsense727](https://github.com/Nonsense727) — GitHub PR #3-ын review

### Орчин (`results/versions.txt`)

```text
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-48-generic", arch: "amd64", family: "unix"
```

CI (GitHub Actions) нь Temurin **Java 17** дээр ажилладаг (`.github/workflows/ci.yml`).

> **PR-ын дугаарын тайлбар.** Даалгаврын «PR #1» нь GitHub-ийн **PR #2**, «PR #2» нь
> **PR #3** байна. GitHub-ийн PR #1 нь Хэсэг 1-ийн нотолгоог (`results/`) нэмсэн
> `chore` PR юм.

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle**: кодын хэв маяг (`checkstyle.xml`). Зөрчил байвал шууд улаан
2. **Surefire**: нэгжийн тестүүд. Нэг ч тест унавал улаан
3. **JaCoCo**: шугамын хамралт **80%-иас доош** бол улаан

## Ажлын урсгал

Шууд `main`-д push хийхгүй! Feature branch -> PR -> review -> CI ногоон -> merge.

---

## Хэсэг 1: `main`-ийн хамгаалалт (ruleset)

Ruleset **«Main protection»**, enforcement: **Active**, зорилт: `~DEFAULT_BRANCH` (`main`), bypass: байхгүй.

| Дүрэм | Тохиргоо |
|---|---|
| Restrict deletions | `main`-ийг устгахыг хориглоно |
| Block force pushes | `non_fast_forward`: force push хийхийг хориглоно |
| Require a pull request before merging | 1 approve шаардлагатай; зөвшөөрөгдсөн merge арга: merge, squash, rebase |
| Require status checks to pass | `build` (GitHub Actions) шалгалт ногоон байх ёстой |
| Require branches to be up to date | `strict`: branch нь `main`-ийн сүүлийн хувилбартай нийцсэн байх ёстой |

`main` руу шууд push хийхэд татгалзсан нь (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

> GitHub PR #1 дээрх review-ийн асуултын хариу: `e47cc2a` («test: direct push to main») commit
> нь ruleset бүрэн идэвхжихээс (16:06) өмнө `main`-д орсон. Үүнийг `40fe5b5`-аар revert хийсний
> дараа шууд push-ийг дахин оролдож, дээрх татгалзсан хариуг авсан.

## Хэсэг 2–3: PR #1, review ба хариу

**PR:** <https://github.com/Anhkbayar/lab15-review-ci/pull/2>: `feat: multiply and divide with tests`
(review: @khebe → засвар `d183f90` → approve → merge).

| # | Олдвор | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|---|
| 1 | `multiply(50000, 50000)` үед `int` халиж, алдаа өгөлгүй `-1794967296` буцаана | Зөв байдал (хязгаарын утга) | **Зассан**: `Math.multiplyExact` ашиглан халих үед `ArithmeticException` шиддэг болгож, Javadoc-д `@throws` нэмсэн. `multiplyOverflowThrows` тест нэмсэн |
| 2 | `divide(Integer.MIN_VALUE, -1)` үед халж, `Integer.MIN_VALUE` буцаана | Зөв байдал (хязгаарын утга) | **Зассан**: энэ тохиолдолд `ArithmeticException` шиддэг болгосон. CI Java 17 дээр ажилладаг тул `Math.divideExact`-ийг ашиглах боломжгүй. Javadoc болон тест нэмсэн |
| 3 | BVA дутуу: `divide(0, 5)`, `MAX_VALUE`/`MIN_VALUE`-ийн тест алга | Тестүүд | **Зассан**: `divideZeroDividend`, `divideIntBoundaries`, `multiplyAtIntBoundary` тестүүдийг нэмсэн (нийт 17 тест) |
| 4 | `Calculator.java`-ийн 7-р мөрөнд «PR #1» гэсэн хуучирсан сэтгэгдэл байна | Уншигдах байдал | **Зассан**: классын одоогийн үйлдлийг тайлбарласан Javadoc-оор сольсон |
| 5 | PR-ын тайлбар хоосон байна | Процесс | **Зассан**: тайлбарыг «Юу / Яагаад / Хэрхэн тестэлсэн» гэсэн бүтэцтэйгээр бичсэн |

Аль ч олдворыг няцаагаагүй. Таваас дөрөв нь кодын, нэг нь процессын олдвор байсан бөгөөд бүгд үндэслэлтэй байв.

## Хэсэг 4: PR #2, улаан CI-ийг зориуд үзэх

**PR:** <https://github.com/Anhkbayar/lab15-review-ci/pull/3>: `feat: percentOf` (3 commit, Checks таб дээр commit бүрийн үр дүн харагдана).

| Commit | CI | Унасан хаалга | Локал лог |
|---|---|---|---|
| `b841897` feat: percent (deliberately bad) | [🔴 улаан](https://github.com/Anhkbayar/lab15-review-ci/actions/runs/50125166252) | 1: Checkstyle | `results/pr2-1-checkstyle.txt` |
| `c9a86c9` style: fix percentOf checkstyle violations | [🔴 улаан](https://github.com/Anhkbayar/lab15-review-ci/actions/runs/50125246596) | 3: JaCoCo | `results/pr2-2-coverage.txt` |
| `5184437` test: percentOf tests incl. b == 0 branch | [🟢 ногоон](https://github.com/Anhkbayar/lab15-review-ci/actions/runs/50125369847) | байхгүй | `results/pr2-3-green.txt` |

**1-р commit: Checkstyle (6 зөрчил)**

```text
[ERROR] Calculator.java:[49,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] Calculator.java:[50,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] Calculator.java:[51,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] Calculator.java:[51,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] Calculator.java:[51,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] Calculator.java:[51,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[ERROR] Failed to execute goal ...maven-checkstyle-plugin:3.3.1:check (checkstyle-check): You have 6 Checkstyle violations.
```

**2-р commit: JaCoCo (хэв маяг зассан, тест байхгүй)**

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.75, but expected minimum is 0.80
[ERROR] Failed to execute goal org.jacoco:jacoco-maven-plugin:0.8.12:check (coverage-check): Coverage checks have not been met.
```

Даалгаварт 0.70 гэж заасан ч манай кодонд хамралт **0.75** гарсан. Энэ нь 0.80-аас доош тул хаалга мөн адил унасан.

**3-р commit: ногоон** (`percentOfNormal`, `percentOfZeroDivisor` (b == 0 салаа), `percentOfNegative` тестүүд нэмсэн)

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

### Яагаад эхний логт JaCoCo гараагүй вэ? (Maven lifecycle)

Maven-ийн default lifecycle-ийн үе шатууд дараалан ажилладаг:
`validate → compile → test → package → verify`. `pom.xml`-д Checkstyle-ийн `check` goal-ийг
хамгийн эхний **`validate`** үе шатанд, JaCoCo-гийн `check` goal-ийг хамгийн сүүлийн **`verify`**
үе шатанд холбосон. Аль нэг үе шатанд goal унавал Maven тэр даруй `BUILD FAILURE` гэж зогсож,
дараагийн үе шатуудыг ажиллуулдаггүй. Иймд 1-р commit дээр Checkstyle `validate`-д унасан
тул `compile`, `test` (Surefire), `verify` (JaCoCo) үе шатуудад хүрээгүй. Хэв маяг засагдсаны
дараа л build `verify` хүртэл явж, хамралтын алдаа ил гарсан. Иймээс хаалганууд нэг нэгээрээ,
хамгийн хямд шалгалтаас эхлэн харагддаг.

### PR #2 дээрх review (@Nonsense727)

| # | Олдвор | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|---|
| 1 | `b == 0` үед `percentOf` чимээгүй 0 буцаадаг бол `divide` нь `IllegalArgumentException` шиддэг. Энэ зөрүү зориуд уу? | Зөв байдал | **Нээлттэй**: PR хариу өгөхөөс өмнө approve, merge хийгдсэн |
| 2 | `percentOf(0, x) == 0` хил хязгаарын тест алга | Тестүүд (BVA) | **Нээлттэй**: PR хариу өгөхөөс өмнө approve, merge хийгдсэн |

## Дүгнэлт

Review нь CI-ийн барьж чадахгүй алдааг олсон: `multiply(50000, 50000)` болон
`divide(Integer.MIN_VALUE, -1)`-ийн `int` халалт нь тестүүд ногоон, хамралт 80%-иас дээш байхад
ч оршсоор байсан. Учир нь CI зөвхөн бидний бичсэн тестийг шалгадаг бөгөөд «ямар тест дутуу
байна вэ» гэдгийг хүн л харж чадна. Мөн хоосон PR тайлбар, хуучирсан сэтгэгдэл, `percentOf`
ба `divide`-ийн 0-д хуваах үеийн зөрүүтэй зан төлөв зэрэг утга, процессын асуудлыг зөвхөн
хүн анзаарсан. Харин CI нь хүний нүдээр алгасахад амархан 6 хэв маягийн зөрчил болон 0.75-ын
хамралтыг секундын дотор, маргаангүйгээр барьж, PR-ыг merge хийхийг түгжсэн. Иймд review-ийн
үеэр хүн хэв маягт биш, логик ба дизайнд анхаарах боломжтой болсон. «Жижиг PR, түргэн эргэлт»
зарчим батлагдсан: PR бүр 1–3 файлтай жижиг байсан тул review хурдан хийгдэж, inline
сэтгэгдэл бүрт тодорхой commit-оор хариулах боломжтой байв. Нөгөө талаас PR #3-т хоёр асуулт
хариулагдаагүй байхад approve хийгдсэн нь ногоон CI болон approve нь review-ийн асуултуудыг
хаасныг баталгаажуулдаггүй гэдгийг харуулсан. Энэ процессыг (ruleset + CI хаалга + checklist-тэй
review) курсын төслүүддээ хэрэглэнэ, ялангуяа багаар ажиллахад `main`-ийг эвдэхээс хамгаална.
