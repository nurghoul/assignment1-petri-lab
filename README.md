# Petri Lab: Grow Your First Colony

## 1. What the program does

This program is a small simulation of microbes in a Petri dish. Every microbe has energy and size, it can eat, it loses energy every tick, it can divide when energy is 80 or more, and it dies when energy goes to 0. The dish keeps microbes in an array and moves time one tick at a time. In Main I put 5 microbes of two species (E.coli and Yeast), feed them for the first 3 ticks and then stop, so you can see how they divide first and later die. Bad values (like energy 500 or size -3) are not allowed, the classes change them to default values or just return false.

## 2. How to compile and run

You need Java 17 or newer. Open the terminal in the project folder and write:

```
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
```

The first command compiles everything into `out/`. The second one runs the simulation and the third one runs the tests.

## 3. Screenshots

Main output:

![Main output](docs/screenshots/main-output.png)

All tests passed:

![Tests](docs/screenshots/tests-passed.png)

Class diagram:

![Class diagram](docs/classes.png)

## 4. Questions

**Why there is no setter for species, energy and generation?**

Species is `final`, a microbe can not change its species, E.coli is always E.coli. Energy should change only because of what happens with the microbe: it goes up with `eat()`, down with `live()` and it is cut in half in `divide()`. If there was `setEnergy()`, anybody could just put 100 and the microbe will divide forever, and all the rules of the simulation will not work. Generation is the same, it is 1 for a new microbe and only `divide()` makes it bigger, so nobody from outside should change it.

**Why does tick() save `before`?**

Because `count` changes during the tick. When a daughter is added, `count` becomes bigger. If the loop uses `count`, it will also go to the new daughters in the same tick. Yes, a new daughter has energy 50 or less and can not divide anyway, but it still should not call `live()` in the tick when it was born, because then it loses energy one more time. Also the code should follow the rule "new microbes start from the next tick" and not depend on luck with numbers. With `before` the loop only goes over the microbes that were in the dish when the tick started.

**One bug I met**

In `eat()` first I wrote `energy + food > 100`. It worked for normal numbers, but when I tested `eat(Integer.MAX_VALUE)` the sum went over the int limit and became negative, so the check was false and energy became a strange negative number. I fixed it by comparing `food >= 100 - energy`, this way there is no big sum and no overflow. Now there is a test for this ("huge food does not overflow").

## 5. AI use

I used Claude (AI chat) to help me write and debug the code in all four classes. For example, my microbes could not eat properly: `eat()` gave a wrong energy for very big food, and Claude helped me find the overflow and fix it. I also used it to check the English in this README. I did not use AI code completion in the IDE. I keep my prompts.
