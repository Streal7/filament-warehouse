import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SpoolTest {
    static void check(String name, boolean passed) {
        System.out.println((passed ? "✅ " : "❌ ") + name);
    }

    public static void main(String[] args) throws IOException {
        Warehouse warehouse = createTestWarehouse();

        check("getSpool(0) -> null", warehouse.getSpool(0) == null);
        check("getSpool(7) -> null", warehouse.getSpool(7) == null);
        check("gramsByMaterial(\"PLA\") ожидаем 2800", approxEquals(warehouse.gramsByMaterial("PLA"), 2800, 0.001));
        check("gramsByMaterial(\"pla\") ожидаем 2800", approxEquals(warehouse.gramsByMaterial("pla"), 2800, 0.001));
        check("gramsByMaterial(\"ABS\") ожидаем 0", approxEquals(warehouse.gramsByMaterial("ABS"), 0, 0.001));
        check("totalUsed до списаний ожидаем 0", approxEquals(warehouse.totalUsed(), 0, 0.001));
        check("totalValue 4566,9", approxEquals(warehouse.totalValue(), 4566.9, 0.001));
        check("spendFilament(100) → true", warehouse.spendFilament(1, 100));
        check("spendFilament(100) → totalUsed()", approxEquals(warehouse.totalUsed(), 100, 0.001));
        check("getSpool(1) и getSpool(6) — разные объекты", warehouse.getSpool(1) != warehouse.getSpool(6));
        check("списание с 1-й не затронуло 6-ю → остаток 850", approxEquals(warehouse.getSpool(6).getGramsLeft(), 850, 0.001));
        check("totalValue 4416,9", approxEquals(warehouse.totalValue(), 4416.9, 0.001));
        check("new Spool(PLA белый, 850, 1500).isLow() →  false", !(new Spool("PLA", "Белый", 850, 1500).isLow()));
        check("катушка на 60 г isLow() →  true", new Spool("PLA", "синий", 60, 1500).isLow());
        check("катушка на 100 г isLow() →  false", !(new Spool("PLA", "красный", 100, 1500).isLow()));
        Spool plaWhite = new Spool("Pla", "Белый", 100, 1500);
        check("1500 ₽/кг → costOf(50) 75 → true", approxEquals(plaWhite.costOf(50), 75.00, 0.001));
        check("costOf(50)остаток не изменился → true", approxEquals(plaWhite.getGramsLeft(), 100, 0.001));
        Spool plaRed = new Spool("PLA", "Красный", 850, 1500);
        check("spend(100) → true", plaRed.spend(100));
        check("spend(100) на 850 г → gramsUsed", approxEquals(plaRed.getGramsUsed(), 100, 0.001));
        check("неудачный spend(2000) больше остатка - false", !plaRed.spend(2000));
        check("неудачный spend(2000) → gramsUsed", approxEquals(plaRed.getGramsUsed(), 100, 0.001));
        check("PLA красный остаток 750г → true", approxEquals(plaRed.getGramsLeft(), 750, 0.001));
        Spool plaBlue = new Spool("PLA", "синий", 120.5, 1500);
        check("120,5 г → spend(200) ожидаем false", !plaBlue.spend(200));
        check("после операции остаток не изменился 120.5", approxEquals(plaBlue.getGramsLeft(), 120.5, 0.001));
        check("spend(0) → false, остаток не изменился", !plaBlue.spend(0));
        check("после операции остаток не изменился 120.5", approxEquals(plaBlue.getGramsLeft(), 120.5, 0.001));
        check("spend(-5)", !plaBlue.spend(-5));
        check("после операции остаток не изменился 120.5", approxEquals(plaBlue.getGramsLeft(), 120.5, 0.001));
        check("refill(1000)", new Spool("PLA", "синий", 100, 1500).refill(1000));
        check("refill(-10)", !(new Spool("PLA", "синий", 100, 1500).refill(-10)));
        Spool tpu = new Spool("TPU", "Прозрачный", 60, 2500);
        check("refill(1000) → true", tpu.refill(1000));
        check("после refill остаток 1060", approxEquals(tpu.getGramsLeft(), 1060, 0.001));
        Spool petg = new Spool("PETG", "Желтый", 120.5, 1800);
        check("новая катушка → gramsUsed ожидается 0", approxEquals(petg.getGramsUsed(), 0.00, 0.001));
        check("spend(120.5) — списать ровно всё → true", petg.spend(120.5));
        check("остаток 0", approxEquals(petg.getGramsLeft(), 0, 0.001));
        check("после этого isLow() → true", petg.isLow());
        check("getSpool(1).color", warehouse.getSpool(1).getColor().equals("Белый"));
        check("size() ожидаем 6", warehouse.size() == 6);
        check("getSpool(5).material", warehouse.getSpool(5).getMaterial().equals("PLA"));
        check("getSpool(2) == getSpool(2)", warehouse.getSpool(2) == warehouse.getSpool(2));
        check("toString() новой катушки PLA Белый 850 равен \"PLA Белый, 850,00 г\"", warehouse.getSpool(6).toString().equals("PLA Белый, 850,00 г"));
        check("Катушка с материалом \"Pla\" → getMaterial() равен \"PLA\"", plaWhite.getMaterial().equals("PLA"));
        check("Добавление катушки с ABS", warehouse.addSpool(new Spool("ABS", "Серый", 500, 1700)));
        check("Проверка size() после добавления 7ой катушки", warehouse.size() == 7);
        check("getSpool(7).getMaterial() == ABS", warehouse.getSpool(7).getMaterial().equals("ABS"));
        check("gramsByMaterial == 500", approxEquals(warehouse.gramsByMaterial("ABS"), 500, 0.001));
        check("totalValue 4416,9 + 850 = 5266,9", approxEquals(warehouse.totalValue(), 5266.9, 0.001));
        check("getSpool(8) -> null", warehouse.getSpool(8) == null);
        check("addSpool(null) == false", !warehouse.addSpool(null));
        check("Размер после неудачного добавления не изменился", warehouse.size() == 7);
        warehouse.addSpool(new Spool("abs", "Белый", 1000, 1700));
        check("totalValue 5266,9 + 1700 = 6966.9", approxEquals(warehouse.totalValue(), 6966.9, 0.001));
        check("проверка \"abs\" без учета регистра gramsByMaterial == 1500", approxEquals(warehouse.gramsByMaterial("ABS"), 1500, 0.001));
        //Тесты удаления катушки
        Warehouse warehouse1 = createTestWarehouse();
        check("Удалить катушку №1 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("size() --> 5", warehouse1.size() == 5);
        check("getSpool(1).getMaterial() --> PETG", warehouse1.getSpool(1).getMaterial().equals("PETG"));
        check("gramsByMaterial(\"PLA\") --> 1950", approxEquals(warehouse1.gramsByMaterial("PLA"), 1950, 0.001));
        check("Удалить катушку №0 --> false", !warehouse1.removeSpool(0, RemovalReason.USED_UP));
        check("Удалить катушку №6 --> false", !warehouse1.removeSpool(6, RemovalReason.USED_UP));
        check("Удалить катушку №1 из 5 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("Удалить катушку №1 из 4 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("Удалить катушку №1 из 3 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("Удалить катушку №1 из 2 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("Удалить катушку №1 из 1 --> true", warehouse1.removeSpool(1, RemovalReason.USED_UP));
        check("size() --> 0", warehouse1.size() == 0);
        check("totalValue()", warehouse1.totalValue() == 0);
        check("totalUsed()", warehouse1.totalUsed() == 0);
        check("getSpool(1) -- > false", warehouse1.getSpool(1) == null);
        check("removeSpool(1) -- > false", !warehouse1.removeSpool(1, RemovalReason.USED_UP));
        //Тесты удаления пустых катушек
        Warehouse warehouse2 = createTestWarehouse();
        check("countEmpty() --> 0", warehouse2.countEmpty() == 0);
        check("getSpool(1) spend 850 ", warehouse2.getSpool(1).spend(850));
        check("removeEmpty() == 1", warehouse2.removeEmpty() == 1);
        check("getSpool(1) материал PETG", "PETG".equals(warehouse2.getSpool(1).getMaterial()));
        warehouse2.addSpool(new Spool("abs", "Белый", 0, 1700));
        warehouse2.addSpool(new Spool("abs", "Белый", 0.0005, 1700));
        warehouse2.addSpool(new Spool("abs", "Белый", 1, 1700));
        check("остаток 0 ---> isEmpty true", warehouse2.getSpool(6).isEmpty());
        check("остаток 0.0005 ---> isEmpty true", warehouse2.getSpool(7).isEmpty());
        check("остаток 1 ---> isEmpty false", !warehouse2.getSpool(8).isEmpty());
        check("остаток 120.5 ---> isEmpty false", !warehouse2.getSpool(1).isEmpty());
        warehouse2.getSpool(1).spend(120.5);
        check("countEmpty() после списания --> 3", warehouse2.countEmpty() == 3);
        check("остаток после spend 0 ---> isEmpty true", warehouse2.getSpool(1).isEmpty());
        check("removeEmpty() --> 3", warehouse2.removeEmpty() == 3);
        check("size() --> 5", warehouse2.size() == 5);
        boolean hasEmptySpool = false;
        for (int i = 1; i <= warehouse2.size(); i++) {
            if (warehouse2.getSpool(i).isEmpty()) {
                hasEmptySpool = true;
                break;
            }
        }
        check("ни у одной катушки остаток не 0", !hasEmptySpool);
        check("removeEmpty() --> 0", warehouse2.removeEmpty() == 0);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        warehouse2.removeSpool(1, RemovalReason.USED_UP);
        check("size() --> 0", warehouse2.size() == 0);
        check("removeEmpty() --> 0", warehouse2.removeEmpty() == 0);
        Warehouse warehouse3 = createTestWarehouse();
        check("Заканчивается у одной катушки", warehouse3.lowSpools().size() == 1);
        Map<Integer, Spool> lowWarehouse = warehouse3.lowSpools();
        check("Ключ 4 есть в lowSpools", lowWarehouse.containsKey(4));
        check("По ключу 4 лежит катушка №4 со склада", lowWarehouse.get(4) == warehouse3.getSpool(4));
        lowWarehouse.clear();
        check("Размер исходного списка не изменился", warehouse3.size() == 6);
        warehouse3.getSpool(1).spend(800);
        check("Заканчивается у двух катушек", warehouse3.lowSpools().size() == 2);
        check("На пустом складе не равно null", warehouse1.lowSpools() != null);
        check("warehouse1.lowSpools().isEmpty()", warehouse1.lowSpools().isEmpty());
        Warehouse warehouse4 = createTestWarehouse();
        check("materialReport(PLA) --> 2800", approxEquals(2800, warehouse4.materialReport().getOrDefault("PLA", -1.0), 0.001));
        check("materialReport(PETG) --> 120.5", approxEquals(120.5, warehouse4.materialReport().getOrDefault("PETG", -1.0), 0.001));
        check("materialReport(TPU) --> 60", approxEquals(60, warehouse4.materialReport().getOrDefault("TPU", -1.0), 0.001));
        check("materialReport на пустом складе", warehouse2.materialReport().isEmpty());
        warehouse4.materialReport().clear();
        check("materialReport(PLA) после clear() --> 2800", approxEquals(2800, warehouse4.materialReport().getOrDefault("PLA", -1.0), 0.001));
        check("materialReport(PETG) после clear() --> 120.5", approxEquals(120.5, warehouse4.materialReport().getOrDefault("PETG", -1.0), 0.001));
        check("materialReport(TPU) после clear() --> 60", approxEquals(60, warehouse4.materialReport().getOrDefault("TPU", -1.0), 0.001));
        warehouse4.getSpool(4).spend(60);
        check("materialReport(TPU) --> 0.00", approxEquals(0.00, warehouse4.materialReport().getOrDefault("TPU", -1.0), 0.001));
        check("Тест на количество ключей --> 3", warehouse4.materialReport().size() == 3);
        Warehouse warehouse5 = createTestWarehouse();
        warehouse5.getSpool(1).spend(800);
        warehouse5.getSpool(6).spend(800);
        Map<Integer, Spool> lowWarehouse5 = warehouse5.lowSpools();
        check("проверяем ключи --> 1", lowWarehouse5.containsKey(1));
        check("проверяем ключи --> 4", lowWarehouse5.containsKey(4));
        check("проверяем ключи --> 6", lowWarehouse5.containsKey(6));
        check("Проверяем размер lowWarehouse5 --> 3", lowWarehouse5.size() == 3);
        check("spoolCountByMaterial() PLA -- > 4", warehouse5.spoolCountByMaterial().getOrDefault("PLA", -1) == 4);
        check("spoolCountByMaterial() TPU -- > 1", warehouse5.spoolCountByMaterial().getOrDefault("TPU", -1) == 1);
        check("spoolCountByMaterial() PETG -- > 1", warehouse5.spoolCountByMaterial().getOrDefault("PETG", -1) == 1);
        check("Пустой склад --> пустая Map spoolCountByMaterial", warehouse2.spoolCountByMaterial().isEmpty());
        warehouse5.removeSpool(1, RemovalReason.USED_UP);
        check("spoolCountByMaterial() PLA после удаления 1 катушки -- > 3", warehouse5.spoolCountByMaterial().getOrDefault("PLA", -1) == 3);
        check("Тест на количество ключей spoolCountByMaterial --> 3", warehouse4.spoolCountByMaterial().size() == 3);
        Warehouse warehouse6 = createTestWarehouse();
        check("порог 200 → contains PETG", warehouse6.materialsBelow(200).containsKey("PETG"));
        check("порог 200 → contains TPU", warehouse6.materialsBelow(200).containsKey("TPU"));
        check("порог 200 -> PETG и TPU, 2 ключа", warehouse6.materialsBelow(200).size() == 2);
        check("порог 61 -> TPU, 1 ключ", warehouse6.materialsBelow(61).size() == 1);
        check("порог 60 -> TPU, не докупаем", warehouse6.materialsBelow(60).isEmpty());
        check("порог 3000 → PLA, PETG и TPU, 3 ключа", warehouse6.materialsBelow(3000).size() == 3);
        check("порог 3000 → contains PETG", warehouse6.materialsBelow(3000).containsKey("PETG"));
        check("порог 3000 → contains TPU", warehouse6.materialsBelow(3000).containsKey("TPU"));
        check("порог 3000 → contains PLA", warehouse6.materialsBelow(3000).containsKey("PLA"));
        check("после вызова materialReport() по-прежнему 3 материала", warehouse6.materialReport().size() == 3);
        warehouse6.spendFilament(1, 800);
        check("на  складе расход по PLA 800", approxEquals(800.00, warehouse6.materialUsedReport().getOrDefault("PLA", -1.00), 0.001));
        warehouse6.spendFilament(4, 50);
        check("на  складе расход по TPU 50", approxEquals(50.00, warehouse6.materialUsedReport().getOrDefault("TPU", -1.00), 0.001));
        check("неудачное списание", !warehouse6.spendFilament(4, 50));
        check("на новом складе расход по TPU 50 после неудачного списания", approxEquals(50.00, warehouse6.materialUsedReport().getOrDefault("TPU", -1.00), 0.001));
        check("Пустой склад --> пустая Map materialUsedReport", warehouse2.materialUsedReport().isEmpty());

        WriteOff writeOff = new WriteOff("PLA", "Белый", 800, 1500);

        WriteOff writeOff2 = new WriteOff("PETG", "Черный", 120.5, 1800);
        check("writeOff.getMaterial() --> PLA", "PLA".equals(writeOff.getMaterial()));
        check("writeOff.getColor() --> Белый", "Белый".equals(writeOff.getColor()));
        check("writeOff.getGrams() --> 800.00", approxEquals(800.00, writeOff.getGrams(), 0.001));
        check("writeOff.getPricePerKg() --> 1500", approxEquals(1500.00, writeOff.getPricePerKg(), 0.001));
        check("writeOff.cost(800,1500) --> 1200", approxEquals(writeOff.cost(), 1200, 0.001));
        check("writeOff2.cost() --> 216.9", approxEquals(216.9, writeOff2.cost(), 0.001));
        Warehouse warehouse7 = createTestWarehouse();
        check("spendFilament(1, 800) --> true", warehouse7.spendFilament(1, 800));
        List<WriteOff> records = warehouse7.getSpendRecords();
        check("в журнале одна запись", records.size() == 1);
        check("records.getMaterial = PLA", records.size() == 1 && "PLA".equals(records.get(0).getMaterial()));
        check("records.getColor = Белый", records.size() == 1 && "Белый".equals(records.get(0).getColor()));
        check("records.getGrams = 800", records.size() == 1 && approxEquals(800.00, records.get(0).getGrams(), 0.001));
        check("records.getPricePerKG = 1500", records.size() == 1 && approxEquals(1500.00, records.get(0).getPricePerKg(), 0.001));
        check("spendFilament(1, 800) --> false", !warehouse7.spendFilament(1, 800));
        check("журнал не изменился", warehouse7.getSpendRecords().size() == 1);
        check("списание было именно по катушке 1", approxEquals(warehouse7.getSpool(1).getGramsLeft(), 50.00, 0.001));
        records.clear();
        check("clear() не меняет журнал", warehouse7.getSpendRecords().size() == 1);
        Warehouse warehouse8 = createTestWarehouse();
        check("warehouse8.spendFilament(1,800) --> true", warehouse8.spendFilament(1, 800));
        check("Удаление катушки --> true", warehouse8.removeSpool(1, RemovalReason.USED_UP));
        check("warehouse8.materialUsedReport(PLA) --> 800", approxEquals(800.00, warehouse8.materialUsedReport().getOrDefault("PLA", -1.00), 0.001));
        check("warehouse8.totalUsed(PLA) --> 800", approxEquals(800.00, warehouse8.totalUsed(), 0.001));
        check("Списаний нет отчет пуст", new Warehouse().materialUsedReport().isEmpty());

        Warehouse warehouse9 = createTestWarehouse();
        check("mostUsedMaterial списаний нет --> null", warehouse9.mostUsedMaterial() == null);
        warehouse9.spendFilament(2, 100);
        warehouse9.spendFilament(1, 50);
        warehouse9.spendFilament(4, 55);
        check("mostUsedMaterial --> PETG", "PETG".equals(warehouse9.mostUsedMaterial()));
        warehouse9.spendFilament(1, 50);
        check("mostUsedMaterial() первый по алфавиту из двух одинаковых --> PETG", "PETG".equals(warehouse9.mostUsedMaterial()));

        Warehouse warehouse10 = createTestWarehouse();
        Map<String, List<WriteOff>> groups = warehouse10.writeOffsByMaterial();
        check("Если список списаний пуст возвращаем пустой Map", groups.isEmpty());
        warehouse10.spendFilament(1, 100);
        warehouse10.spendFilament(6, 200);
        warehouse10.spendFilament(4, 10);
        groups = warehouse10.writeOffsByMaterial();
        check("После списаний PLA PLA TPU --> 2 ключа", groups.size() == 2);
        check("После списаний PLA PLA TPU --> 2 записи PLA в порядке списания", groups.containsKey("PLA") && groups.get("PLA").size() == 2);
        check("PLA: первая запись 100 г, вторая 200 г", groups.containsKey("PLA") && groups.get("PLA").size() == 2
                && approxEquals(100, groups.get("PLA").get(0).getGrams(), 0.001) && approxEquals(200, groups.get("PLA").get(1).getGrams(), 0.001));
        check("spendFilament(1, 1000) при остатке 750 --> false", !warehouse10.spendFilament(1, 1000));
        groups = warehouse10.writeOffsByMaterial();
        check("Неудачное списание не попадает в группировку", groups.containsKey("PLA") && groups.get("PLA").size() == 2);
        warehouse10.writeOffsByMaterial().get("PLA").clear();
        groups = warehouse10.writeOffsByMaterial();
        check("warehouse10.writeOffsByMaterial().get(\"PLA\").clear() не меняет список", groups.containsKey("PLA") && groups.get("PLA").size() == 2);
        check("TPU: = одна запись 10 г", groups.containsKey("TPU") && groups.get("TPU").size() == 1 && approxEquals(10, groups.get("TPU").get(0).getGrams(), 0.001));
        Warehouse warehouse11 = createTestWarehouse();
        check("color \"синий\" --> \"Синий\"", "Синий".equals(new Spool("PLA", "синий", 100, 1500).getColor()));
        check("color \"СИНИЙ\" --> \"Синий\"", "Синий".equals(new Spool("PLA", "СИНИЙ", 100, 1500).getColor()));
        check("color \"  синий  \" --> \"Синий\"", "Синий".equals(new Spool("PLA", "  синий  ", 100, 1500).getColor()));
        check("склад №5 \"синий\" --> \"Синий\"", "Синий".equals(warehouse11.getSpool(5).getColor()));
        check("color \"\" --> \"Без цвета\"", "Без цвета".equals(new Spool("PLA", "", 100, 1500).getColor()));
        check("color \"   \" --> \"Без цвета\"", "Без цвета".equals(new Spool("PLA", "   ", 100, 1500).getColor()));
        check("spoolWord(0, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(0, Main.Case.NOMINATIVE)));
        check("spoolWord(1, Main.Case.NOMINATIVE)  --> катушка", "катушка".equals(Main.spoolWord(1, Main.Case.NOMINATIVE)));
        check("spoolWord(2, Main.Case.NOMINATIVE)  --> катушки", "катушки".equals(Main.spoolWord(2, Main.Case.NOMINATIVE)));
        check("spoolWord(3, Main.Case.NOMINATIVE) --> катушки", "катушки".equals(Main.spoolWord(3, Main.Case.NOMINATIVE)));
        check("spoolWord(4, Main.Case.NOMINATIVE) --> катушки", "катушки".equals(Main.spoolWord(4, Main.Case.NOMINATIVE)));
        check("spoolWord(5, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(5, Main.Case.NOMINATIVE)));
        check("spoolWord(11, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(11, Main.Case.NOMINATIVE)));
        check("spoolWord(12, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(12, Main.Case.NOMINATIVE)));
        check("spoolWord(13, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(13, Main.Case.NOMINATIVE)));
        check("spoolWord(14, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(14, Main.Case.NOMINATIVE)));
        check("spoolWord(21, Main.Case.NOMINATIVE)  --> катушка", "катушка".equals(Main.spoolWord(21, Main.Case.NOMINATIVE)));
        check("spoolWord(22, Main.Case.NOMINATIVE) --> катушки", "катушки".equals(Main.spoolWord(22, Main.Case.NOMINATIVE)));
        check("spoolWord(25, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(25, Main.Case.NOMINATIVE)));
        check("spoolWord(100, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(100, Main.Case.NOMINATIVE)));
        check("spoolWord(101, Main.Case.NOMINATIVE) --> катушка", "катушка".equals(Main.spoolWord(101, Main.Case.NOMINATIVE)));
        check("spoolWord(111, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(111, Main.Case.NOMINATIVE)));
        check("spoolWord(112, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(112, Main.Case.NOMINATIVE)));
        check("spoolWord(114, Main.Case.NOMINATIVE) --> катушек", "катушек".equals(Main.spoolWord(114, Main.Case.NOMINATIVE)));
        check("spoolWord(1, Main.Case.ACCUSATIVE) --> катушку", "катушку".equals(Main.spoolWord(1, Main.Case.ACCUSATIVE)));
        check("spoolWord(21, Main.Case.ACCUSATIVE) --> катушку", "катушку".equals(Main.spoolWord(21, Main.Case.ACCUSATIVE)));
        check("spoolWord(101, Main.Case.ACCUSATIVE) --> катушку", "катушку".equals(Main.spoolWord(101, Main.Case.ACCUSATIVE)));
        check("spoolWord(2, Main.Case.ACCUSATIVE)  --> катушки", "катушки".equals(Main.spoolWord(2, Main.Case.ACCUSATIVE)));
        check("spoolWord(5, Main.Case.ACCUSATIVE) --> катушек", "катушек".equals(Main.spoolWord(5, Main.Case.ACCUSATIVE)));
        check("spoolWord(11, Main.Case.ACCUSATIVE) --> катушек", "катушек".equals(Main.spoolWord(11, Main.Case.ACCUSATIVE)));
        boolean thrown = false;
        try {
            new Spool("PLA", "Белый", -100, 1500);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(gramsLeft = -100) --> IllegalArgumentException", thrown);
        check("Spool(gramsLeft = 0) -->  создается, остаток 0", approxEquals(new Spool("PLA", "Белый", 0, 1500).getGramsLeft(), 0.00, 0.001));

        thrown = false;
        try {
            new Spool("PLA", "Белый", 100, 0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(pricePerKg = 0) --> IllegalArgumentException", thrown);

        thrown = false;
        try {
            new Spool("PLA", "Белый", 100, -1500);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(pricePerKg = -1500) --> IllegalArgumentException", thrown);

        check("Spool(pricePerKg = 0.01) --> создается", approxEquals(new Spool("PLA", "Белый", 100, 0.01).getPricePerKg(), 0.01, 0.001));

        thrown = false;
        try {
            new Spool("", "Белый", 100, 1500);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(material = \"\") --> IllegalArgumentException", thrown);

        thrown = false;
        try {
            new Spool("    ", "Белый", 100, 1500);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(material = \"    \") --> IllegalArgumentException", thrown);

        thrown = false;
        try {
            new Spool(null, "Белый", 100, 1500);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Spool(material = null) --> IllegalArgumentException", thrown);
        check("Spool(color = null) --> \"Без цвета\"", "Без цвета".equals(new Spool("PLA", null, 100, 1500).getColor()));
        check("Spool(material = \"    pla    \") --> PLA", "PLA".equals(new Spool("    pla    ", "Белый", 100, 1500).getMaterial()));
        Scanner input = new Scanner("abc\n99\n5\n");
        check("readIntInRange: abc, 99, затем 5 --> 5", Main.readIntInRange(input, "Тест", 0, 15) == 5);
        Scanner input1 = new Scanner("12 abc\n1");
        check("readIntInRange: 12 abc\\n1\\n--> 1", Main.readIntInRange(input1, "Тест", 0, 15) == 1);
        Scanner input2 = new Scanner("   1  \n1\n");
        check("readIntInRange: \"   1   \" --> 1", Main.readIntInRange(input2, "Тест", 0, 15) == 1);
        Scanner input3 = new Scanner("a5\n1\n");
        check("readIntInRange: a5\\n1\\n--> 1", Main.readIntInRange(input3, "Тест", 0, 15) == 1);
        Scanner input4 = new Scanner("\n2\n");
        check("readIntInRange: \\n2\\n--> 2", Main.readIntInRange(input4, "Тест", 0, 15) == 2);

        Scanner input5 = new Scanner("0\n");
        check("readIntInRange: \"0\\n\" --> 0", Main.readIntInRange(input5, "Тест", 0, 15) == 0);
        Scanner input6 = new Scanner("15\n");
        check("readIntInRange: 15\\n --> 15", Main.readIntInRange(input6, "Тест", 0, 15) == 15);
        Scanner input7 = new Scanner("-1\n3\n");
        check("readIntInRange: -1\\n3\\n--> 3", Main.readIntInRange(input7, "Тест", 0, 15) == 3);
        check("readPositiveDouble:119,5\\n → 119.5", approxEquals(Main.readPositiveDouble(new Scanner("119,5\n"), "Тест"), 119.5, 0.001));
        check("readPositiveDouble:119.5\\n → 119.5", approxEquals(Main.readPositiveDouble(new Scanner("119.5\n"), "Тест"), 119.5, 0.001));
        check("readPositiveDouble:0\\n-5\\n10\\n → 10.0", approxEquals(Main.readPositiveDouble(new Scanner("0\n-05\n10\n"), "Тест"), 10.0, 0.001));
        check("readPositiveDouble:abc\\n2,5\\n → 2.5", approxEquals(Main.readPositiveDouble(new Scanner("abc\n2,5\n"), "Тест"), 2.5, 0.001));
        check("readPositiveDouble:\"   2,5   \" → 2.5", approxEquals(Main.readPositiveDouble(new Scanner("   2,5   \n"), "Тест"), 2.5, 0.001));
        check("readPositiveDouble:abc\\n3\\n → 3.0", approxEquals(Main.readPositiveDouble(new Scanner("12 abc\n3\n"), "Тест"), 3.0, 0.001));
        check("readPositiveDouble:Infinity\\n5\\n → 5.0", approxEquals(Main.readPositiveDouble(new Scanner("Infinity\n5\n"), "Тест"), 5.0, 0.001));
        check("DEFECT.isLoss() --> true", RemovalReason.DEFECT.isLoss());
        check("BROKEN.isLoss() --> true", RemovalReason.BROKEN.isLoss());
        check("USED_UP.isLoss() --> false", !RemovalReason.USED_UP.isLoss());
        RemovalRecord defect = new RemovalRecord("PLA", "Белый", 600, 1500, RemovalReason.DEFECT);
        check("RemovalRecord.getMaterial --> PLA", "PLA".equals(defect.getMaterial()));
        check("RemovalReason.DEFECT.getTitle() --> Брак", "Брак".equals(RemovalReason.DEFECT.getTitle()));
        check("RemovalRecord.getColor --> Белый", "Белый".equals(defect.getColor()));
        check("RemovalRecord.getGrams --> 600.0", approxEquals(defect.getGrams(), 600, 0.001));
        check("RemovalRecord.getPricePerKg --> 1500.0", approxEquals(defect.getPricePerKg(), 1500, 0.001));
        check("RemovalRecord.getReason --> DEFECT", defect.getReason() == RemovalReason.DEFECT);
        check("defect.lossCost() --> 900.0", approxEquals(defect.lossCost(), 900, 0.001));
        RemovalRecord usedUp = new RemovalRecord("PLA", "Белый", 10, 1500, RemovalReason.USED_UP);
        check("RemovalRecord(USED_UP, 10 г).lossCost() --> 0", approxEquals(usedUp.lossCost(), 0, 0.001));
        Warehouse warehouse12 = createTestWarehouse();
        check("removeSpool(1, DEFECT) --> true", warehouse12.removeSpool(1, RemovalReason.DEFECT));
        List<RemovalRecord> removals = warehouse12.getRemovalRecords();
        check("журнал удалений: одна запись", removals.size() == 1);
        check("запись: PLA, 850 г, DEFECT", removals.size() == 1
                && "PLA".equals(removals.get(0).getMaterial())
                && approxEquals(removals.get(0).getGrams(), 850, 0.001)
                && removals.get(0).getReason() == RemovalReason.DEFECT);
        check("lossGrams() --> 850", approxEquals(warehouse12.lossGrams(), 850, 0.001));
        check("lossCost() --> 1275", approxEquals(warehouse12.lossCost(), 1275, 0.001));
        check("removeSpool(99, DEFECT) --> false", !warehouse12.removeSpool(99, RemovalReason.DEFECT));
        check("после removeSpool(99) журнал: 1 запись", warehouse12.getRemovalRecords().size() == 1);

        thrown = false;
        try {
            warehouse12.removeSpool(1, null);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("removeSpool(1, null) --> IllegalArgumentException", thrown);
        check("после removeSpool(1, null) размер склада --> 5", warehouse12.size() == 5);
        check("брак не попал в расход: totalUsed() --> 0", approxEquals(warehouse12.totalUsed(), 0, 0.001));

        warehouse12.getRemovalRecords().clear();
        check("clear() копии не меняет журнал: 1 запись", warehouse12.getRemovalRecords().size() == 1);
        Warehouse warehouse13 = createTestWarehouse();
        warehouse13.spendFilament(4, 60);
        check("warehouse13: removeEmpty() --> 1", warehouse13.removeEmpty() == 1);
        List<RemovalRecord> removals13 = warehouse13.getRemovalRecords();
        check("warehouse13: запись TPU, 0 г, USED_UP", removals13.size() == 1
                && "TPU".equals(removals13.get(0).getMaterial())
                && approxEquals(removals13.get(0).getGrams(), 0, 0.001)
                && removals13.get(0).getReason() == RemovalReason.USED_UP);
        check("warehouse13: lossGrams() --> 0", approxEquals(warehouse13.lossGrams(), 0, 0.001));
        check("warehouse13: lossCost() --> 0", approxEquals(warehouse13.lossCost(), 0, 0.001));
        check("warehouse13: removeSpool(1, USED_UP) --> true", warehouse13.removeSpool(1, RemovalReason.USED_UP));
        check("warehouse13: USED_UP с остатком 850 г не потеря: lossGrams() --> 0", approxEquals(warehouse13.lossGrams(), 0, 0.001));
        check("warehouse13: lossCost() --> 0", approxEquals(warehouse13.lossCost(), 0, 0.001));
        Warehouse warehouse14 = createTestWarehouse();
        check("warehouse14.hasLosses() --> false", !warehouse14.hasLosses());
        warehouse14.spendFilament(4, 60);
        warehouse14.removeEmpty();
        check("warehouse14.hasLosses() после удаления пустой --> false", !warehouse14.hasLosses());
        check("removeSpool(4, RemovalReason.BROKEN) --> true", warehouse14.removeSpool(4, RemovalReason.BROKEN));
        check("warehouse14.hasLosses() после удаления по поломке --> true", warehouse14.hasLosses());
        check("readRemovalReason(\"1\\n\") --> DEFECT", Main.readRemovalReason(new Scanner("1\n")) == (RemovalReason.DEFECT));
        check("readRemovalReason(\"3\\n\") --> USED_UP", Main.readRemovalReason(new Scanner("3\n")) == (RemovalReason.USED_UP));
        check("readRemovalReason(\"abc\\n2\\n\") --> BROKEN", Main.readRemovalReason(new Scanner("abc\n2\n")) == (RemovalReason.BROKEN));
        check("readRemovalReason(\"0\\n4\\n1\\n\") --> DEFECT", Main.readRemovalReason(new Scanner("0\n4\n1\n")) == (RemovalReason.DEFECT));
        check("соответствие формата записи в файл", "PLA|Белый|850.0|1500.0".equals(WarehouseFileStorage.encode(new Spool("PLA", "Белый", 850, 1500))));
        Spool expectedSpool = new Spool("PLA", "Белый", 850.0005, 1500);
        Spool actualSpool = WarehouseFileStorage.decode(WarehouseFileStorage.encode(expectedSpool));
        check("Соответствие материала исходной катушки и после encode/decode", actualSpool.getMaterial().equals(expectedSpool.getMaterial()));
        check("Соответствие цвета исходной катушки и после encode/decode", actualSpool.getColor().equals(expectedSpool.getColor()));
        check("Соответствие веса исходной катушки и после encode/decode", actualSpool.getGramsLeft() == expectedSpool.getGramsLeft());
        check("Соответствие цены исходной катушки и после encode/decode", actualSpool.getPricePerKg() == expectedSpool.getPricePerKg());
        thrown = false;
        try {
            WarehouseFileStorage.decode("PLA|Белый|150.00");
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Восстановление катушки с неполными данными --> IAE", thrown);
        Spool whiteSpool = new Spool("PLA", "Белый", 850.0005, 1500);
        Spool redSpool = new Spool("PETG", "Красный", 700, 1200);
        List<Spool> spools = new ArrayList<>();
        spools.add(whiteSpool);
        spools.add(redSpool);
        Path path = Files.createTempFile("Warehouse-test-", ".txt");
        try {
            WarehouseFileStorage.saveToFile(path, spools);
            List<Spool> loadedSpools = WarehouseFileStorage.loadFromFile(path);
            boolean sameSize = spools.size() == loadedSpools.size();
            check("Соответствие размера сохраняемого и загруженного", sameSize);
            if (sameSize) {
                for (int i = 0; i < spools.size(); i++) {
                    Spool expected = spools.get(i);
                    Spool actual = loadedSpools.get(i);
                    check("Проверка соответствия записанного в файл и сохраненного значения " + (i + 1) + " строка поле материал", expected.getMaterial().equals(actual.getMaterial()));
                    check("Проверка соответствия записанного в файл и сохраненного значения " + (i + 1) + " строка поле цвет", expected.getColor().equals(actual.getColor()));
                    check("Проверка соответствия записанного в файл и сохраненного значения " + (i + 1) + " строка поле вес", expected.getGramsLeft() == actual.getGramsLeft());
                    check("Проверка соответствия записанного в файл и сохраненного значения " + (i + 1) + " строка поле цена", expected.getPricePerKg() == actual.getPricePerKg());
                }
            }
        } finally {
            Files.deleteIfExists(path);
        }
    }


    private static boolean approxEquals(double a, double b, double v) {
        return Math.abs(a - b) <= v;
    }

    private static Warehouse createTestWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.addSpool(new Spool("PLA", "Белый", 850, 1500));
        warehouse.addSpool(new Spool("PETG", "Черный", 120.5, 1800));
        warehouse.addSpool(new Spool("PLA", "Красный", 1000, 1500));
        warehouse.addSpool(new Spool("TPU", "Прозрачный", 60, 2500));
        warehouse.addSpool(new Spool("PLA", "синий", 100, 1500));
        warehouse.addSpool(new Spool("PLA", "Белый", 850, 1500));
        return warehouse;
    }
}
