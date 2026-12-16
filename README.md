# Advent Of Code 2026

![Kotlin](https://img.shields.io/badge/Kotlin-grey?logo=Kotlin)
![Kotlin Toolchain](https://img.shields.io/badge/Kotlin%20Toolchain-grey?logo=data:image/svg+xml;base64,PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiPz4KPHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgdmlld0JveD0iMCAwIDQwIDQwIiBmaWxsPSJub25lIj4KICA8cGF0aCBkPSJNMzYgMzZINEwyNi4yMTE3IDRIMzUuOTc3OEwzNiAzNlpNMjYuMDY2NiAxOS42MDgzTDIxLjQ0MzkgMjYuMjY4MUgyNi4wNjY2VjE5LjYwODNaIiBmaWxsPSJ1cmwoI3BhaW50MF9saW5lYXJfMzc3Ml8xNTQpIj48L3BhdGg+CiAgPGRlZnM+CiAgICA8bGluZWFyR3JhZGllbnQgaWQ9InBhaW50MF9saW5lYXJfMzc3Ml8xNTQiIHgxPSIxMS44NzAzIiB5MT0iMTEuODc3OCIgeDI9IjM2LjI5MDMiIHkyPSIzNi4yODcxIiBncmFkaWVudFVuaXRzPSJ1c2VyU3BhY2VPblVzZSI+CiAgICAgIDxzdG9wIG9mZnNldD0iMC4yMTIxNyIgc3RvcC1jb2xvcj0iIzNCRUE2MiI+PC9zdG9wPgogICAgICA8c3RvcCBvZmZzZXQ9IjAuNzUyNTQiIHN0b3AtY29sb3I9IiMwODdDRkEiPjwvc3RvcD4KICAgIDwvbGluZWFyR3JhZGllbnQ+CiAgPC9kZWZzPgo8L3N2Zz4K)
![Days completed](https://img.shields.io/badge/Days%20Completed-12-green)
![Stars obtained](https://img.shields.io/badge/Stars%20Obtained-24-yellow)

These are my solutions to the [Advent of Code][aoc] puzzles of 2026.

This year, I am writing all solutions in **Kotlin** (again) while experimenting with JetBrains' new, lightweight project
configuration tool, **[Kotlin Toolchain][kotlin-toolchain]**.

## Daily Solution Index

| Day |             Title              | Part 1 | Part 2 |                                                 Code                                                 |
|:---:|:------------------------------:|:------:|:------:|:----------------------------------------------------------------------------------------------------:|
| 01  |      [Dusty Shed][day01]       |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day01.kt) |
| 02  | [Fulminating Farmland][day02]  |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day02.kt) |
| 03  |     [Foggy Forest][day03]      |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day03.kt) |
| 04  |     [Perilous Pier][day04]     |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day04.kt) |
| 05  |   [Rhythmic Factory][day05]    |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day05.kt) |
| 06  |   [Obscured Airfield][day06]   |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day06.kt) |
| 07  |      [Lava Flows][day07]       |   ⭐   | ⭐(z3) | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day07.kt) |
| 08  |       [Word Pass][day08]       |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day08.kt) |
| 09  |    [Peaceful Parlor][day09]    |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day09.kt) |
| 10  |      [Icy Expanse][day10]      |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day10.kt) |
| 11  |  [Sprawling Warehouse][day11]  |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day11.kt) |
| 12  | [Unfathomable Workshop][day12] |   ⭐   |   ⭐   | [![Code](https://img.shields.io/badge/Code-grey?style=for-the-badge&logo=Kotlin)](src/days/Day12.kt) |

## Running Solutions

This repository uses **Kotlin Toolchain** for building and running. You can open the project directly inside **IntelliJ IDEA** (with the Kotlin Toolchain plugin enabled) or run the solutions from the terminal with the included wrapper (`./kotlin`, or `kotlin.bat` on Windows):

```bash
./kotlin run                    # run the latest day
./kotlin run 3                  # run day 3 (also: 03, day3, day03)
./kotlin run 3 part2            # run only part 2 of day 3
./kotlin run 3 notest           # skip the test input
./kotlin run 4 5 6              # run days 4, 5 and 6 and print a summary table
./kotlin run all                # run all days and print a summary table
./kotlin run benchmark          # benchmark the latest day (all benchmark: all days)
./kotlin run help               # show all options
```

Each part first runs on the test input and is checked against the expected test solution. The puzzle input is only run when the test passes (or is skipped with `notest`).

## Input Files

The inputs are read from the `input` directory, the day number always has two digits:

| File                      | Content                                                      |
|---------------------------|--------------------------------------------------------------|
| `Day04PuzzleInput.txt`    | Your personal puzzle input (not committed, see below)        |
| `Day04TestInput.txt`      | The example from the puzzle description, used for both parts |
| `Day04TestInputPart1.txt` | Optional, used instead for part 1 when it exists             |
| `Day04TestInputPart2.txt` | Optional, used instead for part 2 when it exists             |

A day can also override `testInput`, `testInputPart1`, `testInputPart2` or `puzzleInput` itself,
e.g. to write a short example directly in the code.

The puzzle inputs are excluded with `.gitignore`, as the creator of Advent of Code
[asks not to share them][aoc-inputs].

### Multiple Examples

When the puzzle description gives several examples, each with its own answer, put them all in the
test input file with a `--- example ---` line between them:

```
#..#
.##.
--- example ---
....
#..#
....
--- example ---
####
```

Then use `TestCases` for the expected test solution:

```kotlin
override val expectedTestSolutionPart1 = TestCases(4, 2, 4)
```

The solver is called once per example and returns a single answer, so the same solver also works
for the puzzle input. The test passes when all answers match, in order. A day can override
`testCaseSeparator` to use a different separator line.

## Use of AI

The template around the solutions (the `AdventDay` runner, command line handling and result output in
`src/adventofcode`) was built with the help of AI, but not vibe coded. The puzzle solutions in `src/days`
are written by me.

[kotlin-toolchain]: https://kotlin-toolchain.org/latest/

[aoc]: https://adventofcode.com

[aoc-inputs]: https://adventofcode.com/about#faq_copying

[day01]: https://adventofcode.com/2026/day/1

[day02]: https://adventofcode.com/2026/day/2

[day03]: https://adventofcode.com/2026/day/3

[day04]: https://adventofcode.com/2026/day/4

[day05]: https://adventofcode.com/2026/day/5

[day06]: https://adventofcode.com/2026/day/6

[day07]: https://adventofcode.com/2026/day/7

[day08]: https://adventofcode.com/2026/day/8

[day09]: https://adventofcode.com/2026/day/9

[day10]: https://adventofcode.com/2026/day/10

[day11]: https://adventofcode.com/2026/day/11

[day12]: https://adventofcode.com/2026/day/12
