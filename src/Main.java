public class Main {
    public static void main(String[] args) {
        Microbe bad = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + bad);
        System.out.println();

        PetriDish dish = new PetriDish("Dish A", 12);
        dish.add(new Microbe("Nurgul", "E.coli", 70, 1.0));
        dish.add(new Microbe("Rex", "E.coli", 85, 1.5));
        dish.add(new Microbe("Mosha", "Yeast", 60, 2.0));
        dish.add(new Microbe("Platina", "Yeast", 40, 3.5));
        dish.add(new Microbe("Kesha", "E.coli", 30, 0.5));

        dish.printReport();
        System.out.println();

        for (int t = 1; t <= 12; t++) {
            if (t <= 3) {
                dish.feedAll(15);
                System.out.println("Feeding everyone with 15");
            }

            int born = dish.tick();
            System.out.println("Daughters added: " + born);
            dish.printReport();

            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("Removed dead: " + removed);
            }
            System.out.println();
        }

        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
