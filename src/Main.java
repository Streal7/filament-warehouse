import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    static Warehouse warehouse = new Warehouse();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
            Path path = Path.of("spools.txt");
            System.out.println(path.toAbsolutePath());
            if (!loadSpools(path)){
                return;
            }
        while (true) {
            printMenu();
            int cmd = readIntInRange(scanner, "Выберите пункт", 0, 16);
            if (cmd == 1) {
                handleShowStock(warehouse);
            } else if (cmd == 2) {
                handleSpend(scanner, warehouse);
            } else if (cmd == 3) {
                handleCostOf(scanner, warehouse);
            } else if (cmd == 4) {
                handleRefill(scanner, warehouse);
            } else if (cmd == 5) {
                System.out.printf("Общая стоимость склада: %.2f р.%n", warehouse.totalValue());
            } else if (cmd == 6) {
                handleGramsByMaterial(scanner, warehouse);
            } else if (cmd == 7) {
                handleGramsUsed(warehouse);
            } else if (cmd == 8) {
                handleAddSpool(scanner, warehouse);
            } else if (cmd == 9) {
                handleRemoveSpool(scanner, warehouse);
            } else if (cmd == 10) {
                handleRemoveEmpty(scanner, warehouse);
            } else if (cmd == 11) {
                handleLowSpools(warehouse);
            } else if (cmd == 12) {
                handleMaterialReport(warehouse);
            } else if (cmd == 13) {
                handleMaterialBelow(scanner, warehouse);
            } else if (cmd == 14) {
                handleMaterialUsedReport(warehouse);
            } else if (cmd == 15) {
                handleWriteOffsByMaterial(warehouse);
            } else if (cmd == 16) {
                handleLoss(warehouse);
            } else if (cmd == 0) {
                System.out.println("Выход из программы");
                break;
            }

        }
        try{
            WarehouseFileStorage.saveToFile(path, warehouse.getSpools());
        }catch (IOException e){
            System.out.println("Ошибка сохранения");
        }
    }

    enum Case {NOMINATIVE, ACCUSATIVE}

    static String spoolWord(int count, Case grammaticalCase) {

        if ((count % 100 >= 11) && (count % 100 <= 14)) {
            return "катушек";
        }
        if (count % 10 == 1) {
            return (grammaticalCase == Case.NOMINATIVE) ? "катушка" : "катушку";
        }
        if ((count % 10 >= 2) && (count % 10 <= 4)) {
            return "катушки";
        }
        return "катушек";
    }

    static String readNonEmptyLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
        }
    }

    static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt + " Введите да или нет.");
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("да") || line.equals("yes")) {
                return true;
            } else if (line.equals("нет") || line.equals("no")) {
                return false;
            }
        }
    }

    private static boolean isEmptyAndReport(Warehouse warehouse) {
        if (warehouse.size() == 0) {
            System.out.println("Склад пуст");
            return true;
        }
        return false;
    }

    static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            int number;
            try {
                number = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести целое число");
                continue;
            }
            if (number >= min && number <= max) {
                return number;
            } else {
                System.out.println("Число должно быть в границах от " + min + " до " + max);
            }
        }
    }

    static double readPositiveDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            line = line.replace(',', '.');
            double number;
            try {
                number = Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести число");
                continue;
            }
            if ((number > 0) && (Double.isFinite(number))) {
                return number;
            } else {
                System.out.println("Нужно ввести конечное число больше 0");
            }
        }
    }

    static void handleSpend(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        int number = Main.readIntInRange(scanner, "Введите номер катушки", 1, warehouse.size());
        double weight = Main.readPositiveDouble(scanner, "Вес модели, г");
        Spool spool = warehouse.getSpool(number);
        boolean ok = warehouse.spendFilament(number, weight);

        if (ok) {
            System.out.printf("Списано. Осталось %.2f г, стоимость печати %.2f ₽%n",
                    spool.getGramsLeft(), spool.costOf(weight));
        } else {
            System.out.printf("Недостаточно пластика: есть %.2f г, нужно %.2f г%n",
                    spool.getGramsLeft(), weight);
        }
    }

    static void handleCostOf(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        int number = Main.readIntInRange(scanner, "Номер катушки", 1, warehouse.size());
        double weight = Main.readPositiveDouble(scanner, "Вес модели, г");
        Spool spool = warehouse.getSpool(number);
        System.out.printf("Стоимость печати: %.2f ₽%n", spool.costOf(weight));
    }

    static void handleRefill(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        int number = Main.readIntInRange(scanner, "Номер катушки", 1, warehouse.size());
        double weight = Main.readPositiveDouble(scanner, "Вес, который требуется добавить, г");
        Spool spool = warehouse.getSpool(number);
        boolean ok = spool.refill(weight);
        if (ok) {
            System.out.printf("Катушка пополнена, на %.2f граммов, теперь вес катушки %.2f%n", weight, spool.getGramsLeft());
        } else {
            System.out.println("Катушка не пополнена, введены некорректные данные для пополнения");
        }
    }

    static void handleGramsByMaterial(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        System.out.println("Введите наименование материала для поиска остатков");
        String targetMaterial = scanner.nextLine();
        System.out.printf("Всего на складе %.2f граммов %s%n", warehouse.gramsByMaterial(targetMaterial), targetMaterial);
    }

    static void handleGramsUsed(Warehouse warehouse) {
        System.out.printf("Пластика израсходовано %.2f грамм%n", warehouse.totalUsed());
    }

    static void handleAddSpool(Scanner scanner, Warehouse warehouse) {
        String materialSpool = readNonEmptyLine(scanner, "Введите материал новой катушки");
        String colorSpool = readNonEmptyLine(scanner, "Введите цвет новой катушки");
        double gramsSpool = readPositiveDouble(scanner, "Введите вес новой катушки");
        double pricePerKgSpool = readPositiveDouble(scanner, "Введите стоимость за кг новой катушки");
        warehouse.addSpool(new Spool(materialSpool, colorSpool, gramsSpool, pricePerKgSpool));
        System.out.printf("Катушка: %s добавлена%n", warehouse.getSpool(warehouse.size()).toString());
    }

    static void handleRemoveSpool(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        int removeNumber = readIntInRange(scanner, "Введите номер катушки для удаления", 1, warehouse.size());
        RemovalReason reason = readRemovalReason(scanner);
        boolean isToDelete = readYesNo(scanner, String.format("Вы уверены, что хотите удалить катушку %s, причина %s?", warehouse.getSpool(removeNumber), reason.getTitle().toLowerCase()));
        if (isToDelete) {
            warehouse.removeSpool(removeNumber, reason);
            printStock(warehouse);
        } else {
            System.out.println("Удаление отменено");
        }
    }

    static RemovalReason readRemovalReason(Scanner scanner) {
        System.out.println("Причина удаления");
        RemovalReason[] reasons = RemovalReason.values();
        for (int i = 0; i < reasons.length; i++) {
            System.out.println((i + 1) + ". " + reasons[i].getTitle());
        }
        int number = readIntInRange(scanner, "Выберите причину", 1, reasons.length);
        RemovalReason reason = reasons[number - 1];
        return reason;
    }

    static void handleRemoveEmpty(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        int countEmpty = warehouse.countEmpty();
        if (countEmpty == 0) {
            System.out.println("На складе нет пустых катушек");
            return;
        }
        boolean isToDelete = readYesNo(scanner, (String.format("Вы уверены, что хотите удалить %d %s?", countEmpty, spoolWord(countEmpty, Case.ACCUSATIVE))));
        if (!isToDelete) {
            System.out.println("Удаление отменено");
        } else {
            int removed = warehouse.removeEmpty();
            String word = spoolWord(removed, Case.NOMINATIVE);
            String deleted = "катушка".equals(word) ? "Удалена" : "Удалено";
            System.out.printf("%s %d %s%n", deleted, removed, word);
            printStock(warehouse);
        }
    }

    static void handleLowSpools(Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        Map<Integer, Spool> lowSpools = warehouse.lowSpools();
        if (lowSpools.isEmpty()) {
            System.out.println("Все катушки в достатке");
            return;
        }
        printStockHeader();
        for (Map.Entry<Integer, Spool> lowSpool : lowSpools.entrySet()) {
            System.out.println(lowSpool.getValue().toRow(lowSpool.getKey()));
        }
    }

    static void handleShowStock(Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        printStock(warehouse);
    }

    static void handleMaterialReport(Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }
        Map<String, Integer> spoolCount = warehouse.spoolCountByMaterial();
        Map<String, Double> spoolGrams = warehouse.materialReport();

        for (Map.Entry<String, Double> entry : spoolGrams.entrySet()) {
            String material = entry.getKey();
            double grams = entry.getValue();
            int count = spoolCount.getOrDefault(material, 0);
            System.out.printf("%-10s — %3d %-7s — %8.2f г%n", material, count, spoolWord(count, Case.NOMINATIVE), grams);
        }
    }

    static void handleMaterialUsedReport(Warehouse warehouse) {
        Map<String, Double> spoolGrams = warehouse.materialUsedReport();
        if (spoolGrams.isEmpty()) {
            System.out.println("Списаний еще не было");
            return;
        }
        Map<String, Integer> spoolCount = warehouse.spoolCountByMaterial();
        for (Map.Entry<String, Double> entry : spoolGrams.entrySet()) {
            String material = entry.getKey();
            double grams = entry.getValue();
            int count = spoolCount.getOrDefault(material, 0);
            String countString = (count > 0) ? "(на складе " + count + " " + spoolWord(count, Case.NOMINATIVE) + ")" : "(на складе нет катушек)";
            System.out.printf("%-10s — %8.2f г %s%n", material, grams, countString);
        }
    }

    static void handleMaterialBelow(Scanner scanner, Warehouse warehouse) {
        if (isEmptyAndReport(warehouse)) {
            return;
        }

        double grams = readPositiveDouble(scanner, "Введите минимальный порог пластика");
        Map<String, Double> toRestock = warehouse.materialsBelow(grams);
        if (toRestock.isEmpty()) {
            System.out.println("Докупать нечего");
            return;
        }
        for (Map.Entry<String, Double> entry : toRestock.entrySet()) {
            String material = entry.getKey();
            double gramsToAdd = grams - entry.getValue();
            System.out.printf("Материал %-10s нужно пополнить на %8.2f г%n", material, gramsToAdd);
        }
    }

    static void printStockHeader() {
        System.out.printf("%4s | %-10s | %-11s |  %11s | %10s | %s%n", "№п/п", "Материал", "Цвет", "Вес (грамм)", "Цена", "Предупреждения");
        System.out.println("*".repeat(80));
    }

    static void handleWriteOffsByMaterial(Warehouse warehouse) {
        Map<String, List<WriteOff>> byMaterial = warehouse.writeOffsByMaterial();
        if (byMaterial.isEmpty()) {
            System.out.println("Списаний еще не было");
            return;
        }
        for (Map.Entry<String, List<WriteOff>> entry : byMaterial.entrySet()) {
            System.out.printf("%s:%n", entry.getKey());
            for (WriteOff record : entry.getValue()) {
                System.out.printf("  %s — вес: %.2f г — %.2f ₽%n", record.getColor(), record.getGrams(), record.cost());
            }
        }
    }

    static void handleLoss(Warehouse warehouse) {

        if (!warehouse.hasLosses()) {
            System.out.println("Потерь не было");
            return;
        }
        for (RemovalRecord removalRecord : warehouse.getRemovalRecords()) {
            if (removalRecord.getReason().isLoss()) {
                System.out.printf("%-5s %-10s %8.2f г %8.2f ₽ %s%n", removalRecord.getMaterial(), removalRecord.getColor(), removalRecord.getGrams(), removalRecord.lossCost(), removalRecord.getReason().getTitle());
            }
        }
        System.out.printf("Всего потеряно %.2f г на сумму %.2f ₽%n", warehouse.lossGrams(), warehouse.lossCost());
    }

    static void printMenu() {
        System.out.println("====Меню склада====");
        System.out.println("1. Показать склад");
        System.out.println("2. Списать печать");
        System.out.println("3. Рассчитать стоимость печати (без списания)");
        System.out.println("4. Пополнить катушку");
        System.out.println("5. Стоимость всего склада");
        System.out.println("6. Остаток по материалу");
        System.out.println("7. Пластика израсходовано");
        System.out.println("8. Добавить катушку");
        System.out.println("9. Удалить катушку");
        System.out.println("10. Удалить пустые катушки");
        System.out.println("11. Заканчивающиеся катушки");
        System.out.println("12. Отчет по запасу материалов");
        System.out.println("13. Потребность пополнения материалов");
        System.out.println("14. Отчет об использованном пластике");
        System.out.println("15. Журнал списаний по материалам");
        System.out.println("16. Журнал по потерям");
        System.out.println("0. Выход");
    }

    static void printStock(Warehouse warehouse) {
        printStockHeader();
        for (int i = 1; i <= warehouse.size(); i++) {
            System.out.println(warehouse.getSpool(i).toRow(i));
        }
    }

    static boolean loadSpools(Path path) {
        try {
            List<Spool> spools = WarehouseFileStorage.loadFromFile(path);
            for (Spool spool : spools) {
                warehouse.addSpool(spool);
            }
        } catch (NoSuchFileException e) {
            System.out.println("Файл катушек пока не создан. Начинаем с пустого склада");
            return true;
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Ошибка " + e);
            return false;
        }
        return true;
    }
}
