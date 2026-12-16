public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else           { failed++; System.out.println("FAIL  " + name); }
    }

    public static void main(String[] args) {
        normalCases();
        boundaryCases();
        invalidCases();

        System.out.println();
        System.out.println("passed: " + passed + ", failed: " + failed);
    }

    private static void normalCases() {
        Microbe m = new Microbe("Bob", "E.coli", 60, 2.0);
        check("constructor keeps valid values",
                m.getName().equals("Bob") && m.getSpecies().equals("E.coli")
                        && m.getEnergy() == 60 && m.getSize() == 2.0
                        && m.getGeneration() == 1 && m.isAlive());

        Microbe shortOne = new Microbe("Ann", "Yeast");
        check("short constructor gives energy 50 and size 1.0",
                shortOne.getEnergy() == 50 && shortOne.getSize() == 1.0);

        check("metabolism for size 1.0, 1.5, 2.0",
                new Microbe("a", "b", 50, 1.0).metabolism() == 3
                        && new Microbe("a", "b", 50, 1.5).metabolism() == 5
                        && new Microbe("a", "b", 50, 2.0).metabolism() == 6);

        Microbe eater = new Microbe("Eater", "E.coli", 40, 1.0);
        check("eat adds food to energy", eater.eat(20) && eater.getEnergy() == 60);

        Microbe bob = new Microbe("Bob", "E.coli", 90, 1.0);
        Microbe child = bob.divide();
        check("divide with 90 gives 45 and 45",
                bob.getEnergy() == 45 && child != null && child.getEnergy() == 45);
        check("daughter name, generation, species and size",
                child.getName().equals("Bob-g2") && child.getGeneration() == 2
                        && child.getSpecies().equals("E.coli") && child.getSize() == 1.0);

        PetriDish dish = new PetriDish("Test", 5);
        dish.add(new Microbe("A", "E.coli", 30, 1.0));
        dish.add(new Microbe("B", "E.coli", 70, 1.0));
        dish.add(new Microbe("C", "E.coli", 50, 1.0));
        check("strongest returns the microbe with most energy", dish.strongest().getName().equals("B"));
        check("averageEnergy of alive microbes", dish.averageEnergy() == 50.0);

        PetriDish growDish = new PetriDish("Grow", 5);
        growDish.add(new Microbe("Big", "E.coli", 90, 1.0));
        int born = growDish.tick();
        check("tick adds a daughter",
                born == 1 && growDish.getCount() == 2 && growDish.getTickNumber() == 1
                        && growDish.get(0).getEnergy() == 43 && growDish.get(1).getEnergy() == 43);
    }

    private static void boundaryCases() {
        Microbe zero = new Microbe("Zero", "E.coli", 0, 1.0);
        check("energy 0 in constructor is valid and still alive", zero.getEnergy() == 0 && zero.isAlive());
        zero.live();
        check("energy 0 dies after first live()", zero.getEnergy() == 0 && !zero.isAlive());

        Microbe edges = new Microbe("Edge", "E.coli", 100, 10.0);
        check("energy 100 and size 10.0 are kept", edges.getEnergy() == 100 && edges.getSize() == 10.0);
        check("setSize accepts 0.5", edges.setSize(0.5) && edges.getSize() == 0.5);

        Microbe full = new Microbe("Full", "E.coli", 95, 1.0);
        full.eat(30);
        check("energy is capped at 100", full.getEnergy() == 100);

        Microbe huge = new Microbe("Huge", "E.coli", 50, 1.0);
        huge.eat(Integer.MAX_VALUE);
        check("huge food does not overflow", huge.getEnergy() == 100);

        check("canDivide at 80 is true, at 79 is false",
                new Microbe("a", "b", 80, 1.0).canDivide() && !new Microbe("a", "b", 79, 1.0).canDivide());

        Microbe odd = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddChild = odd.divide();
        check("divide with 81 gives 40 and 40", odd.getEnergy() == 40 && oddChild.getEnergy() == 40);

        PetriDish one = new PetriDish("One", 1);
        check("capacity 1 is valid", one.getCapacity() == 1);
        one.add(new Microbe("a", "b"));
        check("add to full dish returns false", !one.add(new Microbe("c", "d")) && one.getCount() == 1);

        PetriDish fullDish = new PetriDish("Full", 1);
        fullDish.add(new Microbe("Parent", "E.coli", 90, 1.0));
        int born = fullDish.tick();
        check("daughter is lost in a full dish but parent still gives energy",
                born == 0 && fullDish.getCount() == 1 && fullDish.get(0).getEnergy() == 43);

        PetriDish range = new PetriDish("Range", 3);
        range.add(new Microbe("a", "b"));
        check("get with index -1 and index == count returns null", range.get(-1) == null && range.get(1) == null);

        PetriDish tie = new PetriDish("Tie", 3);
        tie.add(new Microbe("First", "E.coli", 60, 1.0));
        tie.add(new Microbe("Second", "E.coli", 60, 1.0));
        check("strongest takes the first one on a tie", tie.strongest().getName().equals("First"));
    }

    private static void invalidCases() {
        Microbe bad = new Microbe("", "E.coli", 500, -3);
        check("invalid constructor values are replaced",
                bad.getName().equals("microbe") && bad.getEnergy() == 50 && bad.getSize() == 1.0);

        Microbe nulls = new Microbe(null, "   ", -1, Double.NaN);
        check("null name, blank species, negative energy, NaN size",
                nulls.getName().equals("microbe") && nulls.getSpecies().equals("unknown")
                        && nulls.getEnergy() == 50 && nulls.getSize() == 1.0);

        Microbe m = new Microbe("Keep", "E.coli", 50, 2.0);
        check("setName with blank is rejected", !m.setName("   ") && m.getName().equals("Keep"));
        check("setName with null is rejected", !m.setName(null) && m.getName().equals("Keep"));
        check("setSize with 10.1 and NaN is rejected",
                !m.setSize(10.1) && !m.setSize(Double.NaN) && m.getSize() == 2.0);
        check("eat with 0 or negative food is rejected", !m.eat(0) && !m.eat(-5) && m.getEnergy() == 50);

        Microbe dead = new Microbe("Dead", "E.coli", 1, 1.0);
        dead.live();
        check("dead microbe cannot eat or divide",
                !dead.isAlive() && !dead.eat(50) && dead.getEnergy() == 0 && dead.divide() == null);

        PetriDish badDish = new PetriDish("  ", 0);
        check("blank label and capacity 0 become dish and 10",
                badDish.getLabel().equals("dish") && badDish.getCapacity() == 10);
        check("capacity 101 becomes 10", new PetriDish(null, 101).getCapacity() == 10);
        check("add null returns false", !badDish.add(null) && badDish.getCount() == 0);

        PetriDish empty = new PetriDish("Empty", 3);
        check("empty dish: strongest null, average 0.0", empty.strongest() == null && empty.averageEnergy() == 0.0);

        PetriDish mixed = new PetriDish("Mixed", 5);
        mixed.add(new Microbe("A", "E.coli", 50, 1.0));
        mixed.add(new Microbe("B", "E.coli", 1, 1.0));
        mixed.add(new Microbe("C", "E.coli", 50, 1.0));
        mixed.add(new Microbe("D", "E.coli", 2, 1.0));
        mixed.add(new Microbe("E", "E.coli", 50, 1.0));
        mixed.tick();
        check("dead microbes do not count in average", mixed.countAlive() == 3 && mixed.averageEnergy() == 47.0);
        int removed = mixed.removeDead();
        check("removeDead keeps order and leaves no gaps",
                removed == 2 && mixed.getCount() == 3
                        && mixed.get(0).getName().equals("A")
                        && mixed.get(1).getName().equals("C")
                        && mixed.get(2).getName().equals("E")
                        && mixed.get(3) == null);
    }
}
